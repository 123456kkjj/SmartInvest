<template>
    <el-dialog :model-value="visible" :title="title || '新建下载任务'" :before-close="handleClose"
        :close-on-click-modal="false" :width="640" class="g-download-dialog">
        <div class="download-panel">
            <div class="form-row">
                <span class="form-label">地址:</span>
                <el-input v-model="form.address" readonly class="form-input" />
            </div>
            <div class="form-row">
                <span class="form-label">文件名:</span>
                <el-input v-model="form.fileName" class="form-input" placeholder="请输入文件名" maxlength="100" />
            </div>
            <div class="form-row">
                <span class="form-label">保存到:</span>
                <el-input v-model="form.savePath" readonly class="form-input" placeholder="默认下载目录" />
                <el-button class="browse-btn" @click="browseDirectory">浏览</el-button>
            </div>
            <div class="form-row silent-row">
                <span class="form-label"></span>
                <el-checkbox v-model="form.silent">开启静默下载，下载时不弹出下载框。</el-checkbox>
            </div>
        </div>
        <template #footer>
            <div class="download-footer">
                <el-button @click="handleDownload(true)" :loading="downloading">下载并打开</el-button>
                <el-button type="primary" @click="handleDownload(false)" :loading="downloading">下载</el-button>
                <el-button @click="handleClose">取消</el-button>
            </div>
        </template>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs } from "vue"
import { ElMessage } from "element-plus"
import FileSaver from 'file-saver'
import { setSilentDownload } from "@/utils/download"
export default defineComponent({
    name: "gDownloadDialog",
    props: {
        title: {
            type: String,
        },
        url: {
            type: String,
        },
        fileName: {
            type: String,
        },
        // 下载逻辑，入参为用户确认后的文件名；返回 Blob 时由组件统一保存（支持写入浏览选择的目录），返回 void 表示回调内已自行保存
        download: {
            type: Function,
            required: true,
        },
        // 「下载并打开」逻辑，不传则回退为 download
        openAfter: {
            type: Function,
        },
        close: {
            type: Function,
        },
    },
    setup(prop) {
        const state = reactive({
            visible: true,
            downloading: false,
            dirHandle: null as any,
            form: {
                address: prop.url || '-',
                fileName: prop.fileName || '',
                savePath: '',
                silent: false,
            },
        })
        const handleClose = () => {
            state.visible = false
            prop.close(300)
        }
        const browseDirectory = async () => {
            const picker = (window as any).showDirectoryPicker
            if (!picker) {
                ElMessage.warning('当前浏览器不支持选择保存目录，文件将下载到默认下载目录')
                return
            }
            try {
                state.dirHandle = await picker()
                state.form.savePath = state.dirHandle.name
            } catch (e) {
                // 用户取消选择
            }
        }
        const saveBlob = async (blob: Blob, fileName: string) => {
            if (state.dirHandle) {
                const fileHandle = await state.dirHandle.getFileHandle(fileName, { create: true })
                const writable = await fileHandle.createWritable()
                await writable.write(blob)
                await writable.close()
                return
            }
            FileSaver.saveAs(blob, fileName)
        }
        const handleDownload = async (openAfter = false) => {
            if (!state.form.fileName) {
                ElMessage.warning('请输入文件名')
                return
            }
            setSilentDownload(state.form.silent)
            state.downloading = true
            try {
                const fn = openAfter && prop.openAfter ? prop.openAfter : prop.download
                const result = await fn(state.form.fileName)
                if (result instanceof Blob) {
                    await saveBlob(result, state.form.fileName)
                    if (openAfter) {
                        window.open(URL.createObjectURL(result))
                    }
                }
                ElMessage.success('开始下载，请到浏览器下载记录查看进度')
                handleClose()
            } finally {
                state.downloading = false
            }
        }
        return {
            ...toRefs(state),
            handleClose,
            browseDirectory,
            handleDownload,
        }
    }
})
</script>
<style lang="scss" scoped>
.download-panel {
    background: #FFF;
    border-radius: 8px;
    padding: 28px 24px 10px;
}

.form-row {
    display: flex;
    align-items: center;
    margin-bottom: 18px;
}

.form-label {
    width: 60px;
    flex-shrink: 0;
    font-size: 15px;
    color: #1D2129;
}

.form-input {
    flex: 1;
}

.browse-btn {
    margin-left: 12px;
}

.silent-row {
    margin-bottom: 8px;
}

.download-footer {
    display: flex;
    justify-content: center;
    .el-button {
        background-color: transparent;
    }
    .el-button.el-button--primary {
        background-color: #0256FF;
    }
}
</style>
<!-- el-dialog 会 teleport 到 body，外壳元素不带本组件的 scoped 属性，外壳样式需用全局选择器 -->
<style lang="scss">
.el-dialog.g-download-dialog {
    border-radius: 12px;
    overflow: hidden;
    background:
        linear-gradient(180deg, rgba(255, 255, 255, .55), rgba(255, 255, 255, .72)),
        url('~@/assets/img/brand/xinge-pigeon.svg') no-repeat right -10px bottom -14px / 170px auto,
        linear-gradient(180deg, #F1FBF7 0%, #FBFEFC 100%);

    .el-dialog__header {
        padding: 16px 20px 12px;
        margin-right: 0;
    }

    .el-dialog__title {
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
    }

    .el-dialog__body {
        padding: 0 16px 16px;
    }

    .el-dialog__footer {
        padding: 4px 16px 20px;
    }

    // 底部常规按钮背景透明
    .el-button--default {
        background: transparent;
    }
}
</style>
