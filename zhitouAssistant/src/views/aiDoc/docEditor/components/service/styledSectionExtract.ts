// 招标文件 docx 带样式抽取（混合方案）：
// step1 解析时把原始 docx Blob 存入 IndexedDB（aiDocTenderFile），这里取出后用 docx-preview
// 渲染为带样式 HTML；章节边界仍由 MinerU parseBlocks（text_level）决定，
// 这里只负责"按边界文本从渲染 DOM 中取出带样式的片段"。
// 仅在招标文件为 docx 时启用；PDF 或渲染失败时调用方回退 MinerU 抽取路径。
import { renderAsync } from 'docx-preview'
import JSZip from 'jszip'
import localforage from 'localforage'
import { getBidTemplateFile } from '../../service/api'
import { getToken } from '@/utils/auth'

export const TENDER_FILE_KEY = 'aiDocTenderFile'

interface StyledDoc {
    root: HTMLElement
    styleText: string
}

interface TenderFileRecord {
    meta: { name: string, size: number, lastModified: number }
    blob: Blob
}

let cache: { fingerprint: string, doc: StyledDoc } | null = null

// docx-preview 0.1.20 的 parseGraphic 只处理 pic，DrawingML 文本框（wps:txbx，新版 Word 文本框）
// 内容被整体丢弃——签章区/粘贴框/"注："常用文本框排版，直接渲染会整块丢失。
// 渲染前预处理：把正文里包含 DrawingML 文本框的段落"解浮"——文本框内的 w:p 提取出来按序插到宿主
// 段落之后（w:rPr 加粗/下划线/字号等内联样式全部保留），docx-preview 即可带样式渲染。
// mc:AlternateContent 双份结构（Choice=DrawingML + Fallback=VML 同一文本框）：docx-preview 的
// checkAlternateContent 恒选 Fallback 渲染 VML 版，若两份都解浮同一内容会出现两次——
// 这里把 AlternateContent 整体替换为 Choice 的内容（Fallback 随之移除），只解浮 DrawingML 版。
// 纯 VML 文本框（w:pict 内 v:textbox，无 AlternateContent）docx-preview 本身支持，不动；
// 无文本框或处理失败时原样返回
const flattenDrawingTextboxes = async (blob: Blob): Promise<Blob> => {
    try {
        const zip = await JSZip.loadAsync(blob)
        const docFile = zip.file('word/document.xml')
        if (!docFile) return blob
        const xml = await docFile.async('string')
        if (!xml.includes('txbxContent')) return blob
        const doc = new DOMParser().parseFromString(xml, 'application/xml')
        if (doc.querySelector('parsererror')) return blob
        // AlternateContent → Choice 内容（直接删 Fallback 会让 docx-preview 恒选 Fallback 的逻辑拿到 undefined 崩溃）
        Array.from(doc.getElementsByTagName('*'))
            .filter(el => el.localName === 'AlternateContent' && el.getElementsByTagName('w:txbxContent').length)
            .forEach(ac => {
                const choice = Array.from(ac.children).find(c => c.localName === 'Choice')
                const content = choice?.firstElementChild
                if (content && ac.parentNode) ac.parentNode.replaceChild(content, ac)
            })
        const depthOf = (el: Element): number => {
            let d = 0
            for (let p = el.parentElement; p; p = p.parentElement) d++
            return d
        }
        const txbxList = Array.from(doc.getElementsByTagName('w:txbxContent'))
            // 纯 VML 文本框（w:pict 内）docx-preview 原生渲染，跳过
            .filter(tx => {
                for (let p = tx.parentElement; p; p = p.parentElement) {
                    if (p.localName === 'pict') return false
                }
                return true
            })
            // 嵌套文本框先解浮（插到外层 txbxContent 内），外层解浮克隆内层段落时一并带出
            .sort((a, b) => depthOf(b) - depthOf(a))
        if (!txbxList.length) return blob
        let flattened = 0
        txbxList.forEach(tx => {
            // 宿主段落：文本框所在的 w:p
            let host: Element | null = tx.parentElement
            while (host && host.localName !== 'p') host = host.parentElement
            if (!host || !host.parentNode) return
            // 文本框内的直接子段落（嵌套文本框的段落由它自己的 txbxContent 单独处理）
            const innerParas = Array.from(tx.children).filter(c => c.localName === 'p')
            if (!innerParas.length) return
            const anchor = host.parentNode
            const ref = host.nextSibling
            innerParas.forEach(ip => {
                const clone = ip.cloneNode(true) as Element
                // 克隆体里可能套着 drawing/pict/AlternateContent（嵌套文本框/锚定图），去掉防重复渲染
                ;['w:drawing', 'w:pict', 'mc:AlternateContent'].forEach(sel => {
                    Array.from(clone.getElementsByTagName(sel)).forEach(el => el.parentNode?.removeChild(el))
                })
                anchor.insertBefore(clone, ref)
                flattened++
            })
        })
        if (!flattened) return blob
        zip.file('word/document.xml', new XMLSerializer().serializeToString(doc))
        console.log('[styled-extract] 解浮 DrawingML 文本框段落:', flattened, '个')
        return await zip.generateAsync({
            type: 'blob',
            mimeType: blob.type || 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        })
    } catch (e) {
        console.warn('[styled-extract] 文本框解浮失败，按原文渲染:', e)
        return blob
    }
}

// 从 IndexedDB 读取招标文件原文并渲染（同一文件只渲染一次，按 文件名+大小+修改时间 指纹失效）
export async function loadStyledTenderDoc(): Promise<StyledDoc | null> {
    try {
        const record = await localforage.getItem<TenderFileRecord>(TENDER_FILE_KEY)
        if (!record?.blob) {
            console.log('[styled-extract] IndexedDB 中无招标文件原文（非 docx 或历史会话），回退 MinerU 抽取')
            return null
        }
        const fingerprint = `${record.meta?.name}|${record.meta?.size}|${record.meta?.lastModified}`
        if (cache && cache.fingerprint === fingerprint) return cache.doc
        const root = document.createElement('div')
        const styleHost = document.createElement('div')
        await renderAsync(await flattenDrawingTextboxes(record.blob), root, styleHost, {
            className: 'docx',
            inWrapper: false,      // 不要页面包装/阴影，只取内容流
            ignoreWidth: true,     // 页面尺寸对抽取无意义
            ignoreHeight: true,
            renderHeaders: false,  // 页眉页脚不进正文流
            renderFooters: false,
            renderFootnotes: false,
            renderEndnotes: false,
        } as any)
        // docx-preview 把文档样式表生成为 <style>（可能在 styleHost 或 root 内），收集起来供切片时内联
        const styleText = [
            ...Array.from(styleHost.querySelectorAll('style')),
            ...Array.from(root.querySelectorAll('style')),
        ].map(s => s.textContent || '').join('\n')
        cache = { fingerprint, doc: { root, styleText } }
        return cache.doc
    } catch (e) {
        console.warn('[styled-extract] 招标文件 docx 渲染失败，回退 MinerU 抽取', e)
        return null
    }
}

// 文本归一化：去掉所有空白（含 nbsp/全角空格），用于 OCR 文本与 docx 原文的宽松匹配
const normText = (s: string): string => String(s || '').replace(/[\s 　]+/g, '')

// docx-preview 生成的样式是 class 引用，切片带走 HTML 时需要把类样式内联回元素，
// 否则脱离 <style> 后字体字号全部丢失。
// 选择器直接交给 querySelectorAll 匹配（原生支持 p.docx_3 / p.docx_3 span / 逗号分组），
// 声明按 CSS 优先级合并（类数 > 标签数，同级后写胜出），元素自身内联样式最后追加（覆盖同名属性）；
// 伪类/伪元素规则（::before 编号计数器等）无法内联，跳过（编号由 materializeNumbering 物化处理）
const inlineClassStyles = (frag: HTMLElement, styleText: string): void => {
    const rules: { sel: string, body: string, spec: number, order: number }[] = []
    styleText.replace(/\/\*[\s\S]*?\*\//g, '').split('}').forEach(chunk => {
        const brace = chunk.indexOf('{')
        if (brace < 0) return
        const body = chunk.slice(brace + 1).trim()
        if (!body) return
        chunk.slice(0, brace).split(',').forEach(raw => {
            const sel = raw.trim()
            if (!sel || sel.includes(':') || sel.includes('@')) return
            const spec = (sel.match(/\.[A-Za-z0-9_-]+/g) || []).length * 10
                + (sel.match(/(^|[\s>+~])[a-z][a-z0-9]*/gi) || []).length
            rules.push({ sel, body, spec, order: rules.length })
        })
    })
    rules.sort((a, b) => a.spec - b.spec || a.order - b.order)
    // 切片片段没有 .docx 祖先容器：补上使 ".docx p" 作用域规则可命中（frag 自身不在输出 HTML 中）
    frag.classList.add('docx')
    const merged = new Map<Element, Map<string, string>>()
    rules.forEach(r => {
        let els: Element[] = []
        try { els = Array.from(frag.querySelectorAll(r.sel)) } catch (e) { return }
        r.body.split(';').forEach(d => {
            const i = d.indexOf(':')
            if (i < 0) return
            const prop = d.slice(0, i).trim()
            const value = d.slice(i + 1).trim()
            if (!prop || !value) return
            // 过滤零边框/继承背景等噪声声明，避免每个元素都膨胀
            if (/^border(-\w+)?$/.test(prop) && /^0(\.0+)?(pt|px)?\b/.test(value)) return
            if (value === 'inherit') return
            // 编号计数器已由 materializeNumbering 物化为字面文本，相关声明不再内联
            if (prop === 'display' && value === 'list-item') return
            if (/^(list-style|counter-)/.test(prop)) return
            els.forEach(el => {
                let m = merged.get(el)
                if (!m) { m = new Map(); merged.set(el, m) }
                m.set(prop, value)
            })
        })
    })
    merged.forEach((decls, el) => {
        const classStr = Array.from(decls.entries()).map(([k, v]) => `${k}: ${v}`).join('; ')
        const inline = el.getAttribute('style') || ''
        el.setAttribute('style', [classStr, inline].filter(Boolean).join('; '))
    })
    frag.querySelectorAll('[class]').forEach(el => el.removeAttribute('class'))
}

// Word 自动编号：docx-preview 渲染为 CSS 计数器（.docx-num-N-L::before + counter），类被剥离后
// 编号会整体丢失。这里在剥离前把编号物化为字面文本（如"(1)"），格式取自生成的 content 规则
const materializeNumbering = (frag: HTMLElement, styleText: string): void => {
    const formats: Record<string, { prefix: string, suffix: string }> = {}
    styleText.replace(/\/\*[\s\S]*?\*\//g, '').split('}').forEach(chunk => {
        const m = chunk.match(/\.(docx-num-\d+-\d+)::?before\s*\{([\s\S]*)/)
        if (!m) return
        const contentM = m[2].match(/content\s*:\s*([\s\S]*?);/)
        if (!contentM) return
        // content: "("counter(docx-num-1-0, decimal)")\a0" → counter 前的引号字符串为前缀，后为后缀
        const before: string[] = []
        const after: string[] = []
        const re = /"([^"]*)"|'([^']*)'|counter\([^)]*\)/g
        let mm: RegExpExecArray | null
        let counterSeen = false
        while ((mm = re.exec(contentM[1]))) {
            if (mm[0].startsWith('counter')) { counterSeen = true; continue }
            (counterSeen ? after : before).push(mm[1] ?? mm[2] ?? '')
        }
        if (!counterSeen) return
        // CSS 十六进制转义（如 \a0 = nbsp）解码
        const decode = (s: string) => s.replace(/\\([0-9a-f]{1,6})\s?/gi, (_m, hex) => String.fromCodePoint(parseInt(hex, 16)))
        formats[m[1]] = { prefix: decode(before.join('')), suffix: decode(after.join('')) }
    })
    if (!Object.keys(formats).length) return
    const counters: Record<string, number> = {}
    frag.querySelectorAll('[class*="docx-num-"]').forEach(el => {
        const cls = (el.getAttribute('class') || '').match(/docx-num-\d+-\d+/)
        if (!cls || !formats[cls[0]]) return
        counters[cls[0]] = (counters[cls[0]] || 0) + 1
        const span = document.createElement('span')
        span.textContent = `${formats[cls[0]].prefix}${counters[cls[0]]}${formats[cls[0]].suffix}`
        el.insertBefore(span, el.firstChild)
    })
}

// DOM Range 切片：截取 [起始块, 结束块) 之间的全部内容。
// 顶层块 slice 只带走顶层 p/table，嵌套表格单元格内的段落、浮动文本框等内容不在顶层块序列中会被漏抽。
// 结束块可能嵌套在某个区间内块的子树里（docx-preview 文本框/绘图会把 p 套进多层容器），
// 直接 setEndBefore(嵌套块) 会把宿主截断、丢掉宿主尾部——终点上溯到"宿主在区间内"时整块包含
const sliceByRange = (root: HTMLElement, blocks: Element[], start: number, end: number): HTMLElement => {
    const frag = document.createElement('div')
    let ranged = false
    try {
        const range = document.createRange()
        range.setStartBefore(blocks[start])
        if (end < blocks.length) {
            let endNode: Node = blocks[end]
            const inSlice = new Set(blocks.slice(start, end))
            for (let host: Element | null = blocks[end].parentElement; host && host !== root; host = host.parentElement) {
                if (inSlice.has(host)) { endNode = host; break }
            }
            if (endNode === blocks[end]) range.setEndBefore(blocks[end])
            else range.setEndAfter(endNode)
        } else {
            range.setEndAfter(root.lastChild || blocks[start])
        }
        frag.appendChild(range.cloneContents())
        ranged = true
    } catch (e) {
        console.warn('[styled-extract] DOM Range 切片失败，回退块截取:', e)
    }
    if (!ranged) blocks.slice(start, end).forEach(el => frag.appendChild(el.cloneNode(true)))
    return frag
}
// 块在渲染 DOM 中的嵌套深度（根容器=0）：诊断文本框/绘图多层嵌套形态
const blockDepth = (root: HTMLElement, el: Element): number => {
    let d = 0
    for (let p = el.parentElement; p && p !== root; p = p.parentElement) d++
    return d
}
// 顶层块元素：段落与表格（排除表格单元格内的嵌套段落/嵌套表格）
const topLevelBlocks = (root: HTMLElement): Element[] => {
    return Array.from(root.querySelectorAll('p, table')).filter(el =>
        el.tagName === 'TABLE' ? !el.parentElement?.closest('table') : !el.closest('table'))
}

// docx-preview 的页面包装只服务页面布局：section 是页边距盒（flex 列排版 + padding），
// article 是其内层正文流容器（margin-bottom/z-index）。Range 切片跨节/到文末时会把它们部分选进片段，
// 带回正文后页边距与编辑器版心叠加、内容被挤到中间一条，且标题块嵌套在包装内逃过顶层去重。
// 这里统一拍平为普通子节点流，盒模型由编辑器版心统一接管
const flattenSections = (frag: HTMLElement): void => {
    let sec: HTMLElement | null
    while ((sec = frag.querySelector('section, article'))) {
        sec.replaceWith(...Array.from(sec.childNodes))
    }
}

export interface DocxRenderResult {
    html: string
    // 原文档页面设置（纸张宽度/页边距，pt 字符串），交给编辑器版心接管；取不到为 null
    pageSetup: { width: string, padding: string } | null
}

// 完整 docx 文件 → 带样式 HTML（整篇加载到编辑器，如"后台下载 docx / 本地导入 docx"场景）：
// 与 loadStyledTenderDoc 同一渲染管线（docx-preview + 类样式内联），但来源是任意 Blob；
// 图片的 blob: URL 转 dataURL 内联（blob: 刷新后失效、无法随文档保存）；
// 节的盒模型样式（页边距 padding、页面宽度）剥离出来单独返回——不剥离会与编辑器版心叠加，内容被挤到中间
export async function renderDocxFileToHtml(blob: Blob): Promise<DocxRenderResult> {
    const root = document.createElement('div')
    const styleHost = document.createElement('div')
    blob = await flattenDrawingTextboxes(blob)
    await renderAsync(blob, root, styleHost, {
        className: 'docx',
        inWrapper: false,      // 不要页面包装/阴影，只取内容流
        ignoreWidth: false,    // 保留页面宽度，用于还原原文档版心
        ignoreHeight: true,
        renderHeaders: false,  // 页眉页脚不进正文流
        renderFooters: false,
        renderFootnotes: false,
        renderEndnotes: false,
    } as any)
    const styleText = [
        ...Array.from(styleHost.querySelectorAll('style')),
        ...Array.from(root.querySelectorAll('style')),
    ].map(s => s.textContent || '').join('\n')
    // 自动编号物化为字面文本（CSS 计数器无法内联，必须在剥离类之前处理）
    materializeNumbering(root, styleText)
    inlineClassStyles(root, styleText)
    root.querySelectorAll('style, script').forEach(el => el.remove())
    // 页面设置取自首个节；随后剥离所有节的宽度/页边距，由编辑器页面统一管理
    let pageSetup: DocxRenderResult['pageSetup'] = null
    const firstSec = root.querySelector('section') as HTMLElement | null
    if (firstSec && (firstSec.style.width || firstSec.style.padding)) {
        pageSetup = { width: firstSec.style.width, padding: firstSec.style.padding }
    }
    root.querySelectorAll('section').forEach(sec => {
        const el = sec as HTMLElement
        el.style.width = ''
        el.style.padding = ''
        el.style.margin = ''
    })
    // 图片 blob: URL → dataURL
    const imgs = Array.from(root.querySelectorAll('img'))
    await Promise.all(imgs.map(async img => {
        const src = img.getAttribute('src') || ''
        if (!src.startsWith('blob:')) return
        try {
            const b = await (await fetch(src)).blob()
            const dataUrl = await new Promise<string>((resolve, reject) => {
                const reader = new FileReader()
                reader.onload = () => resolve(String(reader.result || ''))
                reader.onerror = () => reject(reader.error)
                reader.readAsDataURL(b)
            })
            if (dataUrl) img.setAttribute('src', dataUrl)
        } catch (e) {
            console.warn('[docx-render] 图片转 dataURL 失败:', e)
        }
    }))
    return { html: root.innerHTML, pageSetup }
}

// ============ 投标文件模板（bidTemplateId → docx）按标题抽取 ============

// 按 fileId 拉取投标文件模板 docx 并渲染为带样式文档（同一 fileId 只下载渲染一次）
let bidTemplateCache: { fileId: string, doc: StyledDoc } | null = null
export async function loadBidTemplateDoc(fileId: string): Promise<StyledDoc | null> {
    if (!fileId) return null
    if (bidTemplateCache && bidTemplateCache.fileId === fileId) return bidTemplateCache.doc
    try {
        const res: any = await getBidTemplateFile(fileId)
        // 拦截器对未知二进制类型直接返回 res.data（Blob）；个别类型（octet-stream 等）返回完整响应
        let blob: Blob = res instanceof Blob ? res : res?.data
        if (!(blob instanceof Blob)) {
            console.warn('[bid-template] 模板文件响应非文件流', res)
            return null
        }
        // blob 响应下 JSON 错误体/JSON 包装（含文件地址）也是 Blob：按内容嗅探
        const head = (await blob.slice(0, 16).text()).trimStart()
        if (head.startsWith('{')) {
            const json = JSON.parse(await blob.text())
            const url = json?.data?.fullUrl || json?.data?.fileUrl || ''
            if (!url) {
                console.warn('[bid-template] 模板文件获取失败:', json?.msg || '无文件地址')
                return null
            }
            // minio 地址带 /api 前缀，网关校验登录态需带 token（与素材原文件下载一致）
            const headers: Record<string, string> = {}
            const token = getToken()
            if (token) {
                headers['X-Token'] = token
                headers['Authorization'] = token
            }
            blob = await (await fetch(url, { headers })).blob()
            const head2 = (await blob.slice(0, 16).text()).trimStart()
            if (head2.startsWith('{') || head2.startsWith('<')) {
                console.warn('[bid-template] 模板文件下载返回非文件内容')
                return null
            }
        }
        const root = document.createElement('div')
        const styleHost = document.createElement('div')
        blob = await flattenDrawingTextboxes(blob)
        await renderAsync(blob, root, styleHost, {
            className: 'docx',
            inWrapper: false,
            ignoreWidth: true,     // 页面尺寸对抽取无意义
            ignoreHeight: true,
            renderHeaders: false,
            renderFooters: false,
            renderFootnotes: false,
            renderEndnotes: false,
        } as any)
        const styleText = [
            ...Array.from(styleHost.querySelectorAll('style')),
            ...Array.from(root.querySelectorAll('style')),
        ].map(s => s.textContent || '').join('\n')
        bidTemplateCache = { fileId, doc: { root, styleText } }
        console.log('[bid-template] 投标文件模板加载完成, fileId:', fileId)
        return bidTemplateCache.doc
    } catch (e) {
        console.warn('[bid-template] 投标文件模板加载失败', e)
        return null
    }
}

// 标题归一化：去编号前缀（第X章 / （一）/ A4、/ 1.1 / 1、）与空白，用于目录标题与文档块的宽松匹配
const stripTitlePrefix = (s: string): string => String(s || '')
    .replace(/[#*\s　]/g, '')
    .replace(/^第[一二三四五六七八九十\d]+[章部分]/, '')
    .replace(/^[（(][一二三四五六七八九十]+[）)]/, '') // （一）（二）式章节编号
    .replace(/^[A-Za-z]\d+(\.\d+)*[、.．]/, '')
    .replace(/^\d+(\.\d+)*[、.．]?/, '')

// 块的标题层级：h1~h6 按标签层级；编号文本按编号样式（第X章=1 < 一、=2 < 1、=3 < 1.1=4 越深越大）；
// （一）式章节编号与第X章同级（=1）；非标题（长句/标点结尾/无编号）返回 0
const blockTitleRank = (el: Element): number => {
    const hm = el.tagName.toLowerCase().match(/^h([1-6])$/)
    if (hm) return parseInt(hm[1])
    const t = String(el.textContent || '').trim().replace(/[#*]/g, '')
    if (!t || t.length > 40) return 0
    if (/[。，；：,;.…:]$/.test(t)) return 0
    if (/^第[一二三四五六七八九十\d]+[章部分]/.test(t)) return 1
    if (/^[（(][一二三四五六七八九十]+[）)]/.test(t)) return 1 // （一）式章节编号
    if (/^[A-Za-z]\d+[、.．\s]/.test(t)) return 1
    if (/^[一二三四五六七八九十]+、/.test(t)) return 2
    if (/^\d+、/.test(t)) return 3
    const dm = t.match(/^\d+(\.\d+)+/)
    if (dm) return 3 + dm[0].split('.').length
    return 0
}

// 从带样式文档（投标文件模板等结构规整的 docx）中按标题抽取章节：
// 起始候选必须是"标题样"的短行（不以句读/冒号结尾），避免正文/清单中提及章节名的行
// （如"（1）响应函；"）被误取为章节起点；按匹配度（完全相等 > 互相包含）降序、同分从后往前取
// （格式条目在文末）；边界为同级/更高级标题块，或调用方判定的章节边界（如与目录一级章同名的短行）；
// 编号物化 + 类样式内联后输出 HTML；图片替换为占位标记（不送给智能体，与 MinerU 路径约定一致）
export function extractSectionFromStyledDoc(doc: StyledDoc, label: string, isExtraBoundary?: (text: string) => boolean): string {
    const blocks = topLevelBlocks(doc.root)
    const target = stripTitlePrefix(label)
    if (!target) return ''
    // 目录条目（标题后跟点号/省略号+页码，如"2.1 法定代表人证明格式……35"）：不作候选起点
    const isTocText = (t: string) => /[.·…‥]{2,}\s*\d{1,4}\s*$/.test(t) || /(\.\s*){2,}\d{1,4}\s*$/.test(t)
    const candidates: { i: number, s: number }[] = []
    blocks.forEach((b, i) => {
        const raw = String(b.textContent || '').trim()
        if (!raw || raw.length > 40) return
        if (/[。，；：,;.…:]$/.test(raw)) return // 正文条款/清单条目不作起点
        if (isTocText(raw)) return // 目录条目不作起点（命中后下一条目即编号边界，区间只剩标题）
        const t = stripTitlePrefix(raw)
        if (!t) return
        if (t === target) candidates.push({ i, s: 3 })
        else if (t.includes(target) || target.includes(t)) candidates.push({ i, s: 2 })
    })
    if (!candidates.length) return ''
    candidates.sort((a, b) => b.s - a.s || b.i - a.i)
    // 诊断日志：候选列表（命中错位置时可见）
    console.log('[bid-template] 模板标题候选:', `"${label}"`,
        candidates.map(c => `#${c.i}:"${String(blocks[c.i].textContent || '').trim().slice(0, 30)}"(匹配度${c.s})`))
    // 逐候选尝试切片：区间内除标题外无内容块（多为命中目录页条目，下一条目即边界）时自动尝试下一候选；
    // 单候选时不跳（允许"如有格式自拟"的空模板节）
    for (const cand of candidates) {
        const start = cand.i
        const startRank = blockTitleRank(blocks[start]) || 6 // 无编号标题：任何编号/标题行都视为边界
        let end = blocks.length
        for (let j = start + 1; j < blocks.length; j++) {
            const text = String(blocks[j].textContent || '').trim()
            // 与起始块同名的重复标题（如章节内居中重复大标题）不是边界；
            // 居中大标题常是节标题的简略版（如节"法定代表人证明格式"内的居中标题"法定代表人证明"），
            // 用包含判定覆盖（target 包含 stripped），否则装饰标题被当边界会导致正文整体截断
            const stripped = stripTitlePrefix(text)
            if (stripped && (stripped === target || target.includes(stripped))) continue
            const r = blockTitleRank(blocks[j])
            const rankHit = !!r && r <= startRank
            const extraHit = isExtraBoundary ? isExtraBoundary(text) : false
            if (!rankHit && !extraHit) continue
            end = j
            break
        }
        const frag = sliceByRange(doc.root, blocks, start, end)
        console.log('[bid-template] 模板章节切片:', `"${label}"`, `块 #${start} ~ #${end}（共 ${blocks.length}）`,
            '区间文本长度:', (frag.textContent || '').replace(/\s+/g, '').length,
            '开头:', (frag.textContent || '').replace(/\s+/g, ' ').trim().slice(0, 80),
            '结尾:', (frag.textContent || '').replace(/\s+/g, ' ').trim().slice(-80))
        // 诊断：区间内逐块标签+嵌套深度+文本摘要（深度>0=嵌套在文本框/绘图内，块无文本但有图=图片型内容）
        console.log('[bid-template] 区间块明细:', blocks.slice(start, end).map((b, k) =>
            `#${start + k}<${b.tagName.toLowerCase()}深${blockDepth(doc.root, b)}>「${String(b.textContent || '').replace(/\s+/g, ' ').trim().slice(0, 24)}」${b.querySelector('img') ? '[图]' : ''}`).join(' '))
        // 区间实质内容判定（去掉标题文本后）：无内容多为命中目录页条目（下一条目即边界），尝试下一候选。
        // 判定基于切片后的实际文本而非块数差——正文在嵌套表格/文本框时块号相邻，但 Range 能取到内容
        const bodyText = (frag.textContent || '').replace(/\s+/g, '')
        const titleText = normText(String(blocks[start].textContent || ''))
        const bodyOnly = titleText ? bodyText.split(titleText).join('') : bodyText
        if (bodyOnly.length < 5 && candidates.length > 1) {
            console.log('[bid-template] 候选区间无内容（疑为目录条目），尝试下一候选: 块', `#${start}`)
            continue
        }
        materializeNumbering(frag, doc.styleText)
        inlineClassStyles(frag, doc.styleText)
        // 节容器拍平须在类样式内联之后（stylesheet 可能有 section 作用域选择器），且必须在取 innerHTML 之前
        flattenSections(frag)
        // 图片替换为占位标记（保留位置信息，图片本身不送给智能体）
        let imgCount = 0
        frag.querySelectorAll('img').forEach(img => {
            imgCount++
            const p = document.createElement('p')
            p.textContent = '[图片区域]'
            img.replaceWith(p)
        })
        if (imgCount) console.log('[bid-template] 图片占位:', imgCount, '处（图片内容不入模板，需 OCR 路径补充）')
        frag.querySelectorAll('style, script').forEach(el => el.remove())
        return frag.innerHTML
    }
    return ''
}

const findBlockIndex = (blocks: Element[], target: string, fromIndex: number, fromEnd = false): number => {
    const targetNorm = normText(target)
    if (!targetNorm) return -1
    // 起始标题可能出现在文首目录里，真实章节在文末——fromEnd 时从后往前找，命中文末的真实章节；
    // 结束边界（stopText）必须继续从前往后找，不能跟随 fromEnd
    const indices: number[] = []
    for (let i = fromIndex; i < blocks.length; i++) indices.push(i)
    if (fromEnd) indices.reverse()
    // 优先前缀匹配（标题段落的文本通常就是标题本身），避免正文句子里包含标题文字造成误命中
    for (const i of indices) {
        const t = normText(blocks[i].textContent || '')
        if (t && (t === targetNorm || t.startsWith(targetNorm) || targetNorm.startsWith(t))) return i
    }
    // 宽松兜底：互相包含
    for (const i of indices) {
        const t = normText(blocks[i].textContent || '')
        if (t && (t.includes(targetNorm) || targetNorm.includes(t))) return i
    }
    return -1
}

// 从渲染 DOM 中截取 [startText, stopText) 之间的带样式片段
// startText：章节标题块文本（来自 parseBlocks，OCR 文本与 docx 原文可能有细微差异，归一化后匹配）
// stopText：下一同级/更高级标题块文本（章节边界），为空则取到文档末尾
export function extractStyledSection(doc: StyledDoc, startText: string, stopText: string): string {
    const blocks = topLevelBlocks(doc.root)
    // 起始标题从后往前定位：文首目录页常含与章节同名的条目，从前往后会误中目录
    const si = findBlockIndex(blocks, startText, 0, true)
    if (si === -1) {
        console.log('[styled-extract] 渲染 DOM 中未定位到起始标题:', startText)
        return ''
    }
    const ei = stopText ? findBlockIndex(blocks, stopText, si + 1) : -1
    const end = ei === -1 ? blocks.length : ei
    const frag = sliceByRange(doc.root, blocks, si, end)
    console.log('[styled-extract] 带样式切片:', `"${startText}"`, `块 #${si} ~ #${end}（共 ${blocks.length}）`,
        '结尾:', (frag.textContent || '').replace(/\s+/g, ' ').trim().slice(-80))
    // 自动编号物化为字面文本（CSS 计数器无法内联，必须在剥离类之前处理）
    materializeNumbering(frag, doc.styleText)
    inlineClassStyles(frag, doc.styleText)
    // 节容器拍平须在类样式内联之后（stylesheet 可能有 section 作用域选择器），且必须在取 innerHTML 之前
    flattenSections(frag)
    // 图片（blob:/data: URL 无法随 HTML 流转）替换为占位标记，与 MinerU 路径的约定一致
    frag.querySelectorAll('img').forEach(img => {
        const p = document.createElement('p')
        p.textContent = '[图片区域]'
        img.replaceWith(p)
    })
    frag.querySelectorAll('style, script').forEach(el => el.remove())
    return frag.innerHTML
}
