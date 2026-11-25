<template>
    <el-dialog :model-value="visible" title="申请审批"
     :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
     width="1000px">
        <div class="title">基本信息</div>
        <div class="base-info">
            <div class="box">
                <div class="info">申请人：&nbsp;{{ getUsername }}</div>
            </div>
        </div>
        <template v-if="['disagreeMore'].includes(type)">
            <div class="title">
                <span class="red">*</span>拒绝理由:
            </div>
            <el-input type="textarea" placeholder="请输入拒绝理由" v-model="remark" ></el-input>
        </template>
        <div class="btn-area rowFlex g-m-t-30">
            <el-button @click="submit('agreeMore')" :disabled="submitLoading" type="primary" v-if="type == 'agreeMore'">通过</el-button>
            <el-button @click="submit('disagreeMore')" :disabled="submitLoading" type="danger" class="dangerBtn" v-else>拒绝</el-button>
            <el-button @click="handleClose">取消</el-button>
        </div>
    </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/pageService"
import { batchAudit } from "../service/api"
import { computed, defineComponent, onMounted, reactive, toRefs } from "vue"
import { ElMessageSuccess } from "@/utils/index"
import { ElMessage } from "element-plus"
    export default defineComponent({
        name: "user",
        props: {
            type: {
                type: String,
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
            const getUsername = computed(() => {
                return prop.data?.map(item => item.username)?.join('，')
            })
            const submit = (type) =>{
                let auditStatus = null
                if(type == 'agreeMore'){
                    auditStatus = 1
                }else if (type == 'disagreeMore'){
                    if(!state.remark){
                        ElMessage.error('请输入拒绝理由')
                        return
                    }
                    auditStatus = 2
                }

                state.submitLoading = true
                const data = {
                    idList: prop.data?.map(item => item.id),
                    auditStatus: auditStatus,
                    remark: state.remark,
                }
                batchAudit(data).then((res) => {
                    prop.getList()
                    ElMessageSuccess()
                    handleClose()
                }).finally(() => {
                    state.submitLoading = false
                })
            }
            const handleClose = ()=>{
                state.visible = false
                prop.close(300)
            }
            return {
                submit,
                pageData,
                handleClose,
                getUsername,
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