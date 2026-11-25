<template>
    <el-dialog :model-value="visible" :title="'导入设备'" :before-close="handleClose" :draggable="true"
        :close-on-click-modal="false" width="1200px"
        style="position: relative">
        <div class="rowFlex" style="justify-content: center; margin-bottom: 60px;">
            <!-- limit设置为null 代表无限制次数上传 -->
            <g-btn-upload btnName="导入" class="device-upload columnFlex uploadBox" acceptType='.xlsx' style="margin: 0 10px; width: fit-content;" @callback="callback" 
            :removeCallback="removeCallback" :errorCallback="errorCallback" :action="uploadUrl" :limit="null">
                <template #uploadTip>
                    <div class="el-upload__tip">
                    导入说明：请参考模板文件，文件中带&nbsp;<span style="color: red">*</span>&nbsp;号的列为必填列
                    </div>
                </template>
            </g-btn-upload>
        </div>
        <template v-if="errorText && errorText.length > 0">
            <div style="max-height: 200px; overflow-y: scroll; padding-bottom: 5px;">
                <span style="color: red;">上传失败</span><br />
                <span v-for="(item, index) in errorText" :key="index" style="line-height: 25px;">
                    {{ item }}<br/>
                </span>
            </div>
        </template>
        <template v-if="successText">
            <div style="color: green; width: 100%; text-align: center;">{{successText}}</div>
        </template>
    </el-dialog>
</template>
<script lang="ts">
import { computed, defineComponent, reactive, toRefs } from 'vue'
import { ElNotificationError } from "@/utils/index"
import { ElMessage } from 'element-plus'
export default defineComponent({
    props: {
        getList: {
            type: Function
        },
        modelId: {
            type: Number 
        },
        close: {
            type: Function,
        },
    },
    setup(prop) {
        const state = reactive({
            visible: true,
            errorText: null,
            successText: null,
        })
        const uploadUrl = computed(() => {
            return process.env.VUE_APP_APIHOST + `/chat/library/${prop.modelId}/dataImport`
        })
        const handleClose = () => {
            prop.getList()
            prop.close()
        }
        const callback = (file) =>{
            state.errorText = []
            state.successText = null
            const data = file.data       
            if(data.error.length > 0){
                data.error.forEach((e, index) => {
                    const message = e.errorFields.map((item) =>{
                        return `位置: 第 ${e.row} 行， 第 ${item.cellIndex+1} 列  字段名:${item.column}  错误原因:${item.errorMessage}`})
                    state.errorText.push(message)
                })         
                ElNotificationError(state.errorText)
            } else {
                state.successText = '上传成功'
                ElMessage.success('上传成功')
                prop.getList()
            }
        }
        const errorCallback = (e) => {
            if(e.message){
                state.errorText = []
                state.errorText.push(JSON.parse(e.message).message)
            }
        }
        const removeCallback = () => {
            state.errorText = null
            state.successText = null
        }
        return {
            callback,
            errorCallback,
            removeCallback,
            handleClose,
            ...toRefs(state),
            uploadUrl,
        }
    },
})
</script>
<style lang="scss" scoped>
.uploadBox{
    align-items: center;
}
::v-deep(.device-upload .el-upload-list){
    position: relative;
}
</style>
