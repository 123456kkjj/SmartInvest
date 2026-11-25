<template>
    <el-dialog :model-value="visible" title="知识库设置" width="1000px"
        :before-close="handleClose" :close-on-click-modal="false" >
        <el-tabs v-model="activeName" class="demo-tabs">
            <el-tab-pane label="设置默认知识库" :name="1"></el-tab-pane>
            <el-tab-pane label="导入知识库" :name="2"></el-tab-pane>
        </el-tabs>
        <div class="g-text-center mt10 common" style="margin-bottom: 10px;" v-if="activeName == 1">
            默认知识库：
            <el-checkbox v-for="(item, index) in librartList" v-model="item.selected" :key="index" :label="item.library" />
        </div>
        <div class="box rowFlex" style="align-items: baseline;" v-else>
            <div class="g-text-center rowFlex common w50" style="align-items: baseline; flex-wrap: wrap;" v-loading.fullscreen.lock="loading">
                <el-upload v-model:file-list="fileList" ref="uploadRef"
                    :on-change="changeFile" :limit="99999"
                    :auto-upload="false" :accept="acceptType">
                    <el-button type="primary" style="margin-top: 10px">点击上传</el-button>
                    <!-- <el-button type="primary" style="margin-left: 10px; margin-top: 10px" @click.stop="uploadFile">上传文件</el-button> -->
                </el-upload>
                <div class="common">
                    <el-checkbox v-model="clearData" label="清空旧数据" />
                </div>
                <div class="common">
                    只允许上传xlsx, xls类型文件, 点击<span class="template" @click="getTemplate">这里</span>获取模板
                </div>
            </div>
            <template v-if="errorText && errorText.length > 0">
                <div class="w50" style="max-height: 200px; overflow-y: scroll; padding-bottom: 5px;">
                    <span style="color: red;">上传失败</span><br />
                    <span v-for="(item, index) in errorText" :key="index" style="line-height: 25px;">
                        {{ item }}<br/>
                    </span>
                </div>
            </template>
        </div>
        
        <div class="g-text-center" style="width: 100%">
            <el-button type="primary" @click="submit" :loading="loading">
                保存
            </el-button>
            <el-button @click="handleClose"> 取消 </el-button>
        </div>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, ref, toRefs } from "vue"
import { getUploadTemplate, getDefaultDatabase, updateDefaultDatabase, uploadDatabase } from "../service/api"
import { downloadFile, verificationFormat, ElNotificationError } from "@/utils/index"
import { ElMessage} from "element-plus"
import { ElMessageSuccess } from "@/utils";
export default defineComponent({
    name: "user",
    props: {
        id: {
            type: Number
        },
        close:{
            type:Function
        },
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible:true,
            activeName: 1,
            fileList: [],
            errorText: [],
            acceptType: ".xlsx,.xls",
            librartList: [],
            loading: false,
            clearData: false,
        })
        const uploadRef = ref()
        const getTemplate = () => {
            state.loading = true
            getUploadTemplate().then((res) => {
                downloadFile(res)
                state.loading = false
            }).catch(() => {
                ElMessage.error('下载失败')
                state.loading = false
            })
        }
        const handleClose = ()=>{
            state.visible = false
            prop.close(300)
        }
        const changeFile = (file) => {
            let acceptType = (','+state.acceptType).split(',.')
            acceptType.shift()
            let result = verificationFormat(file.name, acceptType)
            result ? null : uploadRef.value.handleRemove(file)
            return result
        }
        const getConfig = () => {
            getDefaultDatabase(prop.id).then((res) => {
                state.librartList = res.data
            })

        }
        const submit = () => {
            if(state.activeName == 1){
                updateConfig()
            }else{
                uploadFile()
            }
        }
        const updateConfig = () => {
            const hasCheck = state.librartList.some(item => item.selected === true)
            if (!hasCheck) {
                ElMessage.warning('请至少选择一个知识库')
                return
            }

            state.loading = true
            updateDefaultDatabase({
                modelId: prop.id,
                libraries: state.librartList
            }).then(() => {
                ElMessageSuccess()
                //handleClose()
            }).finally(() => {
                state.loading = false
            })
        }
        const uploadFile = () => {
            if(!state.fileList.length){
                ElMessage.info('请上传文件')
                return
            }
            let fetchForm = new FormData()
            fetchForm.append('file',state.fileList[state.fileList.length - 1].raw);
            fetchForm.append('clearData',String(state.clearData))
            state.loading = true
            uploadDatabase(fetchForm, prop.id).then((res) => {
                if(res.data.error.length > 0){
                    res.data.error.forEach((e, index) => {
                        const message = e.errorFields.map((item) =>{
                            return `位置: 第 ${e.row} 行， 第 ${item.cellIndex+1} 列  字段名:${item.column}  错误原因:${item.errorMessage}`})
                        state.errorText.push(message)
                    })         
                    ElNotificationError(state.errorText)
                } else {
                    ElMessage.success('上传成功')
                    getConfig()
                }
            }).finally(() => {
                state.loading = false
            })
        }
        onMounted(() => {
            getConfig()
        })
        return {
            submit,
            uploadRef,
            uploadFile,
            handleClose,
            getTemplate,
            changeFile,
            ...toRefs(state)
        }

    }
})
</script>
<style lang="scss" scoped>
.common{
    text-align: left;
    width: 100%;
}
.template{
    color: blue;
    cursor: pointer;
}
.mt10{
    margin-top: 10px;
}
.el-upload-list__item-info{
    margin-left: 0;
    margin-top: 10px;
}
.w50{
    width: 50%;
}
</style>