<template>
    <div class="editor—wrapper">
        <div class="g-flex">
            <!-- 头部菜单 -->
            <div class="toolbar" id="toolbarContainer"></div>

            <el-button type="primary" @click="exportFullArticle">导出</el-button>
        </div>
        <!-- 编辑器 -->
        <div class="editor" id="editorContainer" @mouseup="onMouseup" @click.left="hideRightMenu" @click.right="showRightMenu"></div>
        

        <div class="footer" v-if="docBaseInfo.status === 'progress'">
            <el-divider class="g-m-b-16" />
            <el-button :color="getThemeConfig.primaryColor" @click="stopCreateArticle">停止生成</el-button>
        </div>

        <div class="message g-flex" :class="page.showSaveMessage && 'show'">
            <!-- <el-icon color="#67c23a"><CircleCheck /></el-icon>
            <span class="g-m-l-6">保存成功</span> -->

            <el-alert title="保存成功" :closable="false" type="success" show-icon />
        </div>
    </div>

    <div class="right-menu" :style="page.rightMenuStyle" @mousedown.prevent v-if="page.rightMenuShow">
        <rightMenu @choose="onChooseMenu" />
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, onUnmounted, reactive, ref, toRefs, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createEditor, createToolbar, DomEditor, IDomEditor, SlateElement, Boot, SlateEditor, SlateNode, IButtonMenu } from '@wangeditor/editor'
import '@wangeditor/editor/dist/css/style.css'

import { menus, editorConfig, toolbarConfig } from '@/views/components/editor/service/menu.js'
import { chooseMenu, getMenuConfig, isChoose, logLastCursorDom, removeHighlight, selectText } from './service/editor copy'
import rightMenu from './components/rightMenuRow.vue'
import { ElMessage } from 'element-plus'
import { docSave } from './service/api'
import { debounce, deepCopy } from '@/utils/index'
import { off } from 'codemirror'
import { exportTalkToWord } from './service/utils'
import { createSmartScroll } from '@/utils/smartScroll'
import useScrollToBottom from '@/utils/useScrollToBottom'
import getThemeConfig from '@/theme/index'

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
        }
    },
    components: {
        rightMenu,
    },
    setup(prop, { emit }) {
        const route = useRoute()
        const router = useRouter()
        const state = reactive({
            page: {
                showSaveMessage: false,

                rightMenuShow: false,
                rightMenuStyle: {
                    top: '0px',
                    left: '0px',
                },

                selectedText: '',
                selection: {}, // 选中的
                selected: {}, // 选中后上色高亮的
            }
        })

        // 生成文章更新
        watch(() => prop.data, () => {
            updateEditor(prop.data)
        })

        // 首次生成文章，在结束时，自动保存数据
        watch(() => prop.docBaseInfo.status, () => {
            const {status, renderScene} = prop.docBaseInfo
            const needAutoSave = renderScene === 'create' && (status === 'end' || status === 'error')
            if (needAutoSave) {
                saveDoc()
            }
        })

        // 插入文本
        watch(() => prop.changeArea, () => {
            updateText()
        }, { deep: true })

        const initEditor = () => {
            // 编辑器配置
            const eConfig = {
                ...editorConfig,
                onChange(editor) {
                    // 内容变化，自动保存
                    const {status} = prop.docBaseInfo
                    if (status === 'end') {
                        emit('editorChange')
                        autoSave()
                    }
                },
                onCreated() {
                },
            }
            
            editor = createEditor({
                selector: '#editorContainer',
                html: prop.data,
                config: eConfig,
                mode: 'simple', // or 'simple' 'default'
            })
    
            const toolbar = createToolbar({
                editor,
                selector: '#toolbarContainer',
                config: toolbarConfig,
                mode: 'default',
            })
        }
        const scrollToBottom = useScrollToBottom('editorContainer')
        const updateEditor = (text) => {
            // 渲染历史文章，则使用滚动条保持在顶部的方式
            if (prop.docBaseInfo.renderScene === 'history') {
                safeSetHtml(editor, text)
            }
            else {
                editor.setHtml(text)
            }

            if (prop.docBaseInfo.renderScene === 'create') {
                scrollToBottom.scroll()
            }

            // safeSetHtml(editor, text)
            // nextTick(() => {
            //     smartScroll.scrollToBottom()
            // })
        }
        const safeSetHtml = (editor: any, html: string) => {
            const container = document.getElementById('editorContainer')
            const scrollTop = container?.scrollTop || 0

            editor.setHtml(html)

            if (container) {
                container.scrollTop = scrollTop
            }
        }
        
        // 插入、替换文本
        const updateText = () => {
            const { replaceText, insertText } = prop.changeArea
            const hasSelection = Object.keys(state.page.selection)?.length > 0

            if (replaceText) {
                if (!hasSelection && !prop.changeArea.isFullText) {
                    ElMessage.info('请先选中需要修改的文字')
                    return
                }
                
                rText(replaceText)
            }
            else if (insertText) {
                if (!hasSelection) {
                    ElMessage.info('请先选中需要修改的文字')
                    return
                }

                iText(insertText)
            }


            // 清除选区数据
            nextTick(() => {
                //updateSelection({})
            })
        }
        // 替换
        const rText = (text) => {
            if (prop.changeArea.isFullText) {
                editor.setHtml(text)
                cleanChangeArea()
                return
            }
            const selection = JSON.parse(JSON.stringify(state.page.selection))
            editor.select(selection)
            // 替换文本
            editor.insertText(text)
            if (selection.focus) {
                const diff = text.length - state.page.selectedText.length
                const selection2 = JSON.parse(JSON.stringify(selection))
                selection2.focus.offset += diff
                editor.select(selection2)
            }
            // 清除旧数据
            cleanChangeArea()
        }

        // 插入
        const iText = (text) => {
            const selection = {
                ...(state as any).page.selection,
                anchor: (state as any).page.selection.focus
            }
            // 光标移到选区最后
            selectText(editor, selection)

            // 插入
            editor.insertText(text)

            // 清除旧数据
            cleanChangeArea()

            // 清除选中
            setTimeout(() => {
                try {
                    editor.deselect()
                } catch (e) { console.log() }
            }, 10)
        }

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

        // 展示右键菜单
        const showTextMenu = (e) => {
            const config = getMenuConfig(e)
            const pos = getSelectionBottomPosition()
            if (config) {
                state.page.rightMenuShow = config.show

                // state.page.rightMenuStyle.left = config.x + 'px'
                // state.page.rightMenuStyle.top = config.y + 'px'

                state.page.rightMenuStyle.left = pos.x + 'px'
                state.page.rightMenuStyle.top = (pos.y + 6) + 'px'
            }
        }

        function getSelectionBottomPosition() {
            const selection = window.getSelection();
            if (!selection || selection.rangeCount === 0) return null;

            const range = selection.getRangeAt(0);
            const rect = range.getBoundingClientRect();

            return {
                x: rect.left + window.scrollX,    // 横坐标（页面相对）
                y: rect.bottom + window.scrollY   // 纵坐标（选区底部坐标，页面相对）
            };
        }
        
        // 更新选区数据
        const updateSelection = (selection = editor.selection) => {
            state.page.selection = deepCopy(selection)
        }

        // 鼠标抬起
        const onMouseup = (e) => {
            // 显示右键菜单
            showRightMenu(e)

            // 记录最后点击的Dom
            logLastCursorDom(e)
        }

        // 右键菜单
        const showRightMenu = (e) => {
            const ischoose = isChoose(editor)
            if (ischoose) {
                showTextMenu(e)
            }
        }

        // 选中菜单
        const onChooseMenu = (title) => {
            // 获取选中内容
            const params = chooseMenu({ title, editor })

            // 更新选区数据
            updateSelection(editor.selection)
            state.page.selectedText = params.textParams.selectedText
            
            // 插入表单
            emit('onChooseMenu', params)

            // 关闭菜单
            state.page.rightMenuShow = false
        }


        const hideRightMenu = (e) => {
            const ischoose = isChoose(editor)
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

        // 导出
        const exportFullArticle = () => {
            ElMessage.success('导出中，请稍等')
            const dom = document.getElementById('editorContainer')
            const title = prop.docBaseInfo.title
            exportTalkToWord(dom, { title, })
        }

        // 自动保存
        const autoSave = debounce(() => {
            saveDoc()
        }, 5000)
        const saveDoc = () => {
            const docId = prop.docBaseInfo.docId
            if (!docId) {
                return
            }

            const data = {
                content: editor.getHtml(),
                id: docId,
            }
            docSave(data).then(res => {
                state.page.showSaveMessage = true
                
                setTimeout(() => {
                    state.page.showSaveMessage = false
                }, 2000)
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
            initEditor()
            initScroll()
        })
        onUnmounted(() => {
            // smartScroll?.destroy()
        })
        return {
            ...toRefs(state),
            showTextMenu,
            onMouseup,
            onChooseMenu,
            hideRightMenu,
            showRightMenu,
            stopCreateArticle,
            exportFullArticle,
            getThemeConfig,
            saveDoc,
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
    overflow-y: auto;
    box-sizing: border-box;
    background: #FFF;
    border-radius: 8px;
}
.toolbar {

}
.editor {
    flex: 1;
    width: 100%;
    max-width: 1000px;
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
    span,
    applet, object, iframe,
    h1, h2, h3, h4, h5, h6, p, blockquote, pre,
    a, abbr, acronym, address, big, cite, code,
    del, dfn, em, img, ins, kbd, q, s, samp,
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
    bottom: 20px;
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
</style>
