<template>
    <div class="g-flex file-list-box g-p-t-6 g-m-t-8">
        <file-info :file="item" showDel v-for="(item, index) in data" :key="String(item)" @delete="file => deleteFile(file, index)" v-bind="$attrs"></file-info>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, watch, onMounted, computed, nextTick } from 'vue'
import fileInfo from './fileInfo.vue'
import { deepCopy } from '@/utils';
import request from '@/utils/request';
import { axiosWithHeaders } from '@/utils/header'
import { DifyBidApiKey } from '@/agent/apiKeys'
export default defineComponent({
    props: {
        data: {
            type: Array,
            default: () => [],
        },
        // 上传地址（无需拼接开头的标识：/api）
        action: {
            type: String,
        },
        // 关闭上传的地址
        closeAction: {
            type: String,
        },
        // 需要附带在提交接口的表单信息
        baseFormData: {
            type: Object,
            default: () => ({}),
        },
        // 动态任务标识id：如果为空，则无需传递；如果有值，则使用该[key] : (动态随机数）传给接口
        dynamicKey: {
            type: String,
            default: '',
        },
        // 是否使用axiosWithHeaders发送请求
        useAxiosWithHeaders: {
            type: Boolean,
            default: false
        },
        // 上传文件使用的 Dify 应用 apiKey（文件 id 与该应用绑定）
        apiKey: {
            type: String,
            default: DifyBidApiKey
        }
    },
    components: {
        fileInfo,
    },
    setup(prop, { emit }) {
        const state = reactive({
            uploadingCount: 0,
        });
        watch(() => prop.data, () => {
            nextTick(() => {
                fileChange()
            })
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
                readyFiles.forEach((file: any) => {
                    uploadFile(file)
                })
            }
        }
        const fileTransferStart = (data: any) => {
           if (prop.useAxiosWithHeaders) {
                return axiosWithHeaders({
                    headers:{Authorization: prop.apiKey},
                    url: prop.action,
                    method: 'POST',
                    data: data
                })
            } else {
                return request({
                    url: prop.action,
                    method: 'POST',
                    data: data,
                })
            }
        }
        const fileTransferStop = (data: any) => {
            return request({
                url: prop.closeAction,
                method: 'POST',
                data: data
            })
        }
        // 上传文件
        const uploadFile = (file) => {
            state.uploadingCount++

            let fetchForm = new FormData()
            const dynamicValue = `${new Date().getTime()}_${Math.floor(Math.random() * 10000000000000)}`

            // 修改文件状态
            updateFileStatus(file, 'uploading', dynamicValue)

            // 文件
            fetchForm.append('file', file.raw)

            // 动态任务标识
            if (prop.dynamicKey) {
                fetchForm.append(prop.dynamicKey, dynamicValue)
            }

            // 基础表单数据内容
            const baseFormDataKeys = Object.keys(prop.baseFormData || {})
            if (baseFormDataKeys.length > 0) {
                baseFormDataKeys.forEach((key) => {
                    fetchForm.append(key, prop.baseFormData[key])
                })
            }

            // 开始提交
            fileTransferStart(fetchForm).then((res: any) => {
                nextTick(() => {
                    updateFileInfo(file, res, dynamicValue)
                })
            }).catch(() => {
                nextTick(() => {
                    updateFileStatus(file, 'fail', dynamicValue)
                })
            }).finally(() => {
                state.uploadingCount--
            })

        }
        // 更新文件信息
        const updateFileInfo = (file, res, dynamicValue) => {
            const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
            const f = {
                ...file,
                targetUrl: res.data?.fileUrl || res.data?.preview_url,
                status: 'success',
                id: res.data.id,
                data: res.data,
            }

            if (prop.dynamicKey) {
                f[prop.dynamicKey] = dynamicValue
            }

            const list = prop.data
            list[i] = f
            emit('update:data', list)
        }
        // 更新文件状态
        const updateFileStatus = (file, status, dynamicValue) => {
            const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
            const f = {
                ...file,
                status,
            }

            if (prop.dynamicKey) {
                f[prop.dynamicKey] = dynamicValue
            }

            const list = prop.data
            list[i] = f
            emit('update:data', list)
        }
        // const updateFileTaskId = (file, taskId) => {
        //     const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
        //     const f = {
        //         ...file,
        //         taskId,
        //     }

        //     const list = prop.data
        //     list[i] = f
        //     emit('update:data', list)
        // }
        const deleteFile = (file, i) => {
            // const i = prop.data?.findIndex((item: any) => item.uid === file.uid)
            const dynamicValue = (prop as any).data[i]?.[prop.dynamicKey]
            const d = {
                fileId: file.id,
            }

            if (file.status === 'uploading') {
                state.uploadingCount--
            }

            if (prop.dynamicKey) {
                d[prop.dynamicKey] = dynamicValue
            }
            
            nextTick(() => {
                // 页面删除内容
                let list = deepCopy(prop.data)
                list.splice(i, 1)
                emit('update:data', list)

                // 当存在key，但value没有值时，退出
                if (prop.dynamicKey && !dynamicValue) {
                    return
                }
                // 调用终止上传接口
                if(prop.closeAction){
                    fileTransferStop(d).then(res => {})
                }
            })
        }
        onMounted(() => {
            fileChange()
        })
        return {
            ...toRefs(state),
            deleteFile,
            isUploading,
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
