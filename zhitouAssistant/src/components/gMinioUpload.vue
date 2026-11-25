<template>
    <div>
        <div class="rowFlex">
            <el-upload class="" ref="upload"
                :headers="{ Authorization: token, 'x-token': token, processData: false,contentType : false}"
                 :multiple="multiple" :file-list="fileList" :show-file-list="false" :on-change="changeFile"
                :auto-upload="false" :accept="acceptType">
                <el-button type="primary" plain>选择文件</el-button>
            </el-upload>
            <el-button style="margin-left: 10px;" @click="handleUpload" type="primary" :loading="submitLoading">上传</el-button>
            <el-button plain @click="handleClear">清空</el-button>
        </div>
        <div class="rowFlex" style="margin-top:10px">
            <div style="max-width:200px;overflow: hidden;">文件名称：{{form.fileName}}</div>
            <div style="margin:0 20px">文件大小：{{fileSize}}</div>
            <div>上传进度：</div>
            <el-progress :text-inside="true" :stroke-width="16" :percentage="percent" style="width:200px" />
            <div v-if="percent && percent<100">上传状态：上传中<el-icon  class="is-loading" style="color:#0068fb;padding-left: 20px;"><Loading /></el-icon></div>
            <div v-if="percent == 100">上传状态：上传完成</div>
        </div>
        <div>{{ tip }}</div>
    </div>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs, ref, watch } from "vue"
import { getToken } from '@/utils/auth'
import request from '@/utils/request'
import { ElForm, ElMessage } from "element-plus"
import{partUpload,merge,chunk} from '@/api/com'
import axios from 'axios';
import SparkMD5 from 'spark-md5'
import { Loading } from "@element-plus/icons-vue";
import { verificationFormat} from "@/utils/index"
export default defineComponent({
    name: "gMinioUpload",
    components:{ Loading },
    props: {
        callback: {
            type: Function
        },
        btnName: {
            type: String,
            default: '点击上传'
        },
        limit: {
            type: Number,
            default: 1
        },
        multiple: {
            type: Boolean,
            default: false
        },
        form:{
            type:Object,
        },
        tip: {
            type: String,
            default: ''
        },
        acceptType:{
            type:String,
            default:''
        }
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible: true,
            submitLoading: false,
            token: '',
            fileList: [],
            form: {
                "contentType":'application/octet-stream',
                "fileMd5": "",
                "fileName": "",
                "fileSize": 0,
                "partSize": 0
            },
            fileSize:undefined,
            percent:0,           
            mergeParam:{
                id:undefined,
                uploaded:undefined
            },
            rules: {
                file: [
                    {
                        required: true,
                        message: "必填项不能为空",
                        trigger: "blur",
                    },
                ],
            },
            chunkSize:160000000,
            precent:0,
            urlList:[],
            uploadId:undefined,
            currentChunk:0,
            file:undefined
        })
        //获取上传的地址
        const getUrl = ()=>{
            partUpload(state.form).then((res) =>{
                state.urlList = res.data.uploadUrls
                state.mergeParam.id = res.data.id
                state.mergeParam.uploaded = res.data.uploaded
                if(state.urlList && state.urlList.length>0){
                    handler()
                }
                if (state.mergeParam.uploaded) {
                    state.submitLoading = false
                    emit('callback', state.mergeParam.id)
                    ElMessage.success('此文件已经上传过,无需重复上传')
                }
            }).catch(()=>{
                state.submitLoading = false
                ElMessage.error('获取上传地址出错')
            })
        }
        const changeFile = (file)=>{
            let result
            if(prop.acceptType != ''){               
                let acceptType = (','+prop.acceptType).split(',.')
                acceptType.shift()
                result = verificationFormat(file.name, acceptType)
            } else {
                result = true   
            }
            if(!result){
                return
            }
            state.fileList[0] = file
            state.form.fileName = file.name
            let maxFileSize = 0
            if(file.size<8250){
                maxFileSize = file.size/1024
                state.fileSize =  Number(maxFileSize.toFixed(2)) + 'KB'
            }else if(file.size<state.chunkSize && file.size>8250){
                maxFileSize =  file.size / (1024 * 1024)
                state.fileSize =  Number(maxFileSize.toFixed(2)) + 'M'
            }else{
                 maxFileSize = file.size / (1024 * 1024 * 1024)
                 state.fileSize =  Number(maxFileSize.toFixed(2)) + 'G'
            }
        }
        //请求合并文件
        const getMergeFile = ()=>{
            merge(state.mergeParam.id).then((res) =>{
                emit('callback',state.mergeParam.id)
                ElMessage.success('上传成功')
            })
        }
        const handler = () => {
            // 计算分片数
            const totalChunks = Math.ceil(state.file.size / state.chunkSize)
                const fileChunkList = createFileChunk(state.file.raw, state.chunkSize)
                // const chunkItem = fileChunkList.shift()
                const fetch = axios.create({})

                fetch.interceptors.request.use(config => {
                    console.log(config);
                    return config
                })
                fetch({
                    url: state.urlList[state.currentChunk],
                    data: fileChunkList[state.currentChunk].file,
                    headers: { "Content-Type": "application/octet-stream", token: state.token },
                    responseType: 'arraybuffer',
                    method: 'put',
                }).then(res => {
                    if (res.status === 200) {
                        state.currentChunk++
                        const readyUploadSize = state.currentChunk * state.chunkSize
                        const num = Number((readyUploadSize / state.file.size) * 100)
                        state.percent = parseInt(num as any)
                        if(state.percent>100){
                            state.percent = 100 
                        }
                        if (state.percent == 100) {
                            getMergeFile()
                            state.submitLoading = false
                        } else {
                            // 继续上传下一个分片
                            handler()
                        }
                    } else {
                        // 注意：这里没有针对失败做处理，请根据自己需求修改
                        console.log('上传失败：' + res.status + '，' + res.statusText)
                    }
                }, err => {
                    // 出现错误时的处理
                    console.log('分片上传失败，' + err)
                    // 重新添加到队列中
                    fileChunkList.push(fileChunkList[state.currentChunk])
                    // handler()
                })
            }
        const getFileMd5 = (file) =>{
            state.file = file
            state.submitLoading = true
            const blobSlice = File.prototype.slice || (File.prototype as any).mozSlice || (File.prototype as any).webkitSlice;
            const fileReader = new FileReader()
            state.form.partSize = state.chunkSize
            state.form.fileSize = file.size
            //当前的分片
            state.currentChunk = 0
            const spark = new SparkMD5.ArrayBuffer()
            const loadNext = () => {
                const start = state.currentChunk * state.chunkSize
                const end = ((start + state.chunkSize) >= file.size) ? file.size : start + state.chunkSize
                // 注意这里的 fileRaw
                fileReader.readAsArrayBuffer(blobSlice.call(file.raw, start, end))
            }
            loadNext()
            fileReader.onload = (e) =>{               
                spark.append(e.target.result)
                state.form.fileMd5 = spark.end()
                getUrl()
                // if(state.urlList && state.urlList.length>0){
                //     handler()
                // }
            }
            fileReader.onerror = function () {
                console.warn('读取Md5失败，文件读取错误')
            }
        }
        
        //创建分片
        const createFileChunk = (file, size = state.chunkSize) =>{
            const fileChunkList = []
            let count = 0
            while (count < file.size) {
                fileChunkList.push({
                    file: file.slice(count, count + size),
                })
                count += size
            }
            return fileChunkList
        }
        const handleClear = () =>{
            state.fileList = []
            state.form.fileName = undefined
            state.fileSize = undefined
            state.percent = 0
        }
        const handleUpload =() =>{          
            if (state.fileList.length === 0) {
                ElMessage.error('请先选择文件')
                return
            }
            const files = state.fileList[0]
            if(files.size<209715200){
                postUpload(files).then((res) => {
                    emit('callback',res.data)
                }).catch((e) => {
                    state.percent = 0
                })
            }else {
                getFileMd5(files)
            }
        }
        const postUpload = (files) => {
            let fetchForm = new FormData()
            fetchForm.append('file',files.raw)
            return request({
                url: `/file/files`,
                method: 'post',
                data:fetchForm,
                onUploadProgress:function(progressEvent){
                    const percentage:any= (progressEvent.loaded/progressEvent.total)*100
                    state.percent = parseInt(percentage)
                },
                
            })
        }
        const formRef = ref<InstanceType<typeof ElForm>>()
        onMounted(() => {
            state.token = getToken()
        })
        return {
            formRef,
            changeFile,
            handleClear,
            handleUpload,
            getFileMd5,
            ...toRefs(state)
        }

    }
})
</script>
<style lang="scss"  scoped>
.info-title {
    margin-bottom: 20px;

    .info-title-left {
        width: 4px;
        height: 18px;
        background: #0068FB;
        border-radius: 0px 0px 0px 0px;
        margin-right: 8px;
    }

    .info-title-right {
        font-size: 16px;
        font-family: PingFang SC-Medium, PingFang SC;
        font-weight: bold;
        color: rgba(0, 0, 0, 0.8500);
    }
}
</style>