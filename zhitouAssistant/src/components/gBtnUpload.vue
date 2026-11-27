<template>
    <el-upload style="width: 100%" ref="upload" 
        class="" 
        :headers="{Authorization: token, 'x-token': token,}" 
        :limit="limit >= 0 ? limit : undefined" 
        :accept="acceptType"
        :multiple="multiple"
        :show-file-list="showFileList"
        :on-remove="handleRemove" 
        :on-error="handleError" 
        :on-success="onSuccess" 
        :on-exceed="handleExceed"
        :on-change="handleChange"
        :before-upload="handleBeforeUpload"
        :action=action
        :data="uploadData"
        :drag="drag"
        :on-progress="handleProgress"
        >
        <!-- v-model:file-list="fileList"  -->
        <!-- 有自定义内容时优先渲染；drag 模式下也保留自定义内容，由 el-upload-dragger 接管拖拽 -->
        <template v-if="hasSlot('main')">
            <slot name="main"></slot>
        </template>
        <el-button type="primary" v-else-if="!drag">{{btnName}}</el-button>

        <div class="drag-box" v-else v-loading="submitLoading">
            <el-icon size="50"><UploadFilled /></el-icon>
            <p class="title g-m-t-16">将文件拖到此处或<span>点击上传</span></p>
        </div>
        <template #tip>
            <slot name="uploadTip"></slot>
        </template>
        
    </el-upload>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs,ref, useSlots, computed, nextTick } from "vue"
import { ElMessageSuccess, verificationFormat} from "@/utils/index"
import { getToken } from '@/utils/auth'
import { ElForm, ElMessage, ElMessageBox } from "element-plus"
import type { UploadInstance, UploadProps, UploadRawFile } from 'element-plus'
import { genFileId } from 'element-plus'
export default defineComponent({
    name: "",
    props: {
        callback:{
            type:Function
        },
        btnName:{
            type:String,
            default:'点击上传'
        },
        limit:{
            type:Number,
            default: -1
        },
        multiple:{
            type:Boolean,
            default:false
        },
        acceptType:{
            type:String,
            default:''
        },
        action:{
            type:String,
            default: process.env.VUE_APP_APIHOST + '/file/files'
        },
        showFileList: {
            type: Boolean,
            default: true
        },
        data: {
            type: Object,
        },
        // 需要随机数的data中的key
        randomKeys: {
            type: Array,
        },
        sizeLimitMB: {
            type: Number,
            default: 100
        },
        drag: {
            type: Boolean,
            default: false
        },
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible:true,
            submitLoading:false,
            token:'',
            fileList:[],
            rules: {
                file: [
                    {
                        required: true,
                        message: "必填项不能为空",
                        trigger: "blur",
                    },
                ],
            },
            uploadData: {},
        })
        const hasSlot = computed<any>(() => (name) => {
            return !!useSlots()[name];
        });
            
        const onSuccess = (res?:any,uploadFile?:any) => {
            state.submitLoading = false
            
            console.log(res)
            emit('callback',{data:res.data,name:uploadFile.name, sourceInfo: uploadFile })
            return res
        }
        const upload = ref<UploadInstance>()
        const handleExceed:UploadProps['onExceed'] = (files) => {
            upload.value!.clearFiles()
            const file = files[0] as UploadRawFile
            file.uid = genFileId()
            upload.value!.handleStart(file)
        }
        const handleRemove = () =>{
        }
        const handleError = (err, file, fileListRef) =>{
            try {
                const errMsg = JSON.parse(err.message)?.msg
                ElMessage.warning(errMsg || '上传失败，请稍后重试')
            } catch (e) { console.log() }

            state.submitLoading = false
        }
        const passLimitSize = (file) => {
            return new Promise((resolve, reject) => {
                // 只检验初始状态的文件
                const isNewFile = file.status === 'ready'
                if (!isNewFile) {
                    return resolve({})
                }

                const fileMb = file.size / (1024 * 1024)
                if (fileMb >= prop.sizeLimitMB) {
                    ElMessageBox.confirm(`文件体积不可以大于${prop.sizeLimitMB}MB`)
                    reject()
                }

                resolve({})
            })
        }
        const handleBeforeUpload = (file) => {
            state.uploadData = {
                ...prop.data,
            }
            if (prop.randomKeys?.length > 0) {
                prop.randomKeys.forEach((k: string) => {
                    const randomCode = `${new Date().getTime()}_${Math.floor(Math.random() * 10000000000000)}`
                    console.log(randomCode)
                    state.uploadData[k] = randomCode
                })
            }
        }
        const handleProgress = (files, uploadFiles) => {
            state.submitLoading = true
        }
        const handleChange = (file, fileList) =>{
            passLimitSize(file).then(() => {
                
                const isExistIndex = state.fileList.findIndex(item => item.uid === file.uid)

                if (isExistIndex >= 0) {
                    state.fileList.splice(isExistIndex, 1, file)
                }
                else {
                    state.fileList.push(file);
                }

                emit('fileChange', file, fileList)
            })
        }
        onMounted(() =>{
            state.token = getToken()
        })
        return {
            ...toRefs(state),
            upload,
            handleExceed,
            handleRemove,
            onSuccess,
            hasSlot,
            handleError,
            handleChange,
            handleBeforeUpload,
            handleProgress,
        }

    }
})
</script>
<style lang="scss"  scoped>

.info-title{
    margin-bottom: 20px;
    .info-title-left{
        width: 4px;
        height: 18px;
        background: #0068FB;
        border-radius: 0px 0px 0px 0px;
        margin-right: 8px;
    }
    .info-title-right{
        font-size: 16px;
        font-family: PingFang SC-Medium, PingFang SC;
        font-weight: bold;
        color: rgba(0,0,0,0.8500);
    }
}

.drag-box {
    display: flex;
    align-items: center;
    flex-direction: column;
    width: 100%;
    margin: 0 auto;
    .title {
        font-size: 16px;
        color: #262449;
        text-align: center;
        span {
            color: #2a5bf4;
        }
    }
}
</style>