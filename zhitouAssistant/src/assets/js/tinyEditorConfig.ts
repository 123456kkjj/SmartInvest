import { nextTick } from 'vue';
import { templatePageQuery, templateDetail} from '../../views/aiDoc/template/service/api'
import contentStyle from '!!raw-loader!@/assets/css/tinymce_iframe.scss'

const state = {
    pasteWPSText: '', // 暂存粘贴板的内容，用于设置在富文本内容里，为了解决WPS粘贴
}

// Word 符号字体（Wingdings/Symbol/Webdings）私用区字符 → Unicode 映射
// Word 粘贴时符号字体字符会落在 U+F020~U+F0FF，无对应字体时显示为方块
const SYMBOL_FONT_MAP: Record<string, string> = {
    '\uF0A7': '▪', // Symbol/Wingdings 小方块（Word 常用项目符号）
    '\uF06E': '■', // Wingdings n 实心方块
    '\uF06F': '❑', // Wingdings o 空心方块
    '\uF0B7': '•', // 圆点项目符号
    '\uF0D8': '➢', // Wingdings 箭头
    '\uF0E8': '➔', // Wingdings 箭头
    '\uF0FB': '✓',
    '\uF0FC': '✓',
    '\uF0FD': '✗',
    '\uF0FE': '✘',
}

// ============ 下划线填空占位规范化 ============
// 招标文件中的填空横线多为"下划线格式的空格串"（或 ____ 字符序列）。粘贴进编辑器后，
// 段落保留了两端对齐（text-align: justify），浏览器会在空格处分配额外宽度撑满整行，
// 下划线空白串被整体拉伸——横线比原 Word 文档长很多（剪贴板缺 @page 版心设置时更明显）。
// 修复：将下划线空白串（≥2em）转换为定宽 inline-block 占位条（min-width + border-bottom）。
// 占位条是原子盒子，不参与两端对齐拉伸，宽度只由字符数决定，与版心宽度无关；
// 用户点击输入时 min-width 允许其随文字自动变宽，文字正好写在横线上。
// 导出 docx 时用 restoreBlankUnderlines 还原为下划线空格串（html-docx-js 不识别 border-bottom）。

// 过短的空白串不是填空横线（如单个下划线空格），保持原样
const BLANK_MIN_EM = 2
// 填空横线最大宽度：Word 原文的横线常按整行剩余宽度拖出来（20em+），网页端不换行收缩会显得过长，
// 统一封顶 6em（约 6 个五号汉字宽 ≈ 2.2cm）
const BLANK_MAX_EM = 6

// 字符宽度估算（em）：全角空格按 1em，制表符宽度取决于制表位无法精确还原按 4em 估算，其余按 0.5em
const blankCharEm = (ch: string): number => {
    if (ch === '\u3000') return 1
    if (ch === '\t') return 4
    return 0.5
}

const blankTextEm = (text: string): number => {
    return Array.from(text).reduce((sum, ch) => sum + blankCharEm(ch), 0)
}

const createBlankWidget = (doc: Document, widthEm: number): HTMLElement => {
    const span = doc.createElement('span')
    span.className = 'word-blank'
    span.setAttribute('style', `display: inline-block; min-width: ${Math.round(widthEm * 10) / 10}em; border-bottom: 1px solid #000;`)
    span.innerHTML = '&nbsp;'
    return span
}

const isBlankText = (s: string): boolean => /^[\s\u00a0\u3000]+$/.test(s)

// 元素自身或祖先带下划线格式（u 标签 / text-decoration: underline）
const isUnderlineEl = (el: Element): boolean => {
    return el.tagName === 'U'
        || /underline/i.test(el.getAttribute('style') || '')
        || !!el.closest('u')
        || !!el.closest('[style*="underline"]')
}

// HTML 字符串中的下划线填空 → 定宽占位条（幂等：占位条不含下划线格式、无下划线字符，二次执行不会重复转换）
export const normalizeBlankUnderlines = (html: string): string => {
    if (!html) return html
    const doc = new DOMParser().parseFromString(String(html), 'text/html')
    let converted = 0
    // 1) 下划线格式的纯空白元素（Word 常把一个空格串拆成多个相邻 span，合并相邻同类节点后整体转换）
    const leaves = Array.from(doc.body.querySelectorAll('*')).filter(el =>
        !el.children.length
        && isBlankText(el.textContent || '')
        && el.tagName !== 'BR'
        && !el.classList.contains('word-blank')
        && isUnderlineEl(el))
    leaves.forEach(el => {
        if (!el.isConnected) return // 已被前一组合并移除
        let text = el.textContent || ''
        const toRemove: Node[] = []
        let next = el.nextSibling
        while (next) {
            if (next.nodeType === 3 && isBlankText(next.textContent || '')) {
                text += next.textContent
                toRemove.push(next)
            } else if (next.nodeType === 1) {
                const nel = next as Element
                if (!nel.children.length && isBlankText(nel.textContent || '') && nel.tagName !== 'BR'
                    && !nel.classList.contains('word-blank') && isUnderlineEl(nel)) {
                    text += nel.textContent
                    toRemove.push(nel)
                } else break
            } else break
            next = next.nextSibling
        }
        const widthEm = Math.min(blankTextEm(text), BLANK_MAX_EM)
        if (widthEm < BLANK_MIN_EM) return
        el.parentNode?.replaceChild(createBlankWidget(doc, widthEm), el)
        toRemove.forEach(n => n.parentNode?.removeChild(n))
        converted++
    })
    // 2) 文本节点中的下划线字符序列（≥4 个 _ 或 ＿，即 2em）
    const walker = doc.createTreeWalker(doc.body, NodeFilter.SHOW_TEXT)
    const textNodes: Text[] = []
    while (walker.nextNode()) textNodes.push(walker.currentNode as Text)
    textNodes.forEach(node => {
        const s = node.textContent || ''
        if (!/[_＿]{4}/.test(s)) return
        if (node.parentElement?.closest('.word-blank')) return
        const frag = doc.createDocumentFragment()
        let last = 0
        s.replace(/[_＿]{4,}/g, (m, offset) => {
            frag.appendChild(doc.createTextNode(s.slice(last, offset)))
            const widthEm = Math.min(Array.from(m as string).reduce((sum, ch) => sum + (ch === '＿' ? 1 : 0.5), 0), BLANK_MAX_EM)
            frag.appendChild(createBlankWidget(doc, widthEm))
            last = offset + m.length
            converted++
            return m
        })
        frag.appendChild(doc.createTextNode(s.slice(last)))
        node.parentNode?.replaceChild(frag, node)
    })
    if (converted) console.log('[paste] 下划线填空规范化：转换', converted, '处为定宽占位条')
    return doc.body.innerHTML
}

// 导出/保存前的反向转换：定宽占位条 → 下划线空格串（保留用户已填入的文字，不足原宽的用空格补齐）
export const restoreBlankUnderlines = (html: string): string => {
    if (!html || !html.includes('word-blank')) return html
    const doc = new DOMParser().parseFromString(String(html), 'text/html')
    doc.body.querySelectorAll('.word-blank').forEach(el => {
        const m = /min-width\s*:\s*([\d.]+)em/.exec(el.getAttribute('style') || '')
        const widthEm = m ? parseFloat(m[1]) : 4
        // 占位条首字符是占位用的 nbsp，去掉后为用户填入的文字
        const typed = (el.textContent || '').replace(/^\u00a0/, '')
        const typedEm = Array.from(typed).reduce((sum, ch) =>
            sum + (/[\u4e00-\u9fff\u3000-\u303f\uff00-\uffef]/.test(ch) ? 1 : 0.5), 0)
        const padCount = Math.max(2, Math.round((widthEm - typedEm) / 0.5))
        const u = doc.createElement('u')
        u.textContent = typed + '\u00a0'.repeat(padCount)
        el.parentNode?.replaceChild(u, el)
    })
    return doc.body.innerHTML
}

// Word/WPS 剪贴板 HTML → 内联样式 HTML
// Word 的样式大多定义在 <style> 块的类选择器（.MsoXxx）中，编辑器粘贴时会丢弃 <style>，
// 导致字体字号丢失。这里解析类规则并内联回元素，同时处理符号字体与 font 标签
const wordHtmlToInline = (html: string): string => {
    const doc = new DOMParser().parseFromString(html, 'text/html')
    // 诊断收集：符号字体字符的映射情况（■■ 方块 = 私用区字符未命中映射表且无 Wingdings 字体渲染）
    const symbolChars = { mapped: 0, unmapped: [] as string[] }
    const mapSymbolChar = (ch: string, fromPua: boolean): string => {
        const pua = fromPua ? ch : String.fromCharCode(0xF000 + ch.charCodeAt(0))
        const mappedChar = SYMBOL_FONT_MAP[pua]
        if (mappedChar) {
            symbolChars.mapped++
            return mappedChar
        }
        const cp = pua.charCodeAt(0).toString(16).toUpperCase()
        symbolChars.unmapped.push(fromPua ? `U+${cp}` : `'${ch}'(按U+${cp}查表)`)
        return ch
    }
    // Word 粘贴时形状（文本框/图形）只存在于 <!--[if gte vml 1]> 条件注释里，Chrome 不渲染注释中的 VML：
    // 提取注释中的 VML 转为可渲染 HTML 并替换注释节点
    const commentWalker = doc.createTreeWalker(doc.body, NodeFilter.SHOW_COMMENT)
    const vmlComments: Comment[] = []
    while (commentWalker.nextNode()) {
        const c = commentWalker.currentNode as Comment
        if (/<v:[a-z]+/i.test(c.data)) vmlComments.push(c)
    }
    vmlComments.forEach(c => {
        const converted = new DOMParser().parseFromString(convertVmlShapes(c.data), 'text/html')
        const frag = doc.createDocumentFragment()
        Array.from(converted.body.childNodes).forEach(n => frag.appendChild(doc.importNode(n, true)))
        c.parentNode?.replaceChild(frag, c)
    })
    if (vmlComments.length) {
        // 删除 Word 形状的非 VML 回退内容（mso-ignore:vglayout），避免与转换后的形状重复显示
        Array.from(doc.body.querySelectorAll('[style]')).forEach(el => {
            if (/mso-ignore\s*:\s*vglayout/i.test(el.getAttribute('style') || '')) el.remove()
        })
    }
    // 解析 <style> 中的简单规则（tag / .class / tag.class，支持逗号分组）
    const rules: { tag: string; classes: string[]; spec: number; order: number; style: Record<string, string> }[] = []
    const styleText = Array.from(doc.querySelectorAll('style')).map(s => s.textContent || '').join('\n')
    styleText.replace(/\/\*[\s\S]*?\*\//g, '').split('}').forEach((chunk, order) => {
        const brace = chunk.indexOf('{')
        if (brace < 0) return
        const style: Record<string, string> = {}
        chunk.slice(brace + 1).split(';').forEach(d => {
            const idx = d.indexOf(':')
            if (idx < 0) return
            const prop = d.slice(0, idx).trim().toLowerCase()
            const value = d.slice(idx + 1).trim()
            if (!prop || !value || prop.startsWith('mso-')) return
            style[prop] = value
        })
        if (!Object.keys(style).length) return
        chunk.slice(0, brace).split(',').forEach(rawSel => {
            const sel = rawSel.trim()
            if (!/^[a-zA-Z][a-zA-Z0-9]*(\.[A-Za-z0-9_-]+)*$|^\.[A-Za-z0-9_-]+$/.test(sel)) return
            const tag = (sel.match(/^[a-zA-Z][a-zA-Z0-9]*/) || [''])[0].toLowerCase()
            const classes = (sel.match(/\.[A-Za-z0-9_-]+/g) || []).map(c => c.slice(1))
            rules.push({ tag, classes, spec: classes.length * 10 + (tag ? 1 : 0), order, style })
        })
    })
    const elMatch = (el: Element, r) => {
        if (r.tag && el.tagName.toLowerCase() !== r.tag) return false
        const elClasses = String(el.getAttribute('class') || '').split(/\s+/)
        return r.classes.every(c => elClasses.includes(c))
    }
    Array.from(doc.body.querySelectorAll('*')).forEach(el => {
        // Word 形状等命名空间元素（v:shape 等）：不做样式内联与属性清理，原样保留避免形状丢失
        if (el.tagName.includes(':')) return
        // 命中规则按优先级与书写顺序合并，元素自身内联样式优先
        const merged: Record<string, string> = {}
        rules.filter(r => elMatch(el, r))
            .sort((a, b) => a.spec - b.spec || a.order - b.order)
            .forEach(r => Object.assign(merged, r.style))
        String(el.getAttribute('style') || '').split(';').forEach(d => {
            const idx = d.indexOf(':')
            if (idx < 0) return
            const prop = d.slice(0, idx).trim().toLowerCase()
            const value = d.slice(idx + 1).trim()
            if (prop && value && !prop.startsWith('mso-')) merged[prop] = value
        })
        // 符号字体（Wingdings/Symbol/Webdings）：字符按 0xF000 偏移映射为正常 Unicode，并去掉符号字体声明
        const isSymbolFont = /Wingdings|Webdings|Symbol/i.test(merged['font-family'] || '')
        if (isSymbolFont) {
            const mapText = (node: Node) => {
                if (node.nodeType === 3) {
                    node.textContent = String(node.textContent || '').replace(/[\s\S]/g,
                        ch => mapSymbolChar(ch, false))
                } else {
                    Array.from(node.childNodes).forEach(mapText)
                }
            }
            mapText(el)
            delete merged['font-family']
        }
        const styleStr = Object.entries(merged).map(([k, v]) => `${k}: ${v}`).join('; ')
        if (styleStr) el.setAttribute('style', styleStr)
        else el.removeAttribute('style')
        el.removeAttribute('class')
        // 清理 Word 私有属性（mso-*、带命名空间的属性）
        Array.from(el.attributes).forEach(attr => {
            if (attr.name.startsWith('mso-') || attr.name.includes(':')) el.removeAttribute(attr.name)
        })
    })
    // font 标签转 span + 内联样式（TinyMCE 默认会剥离 font 标签）
    Array.from(doc.body.querySelectorAll('font')).forEach(font => {
        const span = doc.createElement('span')
        const styles: string[] = []
        if (font.getAttribute('face')) styles.push(`font-family: ${font.getAttribute('face')}`)
        if (font.getAttribute('color')) styles.push(`color: ${font.getAttribute('color')}`)
        if (font.getAttribute('size')) styles.push(`font-size: ${font.getAttribute('size')}`)
        if (styles.length) span.setAttribute('style', styles.join('; '))
        while (font.firstChild) span.appendChild(font.firstChild)
        font.parentNode?.replaceChild(span, font)
    })
    // Word 目录书签锚点（<a name="_Toc...">）是空元素，编辑器会把命名锚点显示为锚点图标（小黑块），无实际用途，移除
    Array.from(doc.body.querySelectorAll('a[name]:not([href])')).forEach(a => {
        if (!a.textContent?.trim()) a.remove()
    })
    const result = doc.body.innerHTML
        // 清理普通注释，保留 <!--[if ...]> / <!--[endif]--> 条件注释（Word 形状 VML 存于其中）
        .replace(/<!--(?!\[(?:if|endif))[\s\S]*?-->/g, '')
        .replace(/[\uF020-\uF0FF]/g, (ch) => mapSymbolChar(ch, true))
    if (symbolChars.mapped || symbolChars.unmapped.length) {
        console.log('[paste] 符号字体字符: 已映射', symbolChars.mapped, '个;',
            '未映射:', symbolChars.unmapped.length ? symbolChars.unmapped.slice(0, 20).join(' ') : '(无)')
    }
    // 下划线填空串 → 定宽占位条，避免两端对齐拉伸导致横线比原文档长
    return normalizeBlankUnderlines(result)
}

// 从 Word/WPS 剪贴板 RTF 中提取 \pict 图片（形状的 PNG 快照也在其中）；
// 返回与文档图片顺序一致的 dataURL 列表（emf/wmf 等浏览器无法显示的格式以空串占位，保持顺序对齐）
const extractRtfImages = (rtf: string): string[] => {
    const images: string[] = []
    const stats = { png: 0, jpeg: 0, unsupported: 0 }
    let idx = 0
    while ((idx = rtf.indexOf('\\pict', idx)) !== -1) {
        const start = rtf.lastIndexOf('{', idx)
        if (start === -1) break
        let depth = 0
        let end = -1
        for (let i = start; i < rtf.length; i++) {
            if (rtf[i] === '{') depth++
            else if (rtf[i] === '}') {
                depth--
                if (depth === 0) { end = i; break }
            }
        }
        if (end === -1) break
        const group = rtf.slice(start, end + 1)
        idx = end + 1
        const mime = /\\pngblip/.test(group) ? 'image/png'
            : /\\jpegblip/.test(group) ? 'image/jpeg'
            : '' // emfblip/wmetafile 等浏览器无法显示，占位跳过
        if (!mime) {
            stats.unsupported++
            images.push('')
            continue
        }
        // hex 数据在首个嵌套组（如 {\*\picprop ...}）之前结束，截断避免 picprop 文本混入图片数据
        const nested = group.indexOf('{', 1)
        const pictHead = nested === -1 ? group : group.slice(0, nested)
        // 去掉 {\pict 与头部控制字（\pngblip \picwN 等，控制字后的一个空格是分隔符），剩余即 hex 数据
        const body = pictHead.replace(/^\{\s*\\pict/, '').replace(/^((\\[a-zA-Z]+-?\d* ?)|\s)+/, '')
        const hex = body.replace(/[^0-9a-fA-F]/g, '')
        const bytes = hex.match(/[0-9a-fA-F]{2}/g) || []
        if (!bytes.length) {
            stats.unsupported++
            images.push('')
            continue
        }
        if (mime === 'image/png') stats.png++
        else stats.jpeg++
        let bin = ''
        for (let i = 0; i < bytes.length; i += 0x8000) {
            bin += String.fromCharCode(...bytes.slice(i, i + 0x8000).map(h => parseInt(h, 16)))
        }
        images.push(`data:${mime};base64,${btoa(bin)}`)
    }
    // 诊断日志：WPS 剪贴板 RTF 可能不含 \pict（数量为 0）或只含 wmf/emf（其他格式），均无法取到图片
    console.log('[paste-rtf] \\pict 组数:', images.length, 'png:', stats.png, 'jpeg:', stats.jpeg,
        '其他(浏览器不可显示):', stats.unsupported)
    return images
}

const readFileAsDataUrl = (file: File): Promise<string> => new Promise((resolve) => {
    const reader = new FileReader()
    reader.addEventListener('load', () => resolve(String(reader.result || '')))
    reader.addEventListener('error', () => resolve(''))
    reader.readAsDataURL(file)
})

// Word/WPS 粘贴的图片与形状以 file:// 引用本地临时缓存（msohtmlclip），浏览器禁止加载会显示裂图；
// 优先取剪贴板文件数据，为空时回退解析剪贴板 RTF 中的 \pict 图片，按出现顺序替换 file:// 引用
const replaceLocalImages = async (html: string, clipboardData: DataTransfer): Promise<string> => {
    if (!/src\s*=\s*["']?file:/i.test(html)) return html
    let dataUrls: string[] = []
    const files = Array.from(clipboardData.files || []).filter(f => /^image\//.test(f.type))
    if (files.length) {
        dataUrls = await Promise.all(files.map(readFileAsDataUrl))
    }
    if (!dataUrls.length) {
        const rtf = clipboardData.getData('text/rtf')
        console.log('[paste] files 为空，回退解析 RTF，rtf 长度:', rtf ? rtf.length : 0)
        if (rtf) dataUrls = extractRtfImages(rtf)
    }
    if (!dataUrls.length) return markMissingImages(html)
    let i = 0
    const replaced = html.replace(/src\s*=\s*(["'])file:[^"']*\1/gi, (m) => {
        const url = dataUrls[i++] || ''
        // 无对应图片数据（如 emf 占位）时保留原引用，保证后续图片顺序不错位
        return url ? `src="${url}"` : m
    })
    return markMissingImages(replaced)
}
// 剪贴板没有携带图片数据时（WPS 复制只给本地临时文件路径，浏览器无法读取），file:// 图片无法加载：
// 替换为占位提示，双击可选择本地图片补上，单击选中后按 Delete 删除
const markMissingImages = (html: string): string => {
    return html.replace(/<img[^>]+src\s*=\s*(["'])file:[^"']*\1[^>]*>/gi, (m) => {
        // 保留原图尺寸（Word 粘贴的 img 带 width/height 属性），占位框与原图等大，版式不乱
        const w = m.match(/\bwidth\s*=\s*["']?(\d+)/i)
        const h = m.match(/\bheight\s*=\s*["']?(\d+)/i)
        const size = w && h ? `width: ${w[1]}px; height: ${h[1]}px; padding: 0; line-height: ${h[1]}px;` : 'padding: 24px 32px;'
        return `<span class="img-paste-failed" contenteditable="false" title="双击选择本地图片补上；单击选中后按 Delete 删除" style="display: inline-block; ${size} border: 1px dashed #C9CDD4; color: #86909C; background: #F7F8FA; cursor: pointer; overflow: hidden; text-align: center; vertical-align: middle;">图片粘贴失败：双击选择本地图片</span>`
    })
}

// Word 目录书签锚点（<a name="_Toc...">）是无内容的空元素，TinyMCE 会把命名锚点渲染成锚点图标（小黑块）。
// 所有进入编辑器的内容统一清除：无 href、无文字内容的 a 标签（自闭合或空配对）直接移除
export const stripEmptyTocAnchors = (html: string): string => {
    return String(html || '')
        .replace(/<a\b(?![^>]*\bhref\b)[^>]*\/>/gi, '')
        .replace(/<a\b(?![^>]*\bhref\b)[^>]*>(?:\s|&nbsp;)*<\/a>/gi, '')
}

// 提取所有 @page 规则的完整文本（花括号配对，兼容 @bottom-center 等嵌套规则导致的截断）
const extractPageRules = (css: string): string[] => {
    const blocks: string[] = []
    const re = /@page[^{]*\{/gi
    let m: RegExpExecArray | null
    while ((m = re.exec(css))) {
        let depth = 1
        let i = re.lastIndex
        while (i < css.length && depth > 0) {
            if (css[i] === '{') depth++
            else if (css[i] === '}') depth--
            i++
        }
        blocks.push(css.slice(m.index, i))
        re.lastIndex = i
    }
    return blocks
}

// 解析 Word/WPS HTML 中的 @page 页面设置（纸张大小、页边距），应用到编辑器页面，
// 使版心宽度与原 Word 文档一致（标题换行、下划线占位、表格居中等都依赖版心宽度）。
// 返回是否取到了页面设置（取不到时调用方可回退解析 RTF）
export const applyWordPageSetup = (html: string, editor: any): boolean => {
    const body = editor?.getBody?.()
    if (!body) return false
    // WPS/Word 会输出多个 @page 规则：第一个常只含 mso-* 私有属性（如 mso-page-border-surround-header），
    // 纸张大小和页边距在后续的 @page Section1 中，需遍历所有规则分别取 size 与 margin
    const blocks = extractPageRules(String(html || ''))
    const pick = (re: RegExp): string => blocks.find(b => re.test(b)) || ''
    const toPx = (v: number, unit: string): number => {
        switch (unit.toLowerCase()) {
            case 'pt': return v * 96 / 72
            case 'cm': return v * 96 / 2.54
            case 'mm': return v * 96 / 25.4
            case 'in': return v * 96
            default: return v
        }
    }
    const sizeM = pick(/[;{\s]size\s*:/i).match(/size\s*:\s*([\d.]+)\s*(pt|px|cm|mm|in)\s+([\d.]+)\s*(pt|px|cm|mm|in)/i)
    if (sizeM) {
        body.style.width = Math.round(toPx(parseFloat(sizeM[1]), sizeM[2])) + 'px'
    }
    // margin 前必须有边界（; 或空白），避免误匹配 mso-header-margin 等
    const marginM = pick(/(?:^|[;{\s])margin\s*:/i).match(/(?:^|[;{\s])margin\s*:\s*([^;}]+)/i)
    if (marginM) {
        const parts = (marginM[1].match(/[\d.]+\s*(?:pt|px|cm|mm|in)/gi) || []).map(s => {
            const v = s.match(/([\d.]+)\s*(pt|px|cm|mm|in)/i)
            return v ? Math.round(toPx(parseFloat(v[1]), v[2])) : 0
        })
        // margin 支持 1/2/4 个值（上右下左），同 CSS 缩写规则
        const [top, right, bottom, left] = parts.length === 1 ? [parts[0], parts[0], parts[0], parts[0]]
            : parts.length === 2 ? [parts[0], parts[1], parts[0], parts[1]]
            : parts.length >= 4 ? parts.slice(0, 4)
            : []
        if (top !== undefined) {
            body.style.padding = `${top}px ${right}px ${bottom}px ${left}px`
        }
    }
    if (!sizeM && !marginM) {
        // 诊断日志：无 size/margin 时版心宽度可能与原 Word 文档不一致（换行位置、下划线长度都会变）
        console.log('[page] 剪贴板 HTML 的 @page 中未找到纸张大小和页边距。@page 原文:',
            blocks.map(b => b.replace(/\s+/g, ' ').slice(0, 200)))
        return false
    }
    // 诊断日志：确认页面设置是否按原 Word 文档应用（版心宽度 = width - 左右 padding）
    console.log('[page] @page 规则数:', blocks.length,
        '→ body width:', body.style.width || '(未设置)', 'padding:', body.style.padding || '(未设置)')
    fitEditorPageZoom(editor)
    return true
}

// WPS 剪贴板 HTML 的 @page 常不含纸张/页边距，但 RTF 头部有 \paperw \margl \margr \margt \margb
//（单位 twip = 1/20 pt），作为回退来源解析应用
export const applyRtfPageSetup = (rtf: string, editor: any): boolean => {
    const body = editor?.getBody?.()
    if (!body) return false
    const grab = (key: string): number => {
        const m = String(rtf || '').match(new RegExp('\\\\' + key + '(\\d+)'))
        return m ? parseInt(m[1], 10) : 0
    }
    const twipToPx = (v: number): number => Math.round(v / 20 * 96 / 72) // twip → pt → px
    const w = grab('paperw')
    if (!w) return false
    body.style.width = twipToPx(w) + 'px'
    const t = grab('margt'); const r = grab('margr'); const b = grab('margb'); const l = grab('margl')
    if (t || r || b || l) {
        body.style.padding = `${twipToPx(t)}px ${twipToPx(r)}px ${twipToPx(b)}px ${twipToPx(l)}px`
    }
    console.log('[page] 页面设置取自 RTF（twip）: paperw', w, 'margins(t,r,b,l):', [t, r, b, l],
        '→ body width:', body.style.width, 'padding:', body.style.padding || '(未设置)')
    fitEditorPageZoom(editor)
    return true
}

// 编辑区宽度不足一页时，用 zoom 等比缩放整个页面（同 Word 的显示比例）：
// 布局仍按原页宽计算，仅视觉缩小，换行位置、下划线长度与原 Word 文档完全一致。
// 不能用 max-width 压缩页面宽度，否则版心变窄、版式与 Word 不符
export const fitEditorPageZoom = (editor: any) => {
    const body = editor?.getBody?.()
    const win = editor?.getWin?.()
    if (!body || !win || !win.innerWidth) return // 编辑器隐藏（如向导未切到本步）时跳过，显示后由 ResizeObserver 重算
    const pageW = parseFloat(body.style.width || '') || 794
    const avail = win.innerWidth - 32 // 两侧灰色画布边距
    const zoom = avail >= pageW ? '' : String(Math.max(0.3, Math.round(avail / pageW * 100) / 100))
    if ((body.style.zoom || '') !== zoom) body.style.zoom = zoom
}

// 模板/素材内容中的相对路径图片地址拼接服务源，避免插入编辑器后裂图
export const resolveRelativeImageSrc = (html: string): string => {
    const host = process.env.VUE_APP_APIHOST || ''
    if (!host.startsWith('http')) return html
    let origin = ''
    try { origin = new URL(host).origin } catch (e) { return html }
    if (!origin) return html
    return String(html || '')
        // 以 / 开头的相对路径
        .replace(/(<img[^>]+src=)(["'])(\/[^"']*)\2/gi, (m, p1, q, p2) => `${p1}${q}${origin}${p2}${q}`)
        // 不带 / 的相对路径（如 images/xxx.png、./images/xxx.png）
        .replace(/(<img[^>]+src=)(["'])((?!(?:https?|data|blob|file):|\/{2})[^"']+)\2/gi, (m, p1, q, p2) => `${p1}${q}${origin}/${p2.replace(/^\.\//, '')}${q}`)
}

// Chrome 不渲染 VML，将 Word 形状（v:shape/v:rect/v:oval/v:line 等）转换为可渲染的 HTML：
// 定位/尺寸/旋转等通用样式保留，填充色/线条色转 background/border，v:imagedata 转 img
export const convertVmlShapes = (html: string): string => {
    if (!/<v:[a-z]+/i.test(html || '')) return html
    const doc = new DOMParser().parseFromString(String(html), 'text/html')
    // VML style 中的通用 CSS 属性保留，rotation 转 transform
    const pickStyle = (el: Element): string[] => {
        const styles: string[] = []
        String(el.getAttribute('style') || '').split(';').forEach(d => {
            const i = d.indexOf(':')
            if (i < 0) return
            const prop = d.slice(0, i).trim().toLowerCase()
            const val = d.slice(i + 1).trim()
            if (!prop || !val) return
            if (prop.startsWith('mso-') || prop.startsWith('v-') || prop.includes(':')) return
            if (prop === 'rotation') {
                styles.push(`transform: rotate(${val}deg)`)
                return
            }
            styles.push(`${prop}: ${val}`)
        })
        return styles
    }
    // 填充/线条属性转背景与边框
    const fillStrokeStyle = (el: Element): string[] => {
        const styles: string[] = []
        if (el.getAttribute('filled') === 'f' || el.getAttribute('filled') === 'false') {
            styles.push('background: transparent')
        } else if (el.getAttribute('fillcolor')) {
            styles.push(`background: ${el.getAttribute('fillcolor')}`)
        }
        if (el.getAttribute('stroked') === 'f' || el.getAttribute('stroked') === 'false') {
            styles.push('border: none')
        } else if (el.getAttribute('strokecolor')) {
            styles.push(`border: 1px solid ${el.getAttribute('strokecolor')}`)
        }
        return styles
    }
    const replaceEl = (el: Element, tag: string, styles: string[]) => {
        const div = doc.createElement(tag)
        const css = styles.filter(Boolean).join('; ')
        if (css) div.setAttribute('style', css)
        while (el.firstChild) div.appendChild(el.firstChild)
        el.parentNode?.replaceChild(div, el)
        return div
    }
    // 形状容器：v:shape/v:rect/v:roundrect/v:oval → div（oval 加圆角）
    doc.body.querySelectorAll('v\\:shape, v\\:rect, v\\:roundrect, v\\:oval').forEach(el => {
        const styles = [...pickStyle(el), ...fillStrokeStyle(el)]
        if (!styles.some(s => s.startsWith('position'))) styles.unshift('position: absolute')
        if (el.tagName.toLowerCase() === 'v:oval') styles.push('border-radius: 50%')
        replaceEl(el, 'div', styles)
    })
    // 线条：v:line → 细条 div
    doc.body.querySelectorAll('v\\:line').forEach(el => {
        const styles = ['height: 0', ...pickStyle(el)]
        if (!styles.some(s => s.startsWith('position'))) styles.unshift('position: absolute')
        const color = el.getAttribute('strokecolor') || '#000'
        styles.push(`border-top: 1px solid ${color}`)
        replaceEl(el, 'div', styles)
    })
    // 形状图片：v:imagedata → img
    doc.body.querySelectorAll('v\\:imagedata').forEach(el => {
        const img = doc.createElement('img')
        const src = el.getAttribute('src') || ''
        if (src) img.setAttribute('src', src)
        img.setAttribute('style', 'width: 100%; height: 100%;')
        el.parentNode?.replaceChild(img, el)
    })
    // 文本框：v:textbox → div（内容保留）
    doc.body.querySelectorAll('v\\:textbox').forEach(el => {
        replaceEl(el, 'div', ['width: 100%', 'height: 100%', 'box-sizing: border-box'])
    })
    // 其余 VML 辅助元素（fill/stroke/path/formulas 等）不影响显示，移除
    doc.body.querySelectorAll('v\\:fill, v\\:stroke, v\\:path, v\\:formulas, v\\:f, v\\:h, v\\:handles, v\\:shapetype').forEach(el => el.remove())
    return doc.body.innerHTML
}

const baseConfig = {
    suffix: '.min', // 指定加载
    base_url: './tinymce', // 告诉 TinyMCE 去这个路径找资源
    license_key: 'gpl', // TinyMCE 7 自托管必须声明许可（GPL 开源路径）
    menubar: false,
    language: 'zh_CN',
    branding: false,
    toolbar_mode: 'wrap',
    elementpath: false,
     // 设置：非iframe，使用的配置
    inline: true,
    fixed_toolbar_container: '#tinyToolbar',
    
    statusbar: false,
    plugins: 'lists table image link fullscreen code quickbars', // fontsize

    // 选中图片时显示浮动工具条（图片属性/编辑）
    image_quick_toolbar: 'image',

    paste_data_images: true,

    // 保真模式：关闭 HTML 校验清理，保留 Word/模板内容中的形状(v:shape)、style 块等，避免被剔除
    verify_html: false,
    // 保留 <!--[if ...]> 条件注释（Word 形状的 VML 定义存于其中）
    allow_conditional_comments: true,
    // 声明 Word VML/Office 命名空间元素为合法自定义元素
    custom_elements: '~v:shape,~v:shapetype,~v:group,~v:rect,~v:oval,~v:line,~v:roundrect,~v:polyline,~v:curve,~v:arc,~v:imagedata,~v:fill,~v:stroke,~v:path,~v:textbox,~v:formulas,~v:f,~v:h,~v:handles,~o:lock,~o:OLEObject,~w:wrap,~w:anchorlock',
    // 允许 body 下存在 style 标签（Word/模板内容的样式块）
    valid_children: '+body[style]',

    paste_as_text: false, // 保留格式
    paste_preprocess: (plugin, args) => {
        // 符号字体（Wingdings/Symbol/Webdings）私用区字符兜底映射（Word 内容已在 Paste 事件中拦截处理）
        args.content = String(args.content || '').replace(/[\uF020-\uF0FF]/g, (ch) => SYMBOL_FONT_MAP[ch] || ch)
    },
    
    // 字体
    font_family_formats: '仿宋=仿宋, FangSong; 宋体=宋体, SimSun; 楷体=楷体, KaiTi; 黑体=黑体, SimHei; Arial=arial,helvetica,sans-serif; Courier New=courier new,courier,monospace;',
    
    // 背景颜色、字体颜色
    color_map: [
        '#FBEEB8', 'Light Yellow',
        '#BFEDD2', 'Light Green',
        '#F8CAC6', 'Light Red',
        '#ECCAFA', 'Light Purple',
        '#C2E0F4', 'Light Blue',
        '#2DC26B', 'Green',
        '#F1C40F', 'Yellow',
        '#E03E2D', 'Red',
        '#B96AD9', 'Purple',
        '#3598DB', 'Blue',
        '#169179', 'Dark Turquoise',
        '#E67E23', 'Orange',
        '#BA372A', 'Dark Red',
        '#843FA1', 'Dark Purple',
        '#236FA1', 'Dark Blue',
        '#ECF0F1', 'Light Gray',
        '#CED4D9', 'Medium Gray',
        '#95A5A6', 'Gray',
        '#7E8C8D', 'Dark Gray',
        '#34495E', 'Navy Blue',
        '#000000', 'Black',
        '#ffffff', 'White'
    ],
    toolbar: [
        'fontfamily customfontsize customlineheight indent2chars', // fontsize H1 H2 H3 H4 H5 H6 | blocks
        'bold italic underline strikethrough | forecolor backcolor removeformat | bullist numlist superscript subscript | undo redo | alignleft aligncenter alignright alignjustify | outdent indent | table | hr charmap pagebreak | link image templatelibrary code fullscreen',
    ],

    // 添加自定义格式
    formats: {
        indent2chars: { selector: 'p', styles: { 'text-indent': '2em' } },
    },

    // plugins: 'lists link image table code help wordcount fontfamily fontsize formatselect',
    // 字体大小
    // font_size_formats: '42pt 36pt',
    // 样式
    // style_formats: [
        // {
        //     title: 'styles',
        //     items: [
        //         { title: '初号（42pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '42pt' } },
        //         { title: '小初（36pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '36pt' } },
        //         { title: '一号（26pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '26pt' } },
        //         { title: '小一（24pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '24pt' } },
        //         { title: '二号（22pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '22pt' } },
        //         { title: '小二（18pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '18pt' } },
        //         { title: '三号（16pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '16pt' } },
        //         { title: '四号（14pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '14pt' } },
        //         { title: '五号（10.5pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '10.5pt' } },
        //         { title: '小五（9pt）', inline: 'span', classes: 'tiny-select-font-size', styles: { fontSize: '9pt' } },
        //     ]
        // },
        // { title: 'Headings', items: [
        //     { title: 'Heading 1', format: 'h1' },
        //     { title: 'Heading 2', format: 'h2' },
        //     { title: 'Heading 3', format: 'h3' },
        //     { title: 'Heading 4', format: 'h4' },
        //     { title: 'Heading 5', format: 'h5' },
        //     { title: 'Heading 6', format: 'h6' }
        //   ]},
    // ],
    // 上传图片
     selector: 'editor#edit-image',
     image_title: true,
     file_picker_types: 'image', //指定所需的文件选择器类型:file、image和media
     images_file_types: 'jpeg,png,jpg,svg,webp',
     automatic_uploads: true,
     image_dimensions: true,  // 显示宽度和高度输入框
     object_resizing: 'table,img,figure.image', // 允许拖拽调整大小（TinyMCE 7 配置项已从 object_resize 更名为 object_resizing）
    //  image_advtab: true,      // 新增：显示高级图片设置选项卡
    //  image_class_list: [      // 新增：添加图片样式类
    //     { title: '默认', value: '' },
    //     { title: '响应式', value: 'img-responsive' }
    // ],
    // images_upload_url: '/upload', //上传方式1：图片上传地址填写images_upload_url和images_upload_base_path
    // images_upload_base_path: '/some/basepath',
    // 图片"上传"：转为 dataURL 内嵌，避免 blob: 地址保存后失效（重新打开文档图裂）
    images_upload_handler: (blobInfo) => new Promise<string>((resolve) => {
        const reader = new FileReader()
        reader.addEventListener('load', () => resolve(String(reader.result || '')))
        reader.addEventListener('error', () => resolve(blobInfo.blobUri()))
        reader.readAsDataURL(blobInfo.blob())
    }),
    //用于自定义文件选择器的回调函数，允许你控制文件选择器的行为，例如添加文件类型限制、自定义文件处理逻辑等
    file_picker_callback: (cb, value, meta) => {
        const input = document.createElement('input');
        input.setAttribute('type', 'file');
        input.setAttribute('accept', 'image/*');

        input.addEventListener('change', (e) => {
            const file = (e.target as HTMLInputElement).files[0];
            const reader = new FileReader();
            reader.addEventListener('load', () => {
                // 直接使用 dataURL，随文档保存持久化（blob: 地址刷新后失效会导致图裂）；
                // 不指定宽高，超出 Word 版心时由加载监听等比缩小
                cb(reader.result as string,
                { title: file.name,
                  class: ''  // 默认不应用响应式类
                 });
            });
            reader.readAsDataURL(file);
        });
        input.click();
    },
 
}

const initConfig = {
    ...baseConfig,
   
    // 注册自定义按钮
    setup: (editor) => {
        editor.ui.registry.addButton('indent2chars', {
            text: '段落缩进',
            tooltip: '段落缩进2字符',
            onAction: () => {
                editor.execCommand('mceToggleFormat', false, 'indent2chars');
            }
        });
        editor.ui.registry.addMenuButton('customfontsize', {
            text: '字号',
            fetch: callback => {
                const sizes = [
                    { text: '初号', value: '42pt' },
                    { text: '小初', value: '36pt' },
                    { text: '一号', value: '26pt' },
                    { text: '小一', value: '24pt' },
                    { text: '二号', value: '22pt' },
                    { text: '小二', value: '18pt' },
                    { text: '三号', value: '16pt' },
                    { text: '四号', value: '14pt' },
                    { text: '小四', value: '12pt' },
                    { text: '五号', value: '10.5pt' },
                    { text: '小五', value: '9pt' },
                    { text: '六号', value: '7.5pt' },
                    { text: '小六', value: '6.5pt' },
                    { text: '七号', value: '5.5pt' },
                    { text: '八号', value: '5pt' },
                    { text: '5', value: '5pt' },
                    { text: '5.5', value: '5.5pt' },
                    { text: '6.5', value: '6.5pt' },
                    { text: '7.5', value: '7.5pt' },
                    { text: '8', value: '8pt' },
                    { text: '9', value: '9pt' },
                    { text: '10', value: '10pt' },
                    { text: '10.5', value: '10.5pt' },
                    { text: '11', value: '11pt' },
                    { text: '12', value: '12pt' },
                    { text: '14', value: '14pt' },
                    { text: '16', value: '16pt' },
                    { text: '18', value: '18pt' },
                    { text: '20', value: '20pt' },
                    { text: '22', value: '22pt' },
                    { text: '24', value: '24pt' },
                    { text: '26', value: '26pt' },
                    { text: '28', value: '28pt' },
                    { text: '36', value: '36pt' },
                    { text: '48', value: '48pt' },
                    { text: '72', value: '72pt' },
                ];
            
                callback(sizes.map(size => ({
                    type: 'menuitem',
                    text: size.text,
                    onAction: () => {
                    editor.formatter.register(`customfontsize-${size.value}`, {
                        inline: 'span',
                        styles: { fontSize: size.value },
                        classes: 'tiny-select-font-size'
                    });
                    editor.formatter.apply(`customfontsize-${size.value}`);
                    }
                })));
            }
        });
        editor.ui.registry.addMenuButton('customlineheight', {
            text: '行距',
            fetch: callback => {
                const lineHeights = [
                    { text: '1', value: '1' },
                    { text: '1.15', value: '1.15' },
                    { text: '1.5', value: '1.5' },
                    { text: '2', value: '2' },
                    { text: '2.5', value: '2.5' },
                    { text: '3', value: '3' },
                ];
        
                callback(lineHeights.map(lh => ({
                    type: 'menuitem',
                    text: lh.text,
                    onAction: () => {
                        editor.formatter.register(`customlineheight-${lh.value}`, {
                            block: 'p',
                            styles: { lineHeight: lh.value },
                            classes: 'tiny-line-height'
                        });
                        editor.formatter.apply(`customlineheight-${lh.value}`);
                        // 清除选中块内联在子元素上的行距（Word/WPS 粘贴内容 span 带内联 line-height，会覆盖段落行距导致设置不生效）
                        // 必须用 dom.setStyle 清除：TinyMCE 序列化时以 data-mce-style 镜像为准，直接改 style 属性会被还原
                        editor.selection.getSelectedBlocks().forEach((block: HTMLElement) => {
                            block.querySelectorAll('[style*="line-height"], [data-mce-style*="line-height"]').forEach((el: HTMLElement) => {
                                editor.dom.setStyle(el, 'line-height', '')
                            })
                        });
                    }
                })));
            }
        });
        editor.ui.registry.addMenuButton('templatelibrary', {
            // text: '',
            icon: 'duplicate', // 使用内置图标增强视觉识别
            fetch: async (callback) => {
                try {
                // 1. 获取模板数据
                const templates = await getTemplateList();
                // 2. 处理无数据情况
                if (templates.length === 0) {
                    callback([{
                        type: 'menuitem',
                        text: '暂无模板数据',
                        enabled: false // 禁用菜单项
                        }]);
                    return;
                }
                // 3. 生成菜单选项（严格遵循官网menu item格式）
                const menuItems = templates.map(template => ({
                    type: 'menuitem',
                    text: template.text,
                    onAction: async () => {
                         // 显示加载状态
                        editor.setProgressState(true);
                        try {
                            const detailContent = await getTemplateDetail(template.value);
                            if (detailContent.content) {
                                // 模板带 Word 页面设置时同步应用，保证版心宽度与原文档一致
                                applyWordPageSetup(detailContent.content, editor)
                                // 清空选区并插入内容
                                editor.selection.setContent('');
                                editor.insertContent(normalizeBlankUnderlines(convertVmlShapes(resolveRelativeImageSrc(detailContent.content))));
                                // 插入成功后滚动到内容末尾
                                editor.selection.select(editor.getBody(), true);
                                editor.selection.collapse(false);
                            } else {
                                editor.notificationManager.open({
                                    text: '未找到模板内容',
                                    type: 'warning'
                                });
                            }
                        } catch (error) {
                            editor.notificationManager.open({
                                text: '模板插入失败',
                                type: 'error'
                            });
                        } finally {
                            // 隐藏加载状态
                            editor.setProgressState(false);
                        }
                    // editor.insertContent(`<!-- 模板 ${template.text} 开始 -->\n${detailContent.content}\n<!-- 模板 ${template.text} 结束 -->`);
                    }
                }));
                // 4. 调用callback传递菜单配置
                callback(menuItems);
                        // 添加CSS样式规则来设置菜单的最大高度和滚动条
                // 检查是否已存在样式规则，避免重复添加
                if (!document.getElementById('templatelibrary-menu-styles')) {
                    const style = document.createElement('style');
                    style.id = 'templatelibrary-menu-styles';
                    style.textContent = `
                        /* 为模板库下拉菜单添加最大高度和滚动条 */
                        .tox .tox-menu.tox-collection.tox-collection--list {
                            max-height: 400px !important;
                            overflow-y: auto !important;
                        }
                    `;
                    document.head.appendChild(style);
                }
                } catch (error) {
                    console.error('模板库菜单生成失败:', error);
                    callback([{
                        type: 'menuitem',
                        text: '加载失败，请重试',
                        enabled: false
                    }]);
                }
            },
        });
        editor.ui.registry.addButton('superscript', {
            icon: 'superscript',
            tooltip: '上标',
            onAction: () => {
                editor.execCommand('Superscript');
            }
        });
        editor.ui.registry.addButton('subscript', {
            icon: 'subscript',
            tooltip: '下标',
            onAction: () => {
                editor.execCommand('Subscript');
            }
        });
        editor.ui.registry.addButton('custombullist', {
            icon: 'unordered-list',
            tooltip: '无序列表',
            onAction: () => {
                editor.execCommand('InsertUnorderedList');
            }
        });
        editor.ui.registry.addButton('customnumlist', {
            icon: 'ordered-list',
            tooltip: '有序列表',
            onAction: () => {
                editor.execCommand('InsertOrderedList');
            }
        });
        // 占位按钮：宽度34px
        editor.ui.registry.addButton('emptyspace', {
            tooltip: '占位按钮',
            enabled: false,
            onAction: () => {},
        });
        editor.on('Paste', (e) => {
            const clipboardData = (e as ClipboardEvent).clipboardData;            if (!clipboardData) return
            const html = clipboardData.getData('text/html');
            if (!html) return
            state.pasteWPSText = html
            // 诊断日志：排查形状/图片粘贴问题时，查看剪贴板携带的数据类型与图片数量
            console.log('[paste] types:', clipboardData.types, 'files:', clipboardData.files?.length,
                'file:// 引用数:', (html.match(/src\s*=\s*["']?file:/gi) || []).length)
            // Word/WPS 内容：类样式内联后自行插入，避免 <style> 块被丢弃导致字体字号丢失
            // WPS 的 HTML 不含 mso- 特征，用 <o:p>、xmlns:o、text-justify:inter-ideograph、ksohtml 补充识别
            const isOfficeHtml = /mso-|class="?Mso|Wingdings|Webdings|<o:p[\s>]|xmlns:o|ksohtml|text-justify\s*:\s*inter-ideograph/i.test(html)
            if (isOfficeHtml) {
                e.preventDefault()
                // 按原 Word/WPS 文档的页面设置（纸张大小、页边距）调整编辑器页面，保证版心宽度一致；
                // WPS 的 @page 常缺纸张/页边距，取不到时回退解析剪贴板 RTF 的 \paperw \margl 等参数
                if (!applyWordPageSetup(html, editor)) {
                    const rtf = clipboardData.getData('text/rtf')
                    if (rtf) applyRtfPageSetup(rtf, editor)
                }
                replaceLocalImages(wordHtmlToInline(html), clipboardData).then(content => {
                    editor.insertContent(content)
                })
            }
        });
        // 任何路径（粘贴/生成/模板/素材）进入编辑器的内容，统一清除 Word 目录书签空锚点，
        // 否则 TinyMCE 会把 <a name="_Toc..."> 命名锚点渲染成锚点图标（小黑块）
        editor.on('BeforeSetContent', (e: any) => {
            if (e.content && e.content.includes('<a')) e.content = stripEmptyTocAnchors(e.content)
        });
        // 图片粘贴失败占位提示：单击选中整个占位块，按 Delete/Backspace 即可删除；双击选择本地图片补上
        editor.on('click', (e) => {
            const target = e.target as HTMLElement
            const el = target?.closest?.('.img-paste-failed')
            if (el) editor.selection.select(el as Element)
        });
        editor.on('dblclick', (e) => {
            const target = e.target as HTMLElement
            const el = target?.closest?.('.img-paste-failed') as HTMLElement
            if (!el) return
            const input = document.createElement('input')
            input.setAttribute('type', 'file')
            input.setAttribute('accept', 'image/*')
            input.addEventListener('change', () => {
                const file = input.files?.[0]
                if (!file) return
                const reader = new FileReader()
                reader.addEventListener('load', () => {
                    // 用本地图片替换占位块（dataURL 随文档保存），沿用占位框（原图）尺寸保持版式；
                    // 尺寸写属性而非内联样式，超出版心时 max-width 等比缩小且不影响后续拖拽改尺寸
                    const img = editor.getDoc().createElement('img')
                    img.setAttribute('src', String(reader.result || ''))
                    const w = parseInt(el.style.width || '', 10)
                    const h = parseInt(el.style.height || '', 10)
                    if (w) img.setAttribute('width', String(w))
                    if (h) img.setAttribute('height', String(h))
                    img.setAttribute('style', 'max-width: 100%; height: auto;')
                    el.parentNode?.replaceChild(img, el)
                    editor.nodeChanged()
                })
                reader.readAsDataURL(file)
            })
            input.click()
        });
        // 图片加载后超出 Word 版心的，等比缩小到版心宽度（写入 width/height 属性，
        // 只在加载时执行一次，之后用户可通过对话框/拖拽手柄自由调整尺寸）
        editor.on('init', () => {
            editor.getBody().addEventListener('load', (e) => {
                const img = e.target as HTMLImageElement
                if (img?.tagName !== 'IMG') return
                const body = editor.getBody()
                // 版心宽度 = 页面宽度 - 左右页边距（padding）
                const cs = body.ownerDocument.defaultView?.getComputedStyle(body)
                const maxW = body.clientWidth - (parseFloat(cs?.paddingLeft || '0') + parseFloat(cs?.paddingRight || '0'))
                const curW = parseInt(img.getAttribute('width') || '', 10) || img.naturalWidth
                if (!maxW || !curW || curW <= maxW || !img.naturalWidth) return
                const ratio = (img.naturalHeight || img.height) / img.naturalWidth
                img.setAttribute('width', String(Math.round(maxW)))
                img.setAttribute('height', String(Math.round(maxW * ratio)))
            }, true)
        });

        // 强制打开toolbar显示
        editor.on('init', () => {
            editor.focus(); // 💡关键代码：触发 focus，让 toolbar 出现
            // 窄编辑区时等比缩放页面（同 Word 显示比例）；编辑器在向导步骤中初始为隐藏，
            // 用 ResizeObserver 监听 iframe 尺寸变化（步骤切换显示、窗口缩放都会触发）重算缩放
            fitEditorPageZoom(editor)
            const ifr = editor.iframeElement
            if (window.ResizeObserver && ifr) {
                new ResizeObserver(() => fitEditorPageZoom(editor)).observe(ifr)
            } else {
                editor.getWin().addEventListener('resize', () => fitEditorPageZoom(editor))
            }
        });
        // 强制打开toolbar显示
        editor.on('blur', () => {
            // 重新插入 toolbar，或阻止其被隐藏
            nextTick(() => {
                const toolbar = document.querySelector('#tinyToolbar .tox-tinymce-inline');
                console.log(toolbar)
                if (toolbar) {
                  (toolbar as any).style.display = 'block';
                }
            })
        });
        // 强制打开toolbar显示
        editor.on('focus', () => {
            const toolbar = document.querySelector('#tinyToolbar .tox-tinymce-inline');
            if (toolbar) {
              (toolbar as any).style.display = 'block';
            }
        });
    }
}
const getTemplateList = (): Promise<Array<{text: string; value: string}>> => {
  // 明确返回Promise类型，确保异步数据正确传递
  return templatePageQuery({pageNo: 1, pageSize: 20})
    .then((res: any) => {
      if (res?.records && Array.isArray(res.records)) {
        return res.records.map((item: any) => ({
          text: item.templateName || '未命名模板', // 增加默认值处理
          value: String(item.templateId) //id
        }));
      }
      return []; // 确保始终返回数组
    })
    .catch((error: any) => {
      console.error('模板数据获取失败:', error);
      return []; // 错误时返回空数组，避免按钮注册失败
    });
};
const getTemplateDetail = (id: string): Promise<{title: string; content: string}> => {
  return templateDetail(id)  
    .then((res: any) => {
      if (res?.code === 200 && res?.data) {  
        return {
          title: res.data.fileInfo?.baseName || '无标题模板',
          content: typeof res.data.templateContent === 'string' 
            ? res.data.templateContent 
            : JSON.stringify(res.data.templateContent || '')
        };
      }
      return { title: '', content: '' };
    })
    .catch((error: any) => {
      console.error('模板详情获取失败:', error);
      return { title: '', content: '模板加载失败，请重试' };
    });
};
const initIframeConfig = {
    ...initConfig,

    // 设置：非iframe，使用的配置
    inline: false,
    fixed_toolbar_container: null,

    // 设置iframe时使用的样式
    content_style: contentStyle,
}
export {
    baseConfig,
    initConfig,
    initIframeConfig,
    getTemplateList,
    getTemplateDetail
}