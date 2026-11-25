<template>
    <el-upload
        ref="upload"
        :show-file-list="false"
        :auto-upload="false"
        :on-change="handleChange"
        v-bind="$attrs"
    >
        <template #trigger>
            <el-button type="primary">选择文件</el-button>
        </template>

        <!-- 展示上传文件区域 -->
        <g-analysis-files v-model:isUploading="page.isUploadingFile" v-model:data="page.fileList" v-bind="$attrs" v-if="showFileCard && page.fileList?.length > 0"></g-analysis-files>
    </el-upload>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs,ref, useSlots, computed, nextTick, watch } from "vue"
import { deepCopy, passLimitSizeMB } from "@/utils/index"
import { getToken } from '@/utils/auth'
import { ElForm, ElMessage, ElMessageBox } from "element-plus"

export default defineComponent({
    name: "",
    components: {
    },
    props: {
        showFileCard: {
            type: Boolean,
            default: false
        },
        sizeLimitMB: {
            type: Number,
            default: -1
        },
        data: {
            type: Array,
            default: () => [],
        },
        limit: {
            type: Number,
        },
        // 文件校验钩子：返回 true 放行，返回字符串则提示并拒绝加入列表（如限制不允许图片）
        fileValidator: {
            type: Function,
            default: undefined,
        }
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible:true,
            page: {
                isUploadingFile: false,
                fileList: [],
            }
        })
        // watch(() => prop.data, (newVal) => {
        //     if (newVal && newVal.length > 0) {
        //         initFileList()
        //     }
        // }, { deep: true })
        watch(() => state.page.fileList, (newVal) => {
            const diff = JSON.stringify(state.page.fileList) !== JSON.stringify(prop.data)
            if (diff) {
                emit('update:data', state.page.fileList)
            }
        }, { deep: true })

        const hasSlot = computed<any>(() => (name) => {
            return !!useSlots()[name];
        });
            
        const initFileList = () => {
            state.page.fileList = deepCopy(prop.data)
        }
        const handleChange = (file, fileList) =>{
            const isOverLen = prop.limit && (state.page.fileList.length >= prop.limit)
            if (isOverLen) {
                ElMessage({
                    type: 'warning',
                    message: `最多只能上传 ${prop.limit} 个文件`
                })
                return
            }
            if (prop.fileValidator) {
                const checkResult = prop.fileValidator(file)
                if (checkResult !== true) {
                    ElMessage({
                        type: 'warning',
                        message: typeof checkResult === 'string' ? checkResult : '文件类型不允许上传'
                    })
                    return
                }
            }

            passLimitSizeMB(prop.sizeLimitMB, file).then(() => {
                
                const isExistIndex = state.page.fileList.findIndex(item => item.uid === file.uid)

                if (isExistIndex >= 0) {
                    state.page.fileList.splice(isExistIndex, 1, file)
                }
                else {
                    state.page.fileList.push(file);
                }

                emit('fileChange', file, fileList)
            })
        }
        onMounted(() =>{
            initFileList()
        })
        return {
            ...toRefs(state),
            hasSlot,
            handleChange,
        }
    }
})
</script>
<style lang="scss" scoped>

</style>