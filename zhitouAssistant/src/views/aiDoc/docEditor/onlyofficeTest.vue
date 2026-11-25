<template>
    <div class="onlyoffice-test">
        <div class="toolbar">
            <el-input v-model="form.docId" placeholder="docId（走后端 ooxmlConfig）" style="width: 200px" />
            <el-button type="primary" @click="onLoad">加载文档</el-button>
            <el-divider direction="vertical" />
            <el-button @click="onInsert">光标处插入文本</el-button>
            <el-button @click="onReplace">替换选中文本</el-button>
            <el-button @click="onGetSelection">读取选中</el-button>
            <el-button @click="onInsertImage">插入图片</el-button>
            <el-button @click="onLocate">定位标题</el-button>
            <el-divider direction="vertical" />
            <el-button type="success" @click="onSave">保存(forcesave)</el-button>
            <el-button type="success" @click="onExport">导出 docx</el-button>
        </div>
        <div class="toolbar">
            <el-input v-model="form.locateText" placeholder="定位标题文本" style="width: 180px" />
            <el-input v-model="form.imageUrl" placeholder="图片 URL" style="width: 320px" />
            <el-input v-model="form.configJson" placeholder="或直接粘贴完整 DocEditor config JSON（优先于 docId）" style="width: 480px" />
        </div>
        <div class="editor-area">
            <gOnlyofficeEditor
                ref="editorRef"
                :doc-id="form.loadedDocId"
                :config="form.loadedConfig"
                @ready="onReady"
                @error="onError"
            />
        </div>
    </div>
</template>

<script lang="ts">
/**
 * OnlyOffice 编辑器 spike 验证页（/aiDoc/onlyofficeTest）
 * 验证项（对应改造计划 Phase 1 前置 spike）：
 *  1. 文档加载（docx 原样渲染）
 *  2. callCommand 是否可用（社区版无 Automation API 则全部命令失败 → 许可决策依据）
 *  3. 光标处插入段落 / 替换选中文本 / 读取选中 / 插入图片 / 按标题定位
 *  4. forcesave 链路（需后端转发 Command Service）
 */
import { defineComponent, reactive, ref, toRefs } from 'vue'
import { ElMessage } from 'element-plus'
import gOnlyofficeEditor from '@/components/gOnlyofficeEditor/index.vue'

export default defineComponent({
    components: { gOnlyofficeEditor },
    setup() {
        const editorRef = ref<any>(null)
        const state = reactive({
            form: {
                docId: '',
                loadedDocId: '',
                loadedConfig: null as any,
                configJson: '',
                locateText: '一、',
                imageUrl: '',
            },
        })

        const onLoad = () => {
            if (state.form.configJson.trim()) {
                try {
                    state.form.loadedConfig = JSON.parse(state.form.configJson)
                    state.form.loadedDocId = ''
                } catch (e) {
                    ElMessage.error('config JSON 解析失败')
                    return
                }
            } else {
                if (!state.form.docId) {
                    ElMessage.warning('请输入 docId 或粘贴 config JSON')
                    return
                }
                state.form.loadedConfig = null
                state.form.loadedDocId = state.form.docId
            }
        }

        const guard = () => {
            if (!editorRef.value) {
                ElMessage.warning('编辑器未初始化')
                return false
            }
            return true
        }

        const onInsert = async () => {
            if (!guard()) return
            const n = await editorRef.value.insertGeneratedContent('这是 spike 验证插入的第一段。\n这是第二段，验证多段落插入。')
            ElMessage.success(`已插入 ${n} 个段落`)
        }

        const onReplace = async () => {
            if (!guard()) return
            const res = await editorRef.value.replaceSelection('[spike] 替换后的文本')
            if (res && res.ok === false) {
                ElMessage.warning('请先在文档中选中文字')
            } else {
                ElMessage.success('替换完成')
            }
        }

        const onGetSelection = async () => {
            if (!guard()) return
            const text = await editorRef.value.getSelectedText()
            ElMessage.info(text ? `选中文本：${text.slice(0, 50)}` : '未选中任何文本')
        }

        const onInsertImage = async () => {
            if (!guard()) return
            if (!state.form.imageUrl) {
                ElMessage.warning('请填写图片 URL')
                return
            }
            await editorRef.value.insertImageContent({ src: state.form.imageUrl })
            ElMessage.success('图片已插入')
        }

        const onLocate = async () => {
            if (!guard()) return
            const ok = await editorRef.value.scrollToHeading(state.form.locateText)
            ElMessage[ok ? 'success' : 'warning'](ok ? '已定位' : '未找到该标题')
        }

        const onSave = async () => {
            if (!guard()) return
            await editorRef.value.saveDoc()
        }

        const onExport = () => {
            if (!guard()) return
            editorRef.value.downloadDoc('docx')
        }

        const onReady = () => ElMessage.success('文档就绪')
        const onError = (e: any) => ElMessage.error(e?.message || '编辑器错误')

        return {
            ...toRefs(state),
            editorRef,
            onLoad,
            onInsert,
            onReplace,
            onGetSelection,
            onInsertImage,
            onLocate,
            onSave,
            onExport,
            onReady,
            onError,
        }
    },
})
</script>

<style lang="scss" scoped>
.onlyoffice-test {
    display: flex;
    flex-direction: column;
    height: 100%;
    padding: 12px;
    box-sizing: border-box;
    background: #f5f7fa;
    .toolbar {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 8px;
        flex-shrink: 0;
    }
    .editor-area {
        flex: 1;
        min-height: 0;
        background: #fff;
        border-radius: 8px;
        overflow: hidden;
    }
}
</style>
