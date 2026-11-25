<template>
    <el-dialog
        :model-value="visible"
        :title="title"
        width="1000px"
        top="100px"
        center
        class="rich-text-view-dialog"
        :close-on-click-modal="false"
        :before-close="onClose"
    >
        <div class="editor" id="editorViewContainer"></div>
    </el-dialog>

</template>
<script lang="ts">
import { simulateProgress } from '@/utils'
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs } from 'vue'
import { createEditor, createToolbar, DomEditor, IDomEditor, SlateElement, Boot, SlateEditor, SlateNode, IButtonMenu } from '@wangeditor/editor'
import { menus, editorConfig, toolbarConfig } from '@/views/components/editor/service/menu'

let editor
export default defineComponent({
    props: {
        close: {
            type: Function,
        },
        title: {
            type: String,
        },
        data: {
            type: String,
        },
    },
    components: {
        
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible: true,
            page: {
                percentage: {
                    progress: 0,
                    isShow: false,
                }
            }
        })

        const onClose = () => {
            state.visible = false
            prop.close && prop.close(300)
        }
        const initEditor = () => {
            // 编辑器配置
            const eConfig = {
                ...editorConfig,
                readOnly: true,
                onChange(editor) {
                    // 内容变化，自动保存
                    emit('update:data', editor.getHtml())
                },
                onCreated() {
                },
            }
            
            editor = createEditor({
                selector: '#editorViewContainer',
                html: prop.data,
                config: eConfig,
                mode: 'simple', // or 'simple' 'default'
            })
    
        }

        onMounted(() => {
            nextTick(() => {
                initEditor()
            })
        })
        onMounted(() => {
        })
        return {
            ...toRefs(state),
            onClose,
        }
    },
})
</script>
<style lang="scss">
.rich-text-view-dialog {
    .el-dialog__body {
        background: rgba(242, 243, 245, 1);
    }
    .w-e-scroll {
        overflow-y: auto;
    }
}
</style>
<style lang="scss" scoped>
.editor {
    margin: 0 auto;
    max-width: 890px;
    height: 1000px;
    padding: 20px;
    overflow-y: auto;
    box-sizing: border-box;
    background: #FFF;
}
</style>
