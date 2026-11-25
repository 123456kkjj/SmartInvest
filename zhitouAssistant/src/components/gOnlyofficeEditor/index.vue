<template>
    <div class="g-onlyoffice-editor" :style="{ height: editorHeight }">
        <div v-show="loading" class="editor-loading">文档加载中...</div>
        <div v-if="errorMsg" class="editor-error">
            <el-alert :title="errorMsg" type="error" :closable="false" show-icon />
        </div>
        <div :id="placeholderId" class="editor-placeholder"></div>
    </div>
</template>

<script lang="ts">
/**
 * OnlyOffice OOXML 编辑器封装
 * - 文档以 docx 为唯一事实源，导入/导出零转换
 * - 依赖后端接口：
 *   GET  /write/doc/{docId}/ooxmlConfig  返回编辑器初始化配置（url/key/callbackUrl/token/user）
 *   POST /write/doc/{docId}/forcesave    后端转发 Document Server Command Service 的 forcesave
 * - 文档服务器地址取 process.env.VUE_APP_ONLYOFFICE_SERVER，缺省走 '/onlyoffice'（需代理）
 * - 注意：callCommand（Automation API）为 OnlyOffice Developer Edition 能力，
 *   社区版是否可用需以实际部署的 spike 验证为准
 */
/* global Api, Asc */
/* eslint-disable no-undef */
// 注意：传入 runCommand 的命令函数会被序列化到 OnlyOffice 编辑器 iframe 内执行，
// 其中的 Api / Asc 是编辑器上下文全局对象，宿主页面永远拿不到，属正常 lint 误报。
// TS 侧用文件级声明绕过（仅在本文件作用域生效）。
declare const Api: any
declare const Asc: any

import { computed, defineComponent, onUnmounted, reactive, toRefs, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getOoxmlConfig, forcesaveDoc } from './service/api'

const CM_TO_EMU = 360000

let apiScriptPromise: Promise<void> | null = null

const loadApiScript = (serverUrl: string): Promise<void> => {
    if ((window as any).DocsAPI) return Promise.resolve()
    if (apiScriptPromise) return apiScriptPromise
    apiScriptPromise = new Promise((resolve, reject) => {
        const script = document.createElement('script')
        script.src = `${serverUrl.replace(/\/$/, '')}/web-apps/apps/api/documents/api.js`
        script.onload = () => resolve()
        script.onerror = () => {
            apiScriptPromise = null
            reject(new Error(`OnlyOffice api.js 加载失败：${script.src}`))
        }
        document.head.appendChild(script)
    })
    return apiScriptPromise
}

export default defineComponent({
    name: 'GOnlyofficeEditor',
    props: {
        docId: {
            type: [String, Number],
            default: '',
        },
        readonly: {
            type: Boolean,
            default: false,
        },
        height: {
            type: [Number, String],
            default: '100%',
        },
        // 允许外部直接传入完整配置（调试页/测试用），传入后不再请求后端
        config: {
            type: Object,
            default: null,
        },
    },
    emits: ['ready', 'error', 'saved', 'documentStateChange'],
    setup(props, { emit }) {
        const state = reactive({
            placeholderId: `onlyoffice-${Date.now()}-${Math.floor(Math.random() * 1000)}`,
            loading: false,
            errorMsg: '',
            docVersion: 0, // document.key 变化（后端合并落盘）时 +1 触发编辑器重载
        })

        let docEditor: any = null
        let connector: any = null

        const editorHeight = computed(() => {
            return typeof props.height === 'number' ? `${props.height}px` : props.height
        })

        const serverUrl = () => {
            return (process.env.VUE_APP_ONLYOFFICE_SERVER || '/onlyoffice').replace(/\/$/, '')
        }

        const destroyEditor = () => {
            if (docEditor) {
                docEditor.destroyEditor()
                docEditor = null
            }
            connector = null
        }

        const buildConfig = (base: any) => {
            return {
                width: '100%',
                height: '100%',
                documentType: 'word',
                ...base,
                document: {
                    fileType: 'docx',
                    permissions: {
                        edit: !props.readonly,
                        download: true,
                        print: true,
                        review: true,
                        ...(base.document?.permissions || {}),
                    },
                    ...(base.document || {}),
                },
                editorConfig: {
                    lang: 'zh-CN',
                    mode: props.readonly ? 'view' : 'edit',
                    customization: {
                        autosave: true,
                        forcesave: true,
                        comments: true,
                        compactHeader: true,
                        ...(base.editorConfig?.customization || {}),
                    },
                    ...(base.editorConfig || {}),
                },
                events: {
                    onDocumentReady: () => {
                        connector = docEditor.createConnector()
                        state.loading = false
                        emit('ready')
                    },
                    onDocumentStateChange: (event: any) => {
                        emit('documentStateChange', event)
                    },
                    onRequestSave: () => {
                        // 编辑器内 Ctrl+S / 保存按钮触发（callbackUrl 由文档服务器回调落盘）
                        emit('saved')
                    },
                    onError: (event: any) => {
                        state.errorMsg = `文档服务器错误：${event?.data || '未知错误'}`
                        emit('error', event)
                    },
                    onWarning: (event: any) => {
                        console.warn('[onlyoffice] warning', event)
                    },
                    ...(base.events || {}),
                },
            }
        }

        const initEditor = async () => {
            if (!props.docId && !props.config) return
            state.loading = true
            state.errorMsg = ''
            try {
                await loadApiScript(serverUrl())
                let config = props.config
                if (!config) {
                    const res: any = await getOoxmlConfig(props.docId)
                    config = res?.data || res
                }
                if (!config?.document?.url || !config?.document?.key) {
                    throw new Error('ooxmlConfig 缺少 document.url 或 document.key')
                }
                destroyEditor()
                docEditor = new (window as any).DocsAPI.DocEditor(state.placeholderId, buildConfig(config))
            } catch (e: any) {
                state.loading = false
                state.errorMsg = e?.message || '编辑器初始化失败'
                emit('error', e)
            }
        }

        // 后端合并章节落盘后会 bump document.key，调用此方法重载最新文件
        const reloadDocument = () => {
            state.docVersion += 1
            initEditor()
        }

        /**
         * 在文档上下文中执行 Document Builder 命令
         * command 会被序列化到编辑器 iframe 内执行，不能引用闭包变量，传参一律走 scope
         */
        const runCommand = (command: () => any, scope: Record<string, any> = {}): Promise<any> => {
            return new Promise((resolve, reject) => {
                if (!connector) {
                    reject(new Error('编辑器未就绪（connector 未创建）'))
                    return
                }
                const w = window as any
                w.Asc = w.Asc || {}
                w.Asc.scope = scope
                connector.callCommand(command, (result: any) => resolve(result))
            })
        }

        // 读取当前选中文本（右键 AI 菜单用）
        const getSelectedText = (): Promise<string> => {
            return runCommand(function () {
                const oDocument = Api.GetDocument()
                const oRange = oDocument.GetRangeBySelect()
                return oRange ? oRange.GetText() : ''
            }).catch(() => '')
        }

        // 替换选中文本（润色/改写回写）
        const replaceSelection = (text: string) => {
            return runCommand(function () {
                const oDocument = Api.GetDocument()
                const oRange = oDocument.GetRangeBySelect()
                if (!oRange) return { ok: false, msg: 'no-selection' }
                oRange.Delete()
                oRange.AddText(String(Asc.scope.text || ''))
                return { ok: true }
            }, { text })
        }

        // 光标处插入生成内容（纯文本按行拆段落，含样式由后端合并路径处理）
        const insertGeneratedContent = (text: string) => {
            return runCommand(function () {
                const oDocument = Api.GetDocument()
                const aContent: any[] = []
                const lines = String(Asc.scope.text || '').split(/\n+/)
                for (let i = 0; i < lines.length; i++) {
                    const sLine = lines[i].trim()
                    if (!sLine) continue
                    const oParagraph = Api.CreateParagraph()
                    oParagraph.AddText(sLine)
                    aContent.push(oParagraph)
                }
                if (aContent.length) {
                    // 第二参 true：插入到当前光标位置
                    oDocument.InsertContent(aContent, true)
                }
                return aContent.length
            }, { text })
        }

        // 光标处插入图片（图片需先上传为可访问 URL）
        const insertImageContent = (image: { src: string; widthCm?: number; heightCm?: number }) => {
            return runCommand(function () {
                const oDocument = Api.GetDocument()
                const nWidth = (Asc.scope.widthCm || 14) * Asc.scope.CM_TO_EMU
                const nHeight = (Asc.scope.heightCm || 8) * Asc.scope.CM_TO_EMU
                const oDrawing = Api.CreateImage(Asc.scope.src, nWidth, nHeight)
                const oParagraph = Api.CreateParagraph()
                oParagraph.AddDrawing(oDrawing)
                oDocument.InsertContent([oParagraph], true)
                return true
            }, { ...image, CM_TO_EMU })
        }

        // 目录点击定位：按标题文本搜索并选中（Search 失败时退化为遍历段落匹配）
        const scrollToHeading = (label: string): Promise<boolean> => {
            return runCommand(function () {
                const oDocument = Api.GetDocument()
                const sTarget = String(Asc.scope.label || '').trim()
                if (!sTarget) return false
                try {
                    const aRanges = oDocument.Search(sTarget)
                    if (aRanges && aRanges.length) {
                        aRanges[0].Select()
                        return true
                    }
                } catch (e) {
                    // Search 不可用时走下面的遍历兜底
                }
                const nCount = oDocument.GetElementsCount()
                for (let i = 0; i < nCount; i++) {
                    const oEl = oDocument.GetElement(i)
                    if (oEl && oEl.GetClassType && oEl.GetClassType() === 'paragraph') {
                        if ((oEl.GetText() || '').indexOf(sTarget) !== -1) {
                            try {
                                const aRanges = oEl.Search(sTarget)
                                if (aRanges && aRanges.length) aRanges[0].Select()
                            } catch (e) { /* ignore */ }
                            return true
                        }
                    }
                }
                return false
            }, { label }).catch(() => false)
        }

        // 保存：宿主页面无法直接触发文档服务器保存，由后端转发 Command Service forcesave
        const saveDoc = async () => {
            if (!props.docId) return
            await forcesaveDoc(props.docId)
            ElMessage.success('保存指令已下发')
        }

        // 导出：文档本身就是 docx，直接下载，替换原 exportHTMLTextToWord 有损链路
        const downloadDoc = (format = 'docx') => {
            if (!docEditor) return
            docEditor.downloadAs(format)
        }

        watch(() => [props.docId, props.config], () => {
            initEditor()
        }, { immediate: true, deep: true })

        onUnmounted(() => {
            destroyEditor()
        })

        return {
            ...toRefs(state),
            editorHeight,
            initEditor,
            reloadDocument,
            runCommand,
            getSelectedText,
            replaceSelection,
            insertGeneratedContent,
            insertImageContent,
            scrollToHeading,
            saveDoc,
            downloadDoc,
        }
    },
})
</script>

<style lang="scss" scoped>
.g-onlyoffice-editor {
    position: relative;
    width: 100%;
    overflow: hidden;
    .editor-placeholder {
        width: 100%;
        height: 100%;
    }
    .editor-loading {
        position: absolute;
        top: 16px;
        left: 50%;
        transform: translateX(-50%);
        z-index: 10;
        color: #909399;
        font-size: 14px;
    }
    .editor-error {
        position: absolute;
        top: 16px;
        left: 50%;
        transform: translateX(-50%);
        z-index: 10;
        width: 80%;
    }
}
</style>
