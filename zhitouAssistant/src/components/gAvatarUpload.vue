<template>
    <el-upload
        class="avatar-uploader"
        :headers="{Authorization: token, 'x-token': token,}" 
        :action="action"
        :show-file-list="false"
        :on-success="onSuccess"
        :before-upload="beforeUpload"
        :accept="acceptType"
        :file-list="fileList"
        v-bind="$attrs"
    >
        <div class="box">
            <img v-if="imageUrl" :src="imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </div>
        <template #tip>
            <div class="el-upload__tip">
                {{tip }}
            </div>
        </template>
    </el-upload>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs,ref, computed, watch } from "vue"
import { ElMessageSuccess, verificationFormat} from "@/utils/index"
import { getToken } from '@/utils/auth'
import { ElForm, ElMessage } from "element-plus"
import { Plus } from '@element-plus/icons-vue'
    export default defineComponent({
        name: "",
        components:{
            Plus
        },
        props: {
          callback:{
            type:Function
          },
          acceptType:{
            type:String,
            default:'.png,.jpg'
          },
          tip:{
            type:String,
            default:''
          },
          url: {
            type:String,
            default:''
          },
          action: {
            type: String,
            default: process.env.VUE_APP_APIHOST + '/manage/sys/files'
          }
        },
        setup(prop, { emit }) {
            const state = reactive({
                visible:true,
                submitLoading:false,
                dialogVisible:false,
                token:'',
                fileList:[],
                imageUrl: prop.url,
                dialogImageUrl:'',
                fileInfo:{},
                rules: {
                    file: [
                        {
                            required: true,
                            message: "必填项不能为空",
                            trigger: "blur",
                        },
                    ],
                }
            })
            watch(() => prop.url, (newVal, oldVal) => {
                const diff = newVal !== oldVal
                if (diff) {
                    state.imageUrl = prop.url
                }
            })

            const beforeUpload = (file) => {
                handleRemove()
                state.fileList = [file]
            }
            const formRef = ref<InstanceType<typeof ElForm>>()
            const onSuccess = (res?:any,uploadFile?:any) => {
                state.fileInfo = res.data
                state.imageUrl = res.data.fileUrl
                ElMessageSuccess()
                emit('callback',{
                    fileInfo: res.data,
                })
                emit('update:url', res.data.fileUrl)
                return res
            };
            const handleRemove = () =>{
                state.fileInfo = null
            }
            onMounted(() =>{
                state.token = getToken()
            })
            return {
                formRef,
                beforeUpload,
                handleRemove,
                onSuccess,
                ...toRefs(state)
            }

        }
    })
</script>
<style lang="scss" scoped >
.avatar-uploader {
    .box {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 178px;
        height: 178px;
        border: 1px dashed var(--el-border-color);
    }
    .avatar {
        display: block;
        max-width: 100%;
        max-height: 100%;
        object-fit: contain;
    }

    .el-upload {
        // border: 1px dashed var(--el-border-color);
        border-radius: 6px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: var(--el-transition-duration-fast);
    }

    .el-upload:hover {
        border-color: var(--el-color-primary);
    }
}

.el-icon.avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    text-align: center;
}
</style>