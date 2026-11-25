<template>
    <div class="editor—wrapper">
        <div class="g-flex">
            <!-- 头部菜单 -->
            <div class="toolbar" id="toolbarContainer"></div>
        </div>
        <!-- 编辑器 -->
        <div class="editor" id="editorContainer"></div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, onUnmounted, reactive, ref, toRefs, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createEditor, createToolbar, DomEditor, IDomEditor, SlateElement, Boot, SlateEditor, SlateNode, IButtonMenu } from '@wangeditor/editor'
import '@wangeditor/editor/dist/css/style.css'

import { menus, editorConfig, toolbarConfig } from '@/views/components/editor/service/menu'
import { scrollToBottom } from '@/utils/sse'
import { chooseMenu, getMenuConfig, isChoose, logLastCursorDom, removeHighlight, selectText } from './service/editor'
import rightMenu from './components/rightMenu.vue'
import { ElMessage } from 'element-plus'
import { docSave } from './service/api'
import { debounce, deepCopy } from '@/utils/index'
import { off } from 'codemirror'
import { exportTalkToWord } from './service/utils'
import { createSmartScroll } from '@/utils/smartScroll'

let editor

let smartScroll: ReturnType<typeof createSmartScroll>
export default defineComponent({
    props: {
        data: {
            type: String,
        },
    },
    components: {
    },
    setup(prop, { emit }) {
        const state = reactive({
            page: {
                showSaveMessage: false,

                rightMenuShow: false,
                rightMenuStyle: {
                    top: '0px',
                    left: '0px',
                },

                selection: {}, // 选中的
                selected: {}, // 选中后上色高亮的
            }
        })

        // 生成文章更新
        watch(() => prop.data, () => {
            const diff = editor.getHtml() !== prop.data
            if (diff) {
                updateEditor(prop.data)
            }
        })

        const initEditor = () => {
            // 编辑器配置
            const eConfig = {
                ...editorConfig,
                onChange(editor) {
                    // 内容变化，自动保存
                    emit('update:data', editor.getHtml())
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
        const updateEditor = (text) => {
            editor.setHtml(text)
            nextTick(() => {
                scrollToBottom('editorContainer')
            })
        }

        onMounted(() => {
            initEditor()
        })
        onUnmounted(() => {
        })
        return {
            ...toRefs(state),
        }
    },
})
</script>
<style lang="scss" scoped>
.editor—wrapper {
    display: flex;
    flex-direction: column;
    position: relative;
    // padding: 20px;
    border: 1px solid #ccc;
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
