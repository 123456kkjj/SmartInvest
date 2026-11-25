<template>
    <el-dialog :model-value="visible" title="审批权限"
     :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
     width="1000px">
        <div class="title">基本信息</div>
        <div class="base-info">
            <template v-for="(item, index) in pageData.tableData.TableHead.slice(0,5)" :key="index">
                <div class="box">
                    <div class="info">{{ item.label }}:&nbsp;{{ data[item.prop] }}</div>
                </div>
            </template>
            <div class="box">
            </div>
        </div>
        <div class="title">申请信息</div>
        <div class="apply-info">
            <div class="info">
                <!-- 原字段为applyAssistant 内容为'${id},${id}'的字符串 -->
                申请模型列表:&nbsp;{{ data.applyAssistantText }}
            </div>
            <div class="info">
                用户申请理由:&nbsp;{{ data.applyReason }}
            </div>
        </div>
        <template v-if="type == 'disagree'">
            <div class="title">
                <span class="red">*</span>拒绝理由:
            </div>
            <el-input type="textarea" placeholder="请输入拒绝理由" v-model="remark" ></el-input>
        </template>
        <div class="btn-area rowFlex">
            <el-button @click="submit('agree')" :disabled="submitLoading" type="primary" v-if="type == 'agree'">通过</el-button>
            <el-button @click="submit('disagree')" :disabled="submitLoading" type="danger" class="dangerBtn" v-else>拒绝</el-button>
            <el-button @click="handleClose">取消</el-button>
        </div>
    </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/pageService"
import { auditUser } from "../service/api"
import { defineComponent, onMounted, reactive, toRefs } from "vue"
import { ElMessageSuccess } from "@/utils/index"
import { ElMessage } from "element-plus"
    export default defineComponent({
        name: "user",
        props: {
            type: {
                type: String,
            },
            id:{
                type:Number
            },
            close:{
                type:Function
            },
            getList:{
                type:Function
            },
            data: {
                type: Object
            }
        },
        setup(prop, { emit }) {
            const state = reactive({
                visible:true,
                remark: '',
                submitLoading:false,
            })
            const submit = (type) =>{
                state.submitLoading = true
                let auditStatus = null
                if(type == 'agree'){
                    auditStatus = 1
                }else{
                    if(!state.remark){
                        ElMessage.error('请输入拒绝理由')
                        return
                    }
                    auditStatus = 2
                }
                auditUser({id: prop.id, auditStatus: auditStatus, remark: state.remark}).then((res) => {
                    prop.getList()
                    ElMessageSuccess()
                    handleClose()
                }).finally(() => {
                    state.submitLoading = false
                })
            }
            const handleClose = ()=>{
                prop.close()
            }
            return {
                submit,
                pageData,
                handleClose,
                ...toRefs(state)
            }

        }
    })
</script>
<style lang="scss" scoped >
:deep(.el-textarea__inner){
    height: 100px;
}
.btn-area{
    width: 100%;
    margin-top: 10px;
    justify-content: center;
}
.dangerBtn{
    background-color: #f56c6c;
    color: white;
}
.title{
    font-size: 16px;
    color: black;
    margin-top: 20px;
}
.title:first-child{
    margin-top: 0;
}
.red{
    color: red;
}
.info{
    margin-bottom: 10px;
}
.base-info{
    display: flex;
    flex-flow: row wrap;
}
.box{
    flex: 33.3%;
    flex-flow: row wrap;
}
.black{
    color: black;
    margin-bottom: 10px;
}
</style>