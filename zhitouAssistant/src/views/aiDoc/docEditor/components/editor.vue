<template>
    <div class="editor—wrapper">
        <div class="editor">

            <!-- 编辑器：头部工具栏 -->
           <!-- <div class="tiny-editor-box" :class="['columnFlex g-flex-1 w-full overflow-hidden']">
                <div class="tiny-editor-banner" :class="['w-full']" id="tinyToolbar"></div>-->
                <!-- 编辑器：内容区域 -->
               <!-- <editor class="tiny-editor" id="edit-image" :init="initConfig" v-model="form.editor" @mouseup="onMouseup" @click.left="hideRightMenu" @click.right="showRightMenu" />
                
                <editorCheckPreview />
            </div>-->

             <div class="tox-tinymce-iframe-box columnFlex g-flex-1 w-full overflow-hidden">
                <!-- 审查/保存/导出：固定在编辑器内第一行工具栏右侧，不随内容滚动 -->
                <div class="export-btn">
                    <el-button class="" type="primary" @click="onReview">审查</el-button>
                    <!-- 临时入口：为历史文档补传招标原文档（抽取投标文件模板并保存 bidTemplateId），存量数据刷完后下线 -->
                    <el-button v-if="!docBaseInfo.bidTemplateId" class="" type="primary" @click="uploadOriginalDoc">上传原文档</el-button>
                    <el-button class="" type="primary" @click="importDocx">导入docx</el-button>
                    <el-button class="" type="primary" :loading="page.saving" @click="saveDoc">{{ page.saving ? '保存中' : '保存' }}</el-button>
                    <el-button class="" type="primary" @click="exportFullArticle">导出</el-button>
                </div>
                <editor class="h-full" id="tinyEditor" :init="initIframeConfig" v-model="form.editor" model-events="change undo redo" @init="onEditorInit" @mouseup="onMouseup" @click.left="hideRightMenu" @click.right="showRightMenu" />
                <editorCheckPreview />
            </div>
        </div>
        
        <div class="footer" v-if="docBaseInfo.status === 'progress'">
            <el-divider class="g-m-b-16" />
            <el-button :color="getThemeConfig.primaryColor" @click="stopCreateArticle">停止生成</el-button>
        </div>
        
        <div class="message g-flex" :class="page.showSaveMessage && 'show'">
            <el-alert title="保存成功" :closable="false" type="success" show-icon />
        </div>
        
        <aiTip></aiTip>
    </div>
    <!-- 选中文字右侧菜单 -->
    <div class="right-menu" :style="page.rightMenuStyle" @mousedown.prevent v-if="page.rightMenuShow">
        <rightMenu @choose="onChooseMenu" />
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, onUnmounted, reactive, ref, toRefs, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { menus, editorConfig, toolbarConfig } from '@/views/components/editor/service/menu.js'
import { chooseMenu, getMenuConfig, logLastCursorDom, removeHighlight } from './service/editor'
import rightMenu from './components/rightMenuRow.vue'
import { ElMessage, ElLoading } from 'element-plus'
import { docSave } from './service/api'
import { debounce } from '@/utils/index'
import { off } from 'codemirror'
import { exportHTMLTextToWord } from './service/utils'
import { openDownloadDialog } from '@/utils/download'
import { createSmartScroll } from '@/utils/smartScroll'
import useScrollToBottom from '@/utils/useScrollToBottom'
import getThemeConfig from '@/theme/index'
import aiTip from './aiTip.vue'
import editorCheckPreview from './editorCheckPreview.vue'

import tinymce from 'tinymce'
import 'tinymce/tinymce' // 核心
import 'tinymce/icons/default' // 图标
import 'tinymce/themes/silver' // 主题
import 'tinymce-i18n/langs/zh_CN.js' // 中文语言包

import Editor from '@tinymce/tinymce-vue'

import { initConfig,initIframeConfig,resolveRelativeImageSrc,convertVmlShapes,applyWordPageSetup,normalizeBlankUnderlines,fitEditorPageZoom } from '@/assets/js/tinyEditorConfig'
import { renderDocxFileToHtml, loadBidTemplateDoc } from './service/styledSectionExtract'
import { extractBidTemplate } from '@/agent/api'
import EventBus from '@/utils/eventBus';
let editor
let autoSaveTimer: ReturnType<typeof setTimeout> | null = null

let smartScroll: ReturnType<typeof createSmartScroll>
export default defineComponent({
    props: {
        data: {
            type: String,
        },
        docBaseInfo: {
            type: Object,
        },
        changeArea: {
            type: Object,
        },
        catalog: {
            type: Array,
        },
    },
    components: {
        aiTip,
        rightMenu,
        editorCheckPreview,
        Editor,
    },
    emits: ['editorChange', 'update:changeArea', 'onChooseMenu', 'stopCreateArticle', 'judgeCreateDocId', 'setBidTemplateId'],
    setup(prop, { emit }) {
        const route = useRoute()
        const router = useRouter()
        const state = reactive({
            page: {
                showSaveMessage: false,
                saving: false, // 文档保存中（大文档保存请求耗时较长，按钮转圈并防重复提交）

                rightMenuShow: false,
                rightMenuStyle: {
                    top: '0px',
                    left: '0px',
                },

                selectedText: '',
                smartFillSelectedHtml: '', // 智能填写：点击菜单时捕获的选区 HTML（模板入参）
                smartFillBookmark: null, // 智能填写：选区书签（回填定位）
                selection: {}, // 选中的
                selected: {}, // 选中后上色高亮的

                maxContentWidth: 1000, // 编辑器最大内容宽度

                prevCharStyle: '', // 上一个选中文本的样式

                lastCursorBookmark: null, // 正文最后鼠标操作位置（TinyMCE 书签）
            },
            tinyConfig: {
                apiKey: process.env.VUE_APP_TINY_API_KEY
            },
            form: {
                editor: '',
                paragraph:''
            }
        })

        // 生成文章更新：流式生成时 prop.data 每秒数十次变化，每次变化最终都会全量 setContent
        // （TinyMCE 解析并重建整个 DOM，内容越大越慢，总分片数 × 全量重建 = O(n²)），
        // 主线程被持续打满 → 浏览器"页面没有响应"。
        // 这里做 throttle：leading 立即渲染首帧（目录生成/抽取替换等单次操作即时反馈），
        // 流式期间按 250ms 合并刷新（视觉无感），trailing 保证最后一次分片后内容完整落地
        let updateDataTimer: ReturnType<typeof setTimeout> | null = null
        let lastUpdateAt = 0
        watch(() => prop.data, () => {
            const now = Date.now()
            const elapsed = now - lastUpdateAt
            if (elapsed >= 250) {
                lastUpdateAt = now
                updateData()
            } else if (!updateDataTimer) {
                updateDataTimer = setTimeout(() => {
                    updateDataTimer = null
                    lastUpdateAt = Date.now()
                    updateData()
                }, 250 - elapsed)
            }
        })

        // 首次生成文章，在结束时，自动保存数据
        watch(() => prop.docBaseInfo.status, () => {
            const {status, renderScene} = prop.docBaseInfo
            const needAutoSave = renderScene === 'create' && (status === 'end' || status === 'error')
            // console.log('watch---', status, renderScene, needAutoSave);
            if (needAutoSave) {
                emit('editorChange')
                saveDoc()
            }
        })

        // watch(() => state.form.editor, () => {
        //     // 内容变化，自动保存
        //     const {status} = prop.docBaseInfo
        //     if (status === 'end') {
        //         // emit('editorChange')
        //         // autoSave()
        //     }
        // }, { deep: true })

        // 内容变化后防抖静默保存：生成结束或被编辑过的正文，8 秒无改动即落库，
        // 避免"刷新后正文丢失"（原先只有生成结束时那一次保存，保存失败或无保存触发时无处可恢复）
        let autoSaveTimer: ReturnType<typeof setTimeout> | null = null
        watch([() => state.form.editor, () => prop.docBaseInfo.status], () => {
            const st = prop.docBaseInfo.status
            // 生成中（start/progress）不保存，避免流式高频写库
            if (st !== 'end' && st !== 'error') {
                if (autoSaveTimer) {
                    clearTimeout(autoSaveTimer)
                    autoSaveTimer = null
                }
                return
            }
            if (autoSaveTimer) clearTimeout(autoSaveTimer)
            autoSaveTimer = setTimeout(() => {
                autoSaveTimer = null
                const cur = prop.docBaseInfo.status
                if ((cur === 'end' || cur === 'error') && prop.docBaseInfo.docId) {
                    saveDoc(true)
                }
            }, 8000)
        })

        // 插入文本
        watch(() => prop.changeArea, () => {
            updateText()
        }, { deep: true })

        // ===== 流式增量渲染：只把新增片段追加到编辑器末尾，避免每个分片全量 setContent =====
        // renderedHtml：已落地到编辑器的基准内容（全量路径重置为完整 html；增量路径随插入推进）
        let renderedHtml = ''
        // pendingDelta：上个增量窗口被截断在标签内部的内容，留待下个窗口拼接（避免产生碎片节点）
        let pendingDelta = ''
        // 容器级闭合标签：安全插入边界。li/tr/td/th 不算——它们闭合时外层 ul/table 可能仍未闭合，
        // 在内层截断会产生残缺结构，等外层闭合标签出现才安全
        const BLOCK_CLOSE_RE = /<\/(p|div|h[1-6]|blockquote|section|figure|table|ul|ol)\s*>/gi
        const findSafeBoundary = (delta: string): number => {
            BLOCK_CLOSE_RE.lastIndex = 0
            let last = -1
            let m: RegExpExecArray | null
            while ((m = BLOCK_CLOSE_RE.exec(delta)) !== null) last = m.index + m[0].length
            return last
        }
        // 编辑器内容图片懒加载：loading=lazy，视口外图片不解码不绘制（多图大文档打开/渲染提速）
        const applyLazyLoadingToImages = () => {
            const body = tinymce?.get('tinyEditor')?.getBody?.()
            if (!body) return
            body.querySelectorAll('img:not([loading])').forEach(img => {
                img.setAttribute('loading', 'lazy')
            })
        }
        // 渲染虚拟化（浏览器原生"虚拟滚动"）：content-visibility:auto 让视口外的内容块跳过
        // 布局/绘制/图片解码，但 DOM 完整保留——跨视口选区、Ctrl+A 全选、查找、undo/redo、
        // 目录跳转（scrollIntoView）全部正常，滚动接近时浏览器自动渲染对应块；
        // 不支持该特性的浏览器忽略此规则（退化为全渲染，无副作用）。
        // contain-intrinsic-size 的 auto 前缀让浏览器记住每块最后渲染的真实高度，
        // 首次滚动用估算高度撑滚动条，二次滚动无跳变
        let contentVisibilityCssReady = false
        const ensureContentVisibilityCss = () => {
            if (contentVisibilityCssReady) return
            const doc = tinymce?.get('tinyEditor')?.getDoc?.()
            if (!doc || !doc.head) return
            if (doc.getElementById('mce-cv-style')) {
                contentVisibilityCssReady = true
                return
            }
            const style = doc.createElement('style')
            style.id = 'mce-cv-style'
            style.textContent = 'p,div,h1,h2,h3,h4,h5,h6,ul,ol,table,figure,blockquote,section{content-visibility:auto;contain-intrinsic-size:auto 88px;}'
            doc.head.appendChild(style)
            contentVisibilityCssReady = true
        }
        // 尝试增量追加：新内容以已渲染内容为前缀（流式分片累积）时，只把新增部分插入 body 末尾。
        // 成功接管返回 true（含"本窗口无安全插入点、暂存等下个分片"的情况）；
        // 非前缀关系/编辑器不可用/DOM 插入异常时返回 false，调用方走全量
        const tryAppendIncrementally = (html: string): boolean => {
            if (!renderedHtml || !html.startsWith(renderedHtml) || html.length <= renderedHtml.length) return false
            const inst = tinymce?.get('tinyEditor')
            const body = inst?.getBody?.()
            if (!inst || !body) return false
            const delta = pendingDelta + html.slice(renderedHtml.length)
            // 只插入到最后一个块级闭合标签为止，切断的标签部分留待下个窗口
            const idx = findSafeBoundary(delta)
            if (idx <= 0) {
                pendingDelta = delta
                return true
            }
            const safePart = delta.slice(0, idx)
            pendingDelta = delta.slice(idx)
            try {
                // 锚点：插入前的最后一个顶层节点，插入后其后的兄弟节点即本次新增
                const anchor = body.lastElementChild
                body.insertAdjacentHTML('beforeend', safePart)
                renderedHtml += safePart
                // 新增内容里的图片补懒加载
                let node = anchor ? anchor.nextElementSibling : body.firstElementChild
                while (node) {
                    node.querySelectorAll('img:not([loading])').forEach(img => {
                        img.setAttribute('loading', 'lazy')
                    })
                    node = node.nextElementSibling
                }
                return true
            } catch (e) {
                // DOM 直接插入失败（极端场景）→ 降级全量（renderedHtml/pendingDelta 由全量分支重置）
                return false
            }
        }

        const updateData = (forceFull = false) => {
            // prop.data 是不可变字符串，无需 deepCopy（lodash cloneDeep 对原始字符串直接返回，调用无意义）
            const data = prop.data

            // 初次创建文章
            const isCreateArticle = prop.docBaseInfo?.renderScene === 'create'
            if (isCreateArticle) {
                // 目录逐段/批量生成传入的已是 HTML（包含用户在编辑器里的手动修改），原样渲染；
                // 仅旧版流式纯文本内容才按行转标签并统一缩进，
                // 否则整篇 HTML 被按纯文本重排、缩进被重置，手动修改会被还原
                if (/<\/?[a-z][^>]*>/i.test(data || '')) {
                    applyToEditor(data, forceFull)
                    return
                }
                applyToEditor(transBreakToPara(data), forceFull)

                // 自动加2字符首行缩进
                nextTick(() => {
                    const editorInstance = tinymce.activeEditor;
                    if (editorInstance) {
                        applyIndent2charsToAllParagraphs(editorInstance);
                    }
                });
            }
            else {
                applyToEditor(data, forceFull)
            }
        }
        // 同步写入编辑器实例：不依赖 tinymce-vue 的 watch（下一 tick 才 setContent），
        // 保证保存/导出随后立即读取时能拿到完整内容；
        // form.editor 照常赋值，tinymce-vue watch 比较相等后会跳过重复 setContent。
        // 流式追加场景优先走增量（只解析新增片段）；forceFull 时强制全量对齐。
        // 非终态全量只渲染到安全闭合边界：未闭合尾巴不渲染（直接全量渲染会被浏览器容错
        // 自动闭合，DOM 与字符串基准不等价，后续增量追加将产生内容重复/段落拆裂），
        // 尾巴留待下个分片以增量补全；forceFull（保存/导出/流结束）渲染完整容错版
        const applyToEditor = (html: string, forceFull = false) => {
            if (!forceFull && tryAppendIncrementally(html)) return

            // 全量路径：非终态渲染安全闭合部分（尾巴留待增量补全），终态渲染完整内容
            pendingDelta = ''
            const safeIdx = findSafeBoundary(html)
            const renderHtml = forceFull ? html : (safeIdx > 0 ? html.slice(0, safeIdx) : '')
            renderedHtml = renderHtml
            state.form.editor = renderHtml
            const inst = tinymce?.get('tinyEditor')
            if (inst && inst.getBody?.() && inst.getContent() !== renderHtml) {
                inst.setContent(renderHtml)
            }
            // 图片懒加载（视口外图片不解码；属性是否随草稿保存不影响功能，每次打开重新注入）
            applyLazyLoadingToImages()
            // 渲染虚拟化（幂等，仅注入一次；CSS 规则文档级生效，增量插入的新节点自动覆盖）
            ensureContentVisibilityCss()
        }
        const applyIndent2charsToAllParagraphs = (editor) => {
            editor.getBody().querySelectorAll('p').forEach(p => {
                p.style.textIndent = '2em';
            });
        };

        // \n 切换成 p标签
        const transBreakToPara = (text) => {
            // console.log('transBreakToPara', text); //标题span如何区分有数字的
             // 返回内容中的字面 \n（反斜杠+n 两个字符）统一转为真实换行，避免被当作文字展示
             const paragraphs = String(text || '').replace(/\\n/g, '\n').split(/\n+/);
             const html = paragraphs.map(p => {
                if (!p.trim()) return '';
                
                // 检查Markdown风格的标题
                const mdMatch = p.match(/^(#{1,6})\s+(.+)$/);
                if (mdMatch) {
                    const level = Math.min(mdMatch[1].length, 6);
                    return `<h${level}>${mdMatch[2]}</h${level}>`;
                }
                
                // 检查数字编号标题
                const numMatch = p.match(/^(\d+(\.\d+)*)\s+(.+)$/);
                if (numMatch) {
                    const level = Math.min(numMatch[1].split('.').length, 6);
                    return `<h${level}>${p}</h${level}>`;
                }
                
                // 检查一级标题（只有数字后跟点的情况）
                const firstLevelMatch = p.match(/^(\d+)\.\s+(.+)$/);
                if (firstLevelMatch) {
                    return `<h1>${p}</h1>`;
                }
                
                // 普通段落
                return `<p>${p}</p>`;
            }).join('');
            
            return html;
            // const paragraphs = text.split(/\n+/)
            // const html = paragraphs.map(p => `<p>${p}</p>`).join('')
            // return html
        }
        
        // 插入、替换文本 (TinyMCE)
        const updateText = () => {
            const { replaceText, insertText, isFullText } = prop.changeArea
            const editorInstance = getOwnEditor()
            if (!editorInstance) return
            // For replace: require selection unless full text
            // 选区判断以 iframe 文档的 DOM 选区为准：实例指错/书签异常时实例 getContent 会静默返回空，
            // 用户明明选中了文字却提示"请先选中"（与 isChooseOwn 同一套口径）
            if (replaceText) {
                if (!isChooseOwn() && !isFullText) {
                    ElMessage.info('请先选中需要修改的文字')
                    return
                }
                rText(replaceText)
            } else if (insertText) {
                if (!isChooseOwn()) {
                    ElMessage.info('请先选中需要修改的文字')
                    return
                }
                iText(insertText)
            }
            // 清除选区数据
            nextTick(() => {})
        }
        const collectStyleUntilParagraph = (startEl) => {
            let mergedStyle = ''
            let currentEl = startEl

            const allowedProps = ['font-family', 'font-size', 'text-align', 'line-height', 'text-indent']

            const extractAllowedStyles = (styleText) => {
                return styleText
                    .split(';')
                    .map(s => s.trim())
                    .filter(Boolean)
                    .filter(s => {
                        const [prop] = s.split(':').map(part => part.trim().toLowerCase())
                        return allowedProps.includes(prop)
                    })
                    .join('; ') + (styleText ? ';' : '')
            }

            while (currentEl && currentEl.tagName?.toLowerCase() !== 'p') {
                const filtered = extractAllowedStyles(currentEl.style.cssText)
                mergedStyle = filtered + mergedStyle
                currentEl = currentEl.parentElement
            }

            if (currentEl && currentEl.tagName?.toLowerCase() === 'p') {
                const filtered = extractAllowedStyles(currentEl.style.cssText)
                mergedStyle = filtered + mergedStyle
            }

            return mergedStyle
        }
        // 获取上一段落的样式
        const updatePrevCharStyle = () => {
            const editorInstance = tinymce?.activeEditor
            if (!editorInstance) return

            const selection = editorInstance.selection
            const endContainer = selection.getRng()?.endContainer?.parentElement

            const style = collectStyleUntilParagraph(endContainer)
            state.page.prevCharStyle = style
        }

        const getInsertedElement = () => {
            const editorInstance = tinymce?.activeEditor
            if (!editorInstance) return null

            const body = editorInstance.getBody()
            return body.querySelector('[data-inserted="true"]') as HTMLElement | null
        }
        // 设置上一段落的样式，到新插入的文本
        const setPrevCharStyle = () => {
            // 找到所有标记的元素
            const insertedEl = getInsertedElement()
            if (!insertedEl) return

            const p = insertedEl.closest('p')
            if (p) {
                p.style.cssText = state.page.prevCharStyle
            }
            else {
                insertedEl.style.cssText = state.page.prevCharStyle
            }

            // 可选：去掉标识，避免重复使用
            insertedEl.removeAttribute('data-inserted')
        }
        // 替换
        const rText = (text) => {
            const editorInstance = getOwnEditor()
            if (!editorInstance) return

            // 加标识 span，方便后续查找
            const markedText = `<span data-inserted="true">${text}</span>`

            if (prop.changeArea.isFullText) {
                editorInstance.setContent(markedText)
                cleanChangeArea()
                return
            }
            // Replace selection
            // 实例选区可能已与真实 DOM 选区脱节，替换前先同步，否则 setContent 落空或插错位置
            syncSelectionFromDom(editorInstance)
            editorInstance.selection.setContent(markedText)

            setPrevCharStyle()
            cleanChangeArea()
        }
        // 插入
        const iText = (text) => {
            const editorInstance = getOwnEditor();
            if (!editorInstance) return;

            // 加标识 span，方便后续查找
            const markedText = `<span data-inserted="true">${text}</span>`

            // 实例选区可能已与真实 DOM 选区脱节，先同步再取选区
            syncSelectionFromDom(editorInstance)

            // 获取当前选区范围并将光标移动到选区末尾
            const rng = editorInstance.selection.getRng();
            rng.collapse(false); // false 表示折叠到末尾
            editorInstance.selection.setRng(rng);

            // 在光标处插入内容（不会替换选中文本）
            editorInstance.insertContent(markedText);

            setPrevCharStyle()
            cleanChangeArea()
        };

        // 清除旧数据
        const cleanChangeArea = () => {
            nextTick(() => {
                const data = {
                    ...prop.changeArea,
                    replaceText: '',
                    insertText: '',
                    isFullText: false,
                }
                emit('update:changeArea', data)
            })
        }

        // 本组件编辑器实例（@init 捕获 + onMounted 轮询兜底），tinymce.activeEditor 为最后兜底：
        // activeEditor 依赖编辑器焦点事件派发——Edge iframe 焦点时机不稳定，
        // 或页面上挂过其他 TinyMCE 实例时可能指向错误编辑器；
        // 一旦 activeEditor 为 null/指错，isChoose 与选区定位全部失效，菜单永不弹出
        let ownEditorInst: any = null
        const getOwnEditor = () => {
            if (ownEditorInst && !ownEditorInst.destroyed && !ownEditorInst.removed) return ownEditorInst
            return tinymce?.get('tinyEditor') || tinymce?.activeEditor
        }
        // 编辑器 iframe 文档的 DOM 选区（原生 selectionchange/mouseup 即从该文档派发，选区必然属于它；
        // 不经过 TinyMCE 实例 selection API——实例指错/书签异常时 getContent 会静默返回空，实测即此故障）
        const getEditorDomSelection = (): Selection | null => {
            const doc: Document | null | undefined = editorDoc || getOwnEditor()?.getDoc?.()
            return doc?.getSelection?.() || null
        }
        // 用 iframe 文档的真实 DOM 选区同步 TinyMCE 实例选区
        // （实例指错/书签异常时实例选区与 DOM 选区脱节，不同步会导致 setContent/取选区落空或插错位置）
        const syncSelectionFromDom = (inst) => {
            try {
                const sel = getEditorDomSelection()
                if (sel && sel.rangeCount > 0 && inst.getDoc() === sel.anchorNode?.ownerDocument) {
                    inst.selection.setRng(sel.getRangeAt(0))
                }
            } catch (e) { /* 同步失败则保持原实例选区 */ }
        }
        // 判断是否有选中文字（以 iframe 文档的 DOM 选区为准）
        const isChooseOwn = () => {
            const sel = getEditorDomSelection()
            const text = sel ? sel.toString() : ''
            return text.trim().length > 0
        }
        // 选区左下角坐标（iframe 视口内可视坐标，调用方叠加 iframe 页面偏移；以 DOM Range 为准）
        // try/catch 兜底：getClientRects 在个别浏览器状态下可能抛异常，绝不能让定位异常阻断菜单弹出
        const getOwnSelectionBottomLeft = () => {
            try {
                const sel = getEditorDomSelection()
                const range = sel && sel.rangeCount > 0 ? sel.getRangeAt(0) : null
                const rects: DOMRect[] = range ? Array.from(range.getClientRects()) : []
                if (!rects.length) return { x: 0, y: 0 }
                let minLeft = Infinity
                let maxBottom = -Infinity
                rects.forEach(rect => {
                    if (rect.left < minLeft) minLeft = rect.left
                    if (rect.bottom > maxBottom) maxBottom = rect.bottom
                })
                return { x: minLeft, y: maxBottom }
            } catch (e) {
                return { x: 0, y: 0 }
            }
        }
        // 调试：对比 DOM 选区与 TinyMCE 实例选区，用于定位"实例指错"还是"API 异常"
        const debugSelection = () => {
            const sel = getEditorDomSelection()
            const inst = getOwnEditor()
            let instLen: number | string = -1
            try { instLen = inst ? (inst.selection.getContent({ format: 'text' }) || '').length : 'no-inst' } catch (e) { instLen = 'err' }
            // tinymce.editors 运行时是 EditorManager 的实例数组，但官方类型未声明，须 as any
            return `DOM选中字数:${sel ? sel.toString().length : 'null'} 实例选中字数:${instLen} 实例id:${inst?.id || 'null'} 实例数:${(tinymce as any)?.editors?.length ?? 'n/a'}`
        }
        // 展示右键菜单（e 为空时是 SelectionChange/mouseup 兜底触发，无事件对象）
        const showTextMenu = (e?) => {
            if (e) {
                const config = getMenuConfig(e)
                if (!config) return
                state.page.rightMenuShow = config.show
            } else {
                state.page.rightMenuShow = true
            }
            // 选区坐标为 iframe 视口内的可视坐标（zoom 缩放已含），直接叠加 iframe 在页面中的真实偏移。
            // 不再写死侧边栏/头部宽度——侧边栏收起、窄窗口 zoom 缩放时写死值会把菜单顶出屏幕，
            // 表现为"选中文案不弹快捷按钮"
            const pos = getOwnSelectionBottomLeft()
            const ifr = document.querySelector('#tinyEditor_ifr')
            const ifrRect = ifr ? ifr.getBoundingClientRect() : { x: 0, y: 0 }
            state.page.rightMenuStyle.left = (pos.x + ifrRect.x) + 'px'
            state.page.rightMenuStyle.top = (pos.y + ifrRect.y + 4) + 'px'
            rmLog('弹出菜单 left/top:', state.page.rightMenuStyle.left, state.page.rightMenuStyle.top, '| 选区坐标:', pos.x, pos.y, '| ifr偏移:', ifrRect.x, ifrRect.y)
        }

        // 鼠标抬起
        const onMouseup = (e) => {
            rmLog('TinyMCE MouseUp 编辑器事件')
            // 获取选区
            updatePrevCharStyle()

            // 记录正文最后鼠标操作位置
            recordCursorBookmark()

            // 显示右键菜单
            showRightMenu(e)

            // 记录最后点击的Dom
            logLastCursorDom(e)
        }
        // 记录正文光标书签（用于图片插入到最后鼠标操作区域）
        const recordCursorBookmark = () => {
            const editorInstance = tinymce?.activeEditor
            if (!editorInstance) return
            state.page.lastCursorBookmark = editorInstance.selection.getBookmark(2, true)
        }

        // 右键菜单
        const showRightMenu = (e) => {
            const ischoose = isChooseOwn()
            if (ischoose) {
                showTextMenu(e)
            }
        }
        // 程序性恢复选区（智能填写回填、图片插入等）的时间戳：短时间内 selectionchange 不弹菜单
        let suppressSelMenuAt = 0
        let editorDoc: Document | null = null
        let selMenuTimer: ReturnType<typeof setTimeout> | null = null
        let initPollTimer: ReturnType<typeof setInterval> | null = null
        let boundEditorInst: any = null
        // 临时调试开关：控制台执行 localStorage.setItem('rmDebug','1') 并刷新后，输出触发链路日志
        const rmDebugOn = () => {
            try { return localStorage.getItem('rmDebug') === '1' } catch (e) { return false }
        }
        const rmLog = (...args: any[]) => {
            if (rmDebugOn()) console.log('[快捷菜单]', ...args)
        }
        // 编辑器初始化完成：捕获实例并绑定选区监听（三路兜底）。
        // 背景：TinyMCE 的 MouseUp 编辑器事件在部分环境时机不稳定（如 Edge 某些版本、鼠标在 iframe 外松开），
        // 且 TinyMCE 7 在 Blink 内核下不派发 SelectionChange 编辑器事件，
        // 因此三路并行——TinyMCE NodeChange（与 quickbars 浮动条同源的选区检测，实测在问题环境可靠）
        // + iframe 文档原生 mouseup（拖选结束即弹）+ 原生 selectionchange（键盘 shift 选择也能触发）
        const onEditorInit = (evt, editorInstance) => {
            rmLog('@init 触发', !!editorInstance)
            if (editorInstance) ownEditorInst = editorInstance
            bindSelectionFallbackListeners(editorInstance)
        }
        // 绑定选区监听（幂等：doc 相同直接跳过；换绑前先解绑旧的，防重复监听）
        const bindSelectionFallbackListeners = (editorInstance) => {
            if (!editorInstance) return
            const doc = editorInstance.getDoc?.()
            if (!doc || doc === editorDoc) return
            unbindSelectionFallbackListeners()
            editorDoc = doc
            boundEditorInst = editorInstance
            doc.addEventListener('selectionchange', onDocSelectionChange)
            doc.addEventListener('mouseup', onDocMouseUp)
            editorInstance.on('NodeChange', onEditorNodeChange)
            rmLog('选区监听已绑定')
        }
        const unbindSelectionFallbackListeners = () => {
            if (boundEditorInst) {
                boundEditorInst.off('NodeChange', onEditorNodeChange)
                boundEditorInst = null
            }
            if (!editorDoc) return
            editorDoc.removeEventListener('selectionchange', onDocSelectionChange)
            editorDoc.removeEventListener('mouseup', onDocMouseUp)
            editorDoc = null
        }
        // 有选中文本则弹快捷菜单，选区塌陷则收起（NodeChange/selectionchange 去抖后共用的判定入口）
        const toggleMenuBySelection = (source: string) => {
            if (Date.now() - suppressSelMenuAt < 500) return
            const chosen = isChooseOwn()
            if (rmDebugOn()) rmLog(source, '选中?', chosen, debugSelection())
            if (chosen) {
                showTextMenu()
            } else {
                state.page.rightMenuShow = false
            }
        }
        // TinyMCE NodeChange：quickbars 同源选区检测机制（Blink 下可靠），与 selectionchange 共用 150ms 去抖
        const onEditorNodeChange = () => {
            if (selMenuTimer) clearTimeout(selMenuTimer)
            selMenuTimer = setTimeout(() => {
                selMenuTimer = null
                toggleMenuBySelection('NodeChange')
            }, 150)
        }
        // 原生 mouseup 兜底：松开鼠标下一帧判定选区（选区在 mouseup 后才完全落定）；只负责弹出，不收起
        const onDocMouseUp = () => {
            setTimeout(() => {
                if (Date.now() - suppressSelMenuAt < 500) return
                const chosen = isChooseOwn()
                if (rmDebugOn()) rmLog('原生mouseup', '选中?', chosen, debugSelection())
                if (chosen) showTextMenu()
            }, 0)
        }
        // 原生 selectionchange 兜底：去抖 150ms
        const onDocSelectionChange = () => {
            if (selMenuTimer) clearTimeout(selMenuTimer)
            selMenuTimer = setTimeout(() => {
                selMenuTimer = null
                toggleMenuBySelection('selectionchange')
            }, 150)
        }

        // 用 iframe 文档的 DOM 选区反向同步实例层（部分环境实例 selection 与文档层脱节，getContent 静默返回空；
        // 同步后下方实例 API——选中HTML/书签/回填——恢复正常）
        const syncInstanceSelectionFromDom = () => {
            try {
                const inst = getOwnEditor()
                const sel = getEditorDomSelection()
                if (!inst || !sel || sel.rangeCount === 0 || !sel.toString().trim()) return
                inst.selection.setRng(sel.getRangeAt(0))
            } catch (e) { /* 同步失败不阻断，取数走 DOM 兜底 */ }
        }
        // 选中菜单 (TinyMCE)
        const onChooseMenu = (title) => {
            // 获取选中内容（传入本组件实例，不依赖 activeEditor——Edge 焦点/多实例场景下可能为 null）
            // 先同步实例选区，保证智能填写的选中HTML/书签捕获与后续回填可用
            syncInstanceSelectionFromDom()
            const params = chooseMenu({ title, editor: getOwnEditor() })

            // 更新选区数据
            state.page.selectedText = params.textParams.selectedText
            // 智能填写：点击菜单时捕获选区（HTML 作模板入参、书签作回填定位，
            // 弹窗交互后 iframe 选区会丢失，必须在此刻缓存）
            const editorInstance = getOwnEditor()
            if (params.type === 'smartFill' && editorInstance) {
                state.page.smartFillSelectedHtml = editorInstance.selection.getContent() || ''
                state.page.smartFillBookmark = editorInstance.selection.getBookmark(2, true)
            }

            // 插入表单
            emit('onChooseMenu', params)

            // 关闭菜单
            state.page.rightMenuShow = false
        }
        // 智能填写回填：恢复选区书签，用智能体返回的 HTML 替换选中内容
        const replaceSelectedContent = (html: string) => {
            const editorInstance = tinymce?.activeEditor
            if (!editorInstance || !html) return
            editorInstance.focus()
            suppressSelMenuAt = Date.now() // 程序性恢复选区，不触发快捷菜单
            if (state.page.smartFillBookmark) {
                try {
                    editorInstance.selection.moveToBookmark(state.page.smartFillBookmark)
                } catch (e) { /* 书签失效（期间编辑过正文）时退化为光标处插入 */ }
                state.page.smartFillBookmark = null
            }
            editorInstance.selection.setContent(html)
        }


        const hideRightMenu = (e) => {
            const ischoose = isChooseOwn()
            if (!ischoose) {
                // e.preventDefault()
                state.page.rightMenuShow = false
            }
        }

        // 停止生成
        const stopCreateArticle = () => {
            emit('stopCreateArticle')
            saveDoc()
        }

        // 有 pending 的节流更新时立即落地：保存/导出等操作读取内容前调用，
        // 避免 trailing 时序差（onEnd 自动保存在最后分片的 trailing flush 之前执行）导致内容缺末尾分片。
        // updateData 经 applyToEditor 同步写入编辑器实例，落地后 getLiveContent() 即可读到完整内容。
        // flush 走强制全量：清空增量残留（pendingDelta 里可能还有未到安全插入点的尾部），
        // 并一次性修复增量期间可能出现的任何碎片
        const flushPendingUpdate = () => {
            if (updateDataTimer) {
                clearTimeout(updateDataTimer)
                updateDataTimer = null
                lastUpdateAt = Date.now()
                updateData(true)
            } else if (pendingDelta) {
                // trailing 已执行但增量有残留（最后内容未到安全插入点）→ 全量兜底
                updateData(true)
            }
        }
        // 导出
        const exportFullArticle = () => {
            flushPendingUpdate()
            const dom = document.getElementById('tinyEditor').querySelector('iframe')
            openDownloadDialog({
                fileName: `${prop.docBaseInfo.title}.docx`,
                download: (fileName) => exportHTMLTextToWord(getLiveContent(), { title: fileName.replace(/\.docx$/i, '') }),
            })
        }

        // 自动保存
        const autoSave = debounce(() => {
            saveDoc()
        }, 5000)
        // 已有保存请求在途时又触发保存（停止生成/自动保存时点重叠）：标记补发，在途请求结束后补一次，保证最新内容落库
        let saveAgain = false
        const saveDoc = (silent = false) => {
            flushPendingUpdate()
            const docId = prop.docBaseInfo.docId
            // console.log('saveDoc----',docId);
            if (!docId) {
                emit('judgeCreateDocId')
                return
            }
            // 大文档保存请求耗时较长：保存中防重复提交，按钮转圈提示
            if (state.page.saving) {
                saveAgain = true
                return
            }
            state.page.saving = true

            const data: any = {
                content: getLiveContent() || '<p></p>',
                id: docId,
                outline: JSON.stringify(prop.catalog) , //保存文章左侧目录
            }
            // 招标文件文本内容（"从原文档抽取"的原文依据）；没有招标文件时不传该字段，避免清空已保存内容
            if (prop.docBaseInfo.bidContent) data.bidContent = prop.docBaseInfo.bidContent
            // 投标文件模板文件 id（第1步 extractBidTemplate 抽取结果）；没有时不传该字段，避免清空已保存值
            if (prop.docBaseInfo.bidTemplateId) data.bidTemplateId = prop.docBaseInfo.bidTemplateId

            docSave(data).then(res => {
                if (!silent) ElMessage.success('保存成功')
            }).catch(() => {
                ElMessage.error('保存失败，请重试')
            }).finally(() => {
                state.page.saving = false
                if (saveAgain) {
                    saveAgain = false
                    saveDoc()
                }
            })
        }

        // 初始化智能滚动
        const initScroll = () => {
            const editorContainerRef = document.getElementById('editorContainer')
            if (editorContainerRef) {
                smartScroll = createSmartScroll({ container: editorContainerRef })
                console.log('smartScroll', smartScroll)
                // 首次强制滚到底部
                nextTick(() => {
                    // smartScroll.forceScrollToBottom()
                })
            }
        }
        
        onMounted(() => {
            initScroll()
            // @init 兜底：若 init 事件未派发或时序错过导致监听未绑定，轮询捕获实例并补绑定；
            // editorDoc 非空（已绑定）即停止，最多轮询 15s 防编辑器迟迟未创建时定时器空转
            initPollTimer = setInterval(() => {
                if (editorDoc) {
                    if (initPollTimer) { clearInterval(initPollTimer); initPollTimer = null }
                    return
                }
                const inst = tinymce?.get('tinyEditor')
                if (inst && inst.getDoc?.()) {
                    ownEditorInst = inst
                    bindSelectionFallbackListeners(inst)
                }
            }, 300)
            setTimeout(() => {
                if (initPollTimer) { clearInterval(initPollTimer); initPollTimer = null }
            }, 15000)
        })
        onUnmounted(() => {
            unbindSelectionFallbackListeners()
            if (autoSaveTimer) {
                clearTimeout(autoSaveTimer)
                autoSaveTimer = null
            }
            if (initPollTimer) {
                clearInterval(initPollTimer)
                initPollTimer = null
            }
            if (selMenuTimer) {
                clearTimeout(selMenuTimer)
                selMenuTimer = null
            }
            // smartScroll?.destroy()
            if (updateDataTimer) {
                clearTimeout(updateDataTimer)
                updateDataTimer = null
            }
        })
        // 编辑器实时内容：以 TinyMCE 实例为准（v-model 只在 change/input/undo/redo 时同步，存在边界时滞）
        const getLiveContent = () => {
            const inst = tinymce?.get('tinyEditor')
            if (inst && inst.getBody && inst.getBody()) return inst.getContent()
            return state.form.editor
        }
        // 目录点击标题联动：滚动到正文对应标题区域（标题匹配忽略"第X章"/"X.Y"编号前缀）
        const scrollToHeading = (label) => {
            const inst = tinymce?.get('tinyEditor')
            const body = inst?.getBody?.()
            if (!body || !label) return false
            const strip = (t = '') => String(t).trim()
                .replace(/^第[一二三四五六七八九十\d]+(?:章|部分)\s*/, '')
                .replace(/^\d+(\.\d+)*\s*/, '')
                .trim()
            const target = strip(label)
            if (!target) return false
            const headings = body.querySelectorAll('h1, h2, h3, h4, h5, h6')
            for (const h of headings) {
                if (strip(h.textContent || '') === target) {
                    h.scrollIntoView({ behavior: 'smooth', block: 'start' })
                    return true
                }
            }
            return false
        }
        // 目录生成内容插入：在光标处插入生成的段落
        const insertGeneratedContent = (text) => {
            const editorInstance = tinymce?.activeEditor
            if (!editorInstance || !text) return
            let html = String(text)
            // 纯文本按行转段落；含 HTML 标签的内容（素材/模板）原样插入，避免按行拆 p 破坏表格、形状等结构
            if (!/<[a-z][\s\S]*?>/i.test(html)) {
                html = html.split('\n').filter(line => line.trim()).map(line => `<p>${line}</p>`).join('')
            } else {
                // 素材/模板带 Word 页面设置时同步应用，保证版心宽度与原文档一致
                applyWordPageSetup(html, editorInstance)
                // 相对路径图片拼接服务源，避免裂图；VML 形状转可渲染 HTML（Chrome 不支持 VML）；
                // 下划线填空串转定宽占位条，避免两端对齐拉伸
                html = normalizeBlankUnderlines(convertVmlShapes(resolveRelativeImageSrc(html)))
            }
            editorInstance.insertContent(html)
        }
        // 图片插入：正文最后鼠标操作区域，如无则插入到正文末尾
        const insertImageContent = (html) => {
            const editorInstance = tinymce?.activeEditor
            if (!editorInstance || !html) return
            editorInstance.focus()
            suppressSelMenuAt = Date.now() // 程序性恢复选区，不触发快捷菜单
            if (state.page.lastCursorBookmark) {
                // 回到最后鼠标操作位置插入
                editorInstance.selection.moveToBookmark(state.page.lastCursorBookmark)
            }
            else {
                // 未操作过正文，光标移到末尾
                editorInstance.selection.select(editorInstance.getBody(), true)
                editorInstance.selection.collapse(false)
            }
            editorInstance.insertContent(html)
            // 更新书签到插入后的位置，连续插入时顺序衔接
            recordCursorBookmark()
        }
        // 审查：打开右侧内容加工-校对
        const onReview = () => {
            emit('onChooseMenu', { type: 'chk', textParams: {} })
        }
        // 临时入口：为没有原文档的历史文档补传招标文件 → 抽取投标文件模板 → fileId 写入文档并保存
        const uploadOriginalDoc = () => {
            const input = document.createElement('input')
            input.type = 'file'
            input.accept = '.docx,.doc,.pdf'
            input.addEventListener('change', async () => {
                const file = input.files?.[0]
                if (!file) return
                const loading = ElLoading.service({ text: '正在上传原文档并抽取投标文件模板...' })
                try {
                    const res: any = await extractBidTemplate(file)
                    const fileId = res?.data?.fileId
                    if (!fileId) {
                        ElMessage.warning('模板抽取失败：未返回文件 id')
                        return
                    }
                    // 通知父组件写入 state.info（响应式同一引用），随后保存时随 docSave 上送
                    emit('setBidTemplateId', fileId)
                    // 预加载渲染模板，后续"从原文档抽取"直接可用
                    loadBidTemplateDoc(String(fileId))
                    saveDoc()
                } catch (e) {
                    console.error('[upload-original] 上传原文档失败:', e)
                    ElMessage.error('原文档上传失败，请重试')
                } finally {
                    loading.close()
                }
            })
            input.click()
        }
        // 导入 docx（demo）：选择本地文件 → docx-preview 渲染为带样式 HTML → 插入光标处
        const importDocx = () => {
            const input = document.createElement('input')
            input.type = 'file'
            input.accept = '.docx'
            input.addEventListener('change', async () => {
                const file = input.files?.[0]
                if (!file) return
                const loading = ElLoading.service({ text: '正在解析导入 docx...' })
                try {
                    const { html, pageSetup } = await renderDocxFileToHtml(file)
                    if (!html) {
                        ElMessage.warning('未解析到有效内容')
                        return
                    }
                    // 应用原文档页面设置（纸张宽度/页边距，pt→px），与粘贴 Word 内容的版心处理一致
                    const inst = tinymce?.get('tinyEditor')
                    if (inst && pageSetup && (pageSetup.width || pageSetup.padding)) {
                        const ptToPx = (v: string) => v.replace(/([\d.]+)pt/g, (_m, n) => Math.round(parseFloat(n) * 96 / 72) + 'px')
                        const body = inst.getBody()
                        if (pageSetup.width) body.style.width = ptToPx(pageSetup.width)
                        if (pageSetup.padding) body.style.padding = ptToPx(pageSetup.padding)
                        fitEditorPageZoom(inst)
                    }
                    insertGeneratedContent(html)
                    ElMessage.success('docx 导入完成')
                } catch (e) {
                    console.error('[import-docx] 解析失败:', e)
                    ElMessage.error('docx 解析失败')
                } finally {
                    loading.close()
                }
            })
            input.click()
        }
        return {
            ...toRefs(state),
            showTextMenu,
            onMouseup,
            onEditorInit,
            onChooseMenu,
            hideRightMenu,
            showRightMenu,
            stopCreateArticle,
            exportFullArticle,
            getThemeConfig,
            saveDoc,
            initConfig,
            initIframeConfig,
            insertGeneratedContent,
            insertImageContent,
            onReview,
            importDocx,
            uploadOriginalDoc,
            getLiveContent,
            scrollToHeading,
            replaceSelectedContent,
        }
    },
})
</script>
<style lang="scss" scoped>
.editor—wrapper {
    display: flex;
    flex-direction: column;
    position: relative;
    padding: 20px 20px 12px;
    height: 100%;
    overflow: hidden;
    box-sizing: border-box;
    background: #FFF;
    border-radius: 8px;
}
.toolbar {

}
.editor {
    position: relative;
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    width: 100%;
    // max-width: 1000px;
    margin: 0 auto;
    overflow: hidden;
    overflow-y: auto;
    box-sizing: border-box;
}
#toolbar-container {
    border-bottom: 1px solid #ccc;
    position: relative;
}
:deep .w-e-text-container{
    padding: 2px 0;
    box-sizing: border-box;
    font-size: 16px;
    text-indent: 32px;
    line-height: 32px;
    // font-family: FangSong, "宋体";
    
    html, body, 
    // div,
    // img,
    span,
    applet, object, iframe,
    h1, h2, h3, h4, h5, h6, p, blockquote, pre,
    a, abbr, acronym, address, big, cite, code,
    del, dfn, em, ins, kbd, q, s, samp,
    small, strike, strong, sub, sup, tt, var,
    b, u, i, center,
    dl, dt, dd, ol, ul, li,
    fieldset, form, label, legend,
    table, caption, tbody, tfoot, thead, tr, th, td,
    article, aside, canvas, details, embed, 
    figure, figcaption, footer, header, hgroup, 
    menu, nav, output, ruby, section, summary,
    time, mark, audio, video, article, aside, details, figcaption, figure, 
    footer, header, hgroup, menu, nav, section, ol, ul, blockquote, q, blockquote:before, blockquote:after,
    q:before, q:after, table {
        all: revert;
    }
}
.record{
   position:absolute;
   right: 0px;
   top:10px;
   z-index: 1;
   width: 100px;
   cursor: pointer;
   img{
       width: 14px;
       margin-right: 4px;
   }
}
.right-menu {
   position: fixed;
   z-index: 99;
}
:deep .choose-text {
   background: rgb(179, 215, 254);
}
.footer {
    width: 100%;
    text-align: right;
}
.message {
    position: absolute;
    top: 20px;
    left: 50%;
    transform: translateX(-50%);
    color: #67c23a;
    font-size: 15px;
    opacity: 0;
    transition: all 0.3s ease-in-out;
    &.show {
        opacity: 1;
    }
}


.tiny-editor {
    flex: 1;
}
:deep .tox-edit-area {
    // 编辑区域占满编辑器宽度
    width: 100%;
}
.export-btn {
    position: absolute;
    // 与编辑器第一行工具栏（系统字体/字号/行距行）垂直居中对齐，显示在其右侧
    top: 7px;
    right: 38px;
    z-index: 10;
}
.tox-tinymce-iframe-box {
    position: relative;
}
</style>
