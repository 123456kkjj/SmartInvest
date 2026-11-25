<template>
    <div class="">
        <div class="desc">仅识别附件中的文字</div>
        <div class="g-flex file-list-box g-p-t-6 g-m-t-8">
            <file-info :file="item" showDel v-for="(item, index) in data" :key="String(index)" @delete="deleteFile"></file-info>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, watch, onMounted, computed, nextTick } from 'vue'
import { fileTransferStart, fileTransferStop } from './service/api';
import fileInfo from './fileInfo.vue'
import { deepCopy } from '@/utils';

export default defineComponent({
    props: {
        data: {
            type: Array,
            default: () => [],
        },
        modelId: {
            type: Number || String,
        },
        isSingleModelTalk: {
            type: Boolean
        },
    },
    components: {
        fileInfo,
    },
    setup(prop, { emit }) {
        const state = reactive({
            uploadingCount: 0,
        });
        watch(() => prop.data, () => {
            fileChange()
        }, {deep: true})
        
        const isUploading = computed(() => {
            const isUploading = state.uploadingCount > 0
            emit('update:isUploading', isUploading)

            return isUploading
        })

        // 文件改变时
        const fileChange = () => {
            // 如果有提交中的状态，等待之后再执行
            if (isUploading.value) {
                setTimeout(() => {
                    fileChange()
                }, 1000)
                return
            }

            // 准备上传状态的文件
            const readyFiles = prop.data?.filter((file: any) => file.status === 'ready')
            if (readyFiles?.length > 0) {
                readyFiles.map((file) => {
                    // 上传文件
                    uploadFile(file)
                })
            }
        }
        // 上传文件
        const uploadFile = (file) => {
            state.uploadingCount++

            let fetchForm = new FormData()
            const taskId = `${new Date().getTime()}_${Math.floor(Math.random() * 10000000000000)}`


            // 修改文件状态
            updateFileStatus(file, 'uploading', taskId)

            // 模型
            if (prop.isSingleModelTalk) {
                fetchForm.append('botId', String(prop.modelId))
            }
            // 助手
            else {
                fetchForm.append('assistantId', String(prop.modelId))
            }
            
            fetchForm.append('taskId', String(taskId))
            fetchForm.append('file', file.raw)

            fileTransferStart(fetchForm).then((res: any) => {
                nextTick(() => {
                    updateFileInfo(file, res, taskId)
                })
            }).catch(() => {
                nextTick(() => {
                    updateFileStatus(file, 'fail', taskId)
                })
            }).finally(() => {
                state.uploadingCount--
            })

        }
        // 更新文件信息
        const updateFileInfo = (file, res, taskId) => {
            const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
            const f = {
                ...file,
                targetUrl: res.data.fileUrl,
                status: 'success',
                id: res.data.id,
                taskId,
            }

            const list = prop.data
            list[i] = f
            emit('update:data', list)
        }
        // 更新文件状态
        const updateFileStatus = (file, status, taskId) => {
            const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
            const f = {
                ...file,
                status,
                taskId,
            }

            const list = prop.data
            list[i] = f
            emit('update:data', list)
        }
        const updateFileTaskId = (file, taskId) => {
            const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
            const f = {
                ...file,
                taskId,
            }

            const list = prop.data
            list[i] = f
            emit('update:data', list)
        }
        const deleteFile = (file) => {
            const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
            const taskId = (prop as any).data[i]?.taskId
            const d = {
                fileId: file.id,
                taskId,
            }
            fileTransferStop(d).then(res => {
                let list = deepCopy(prop.data)
                list.splice(i, 1)
                emit('update:data', list)
            })
        }
        onMounted(() => {
            fileChange()
        })
        return {
            ...toRefs(state),
            deleteFile,
        }
    },
})
</script>
<style lang="scss" scoped>
.desc {
    font-size: 13px;
    color: #384D6B;
    line-height: 12px;
}
.file-list-box  {
    flex-wrap: wrap;
    max-height: 160px;
    overflow-y: auto;
}
</style>
