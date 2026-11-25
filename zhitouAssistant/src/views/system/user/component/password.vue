<template>
    <el-dialog :model-value="visible" title="修改密码"
     :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
     width="800px">
        <g-simple-form :form="pageData.formPassword" :inline="true"  label-width="120px"
            :data="pageData.formData"
            :view="false"
            :rules-ref="pageData.rulesPw" :submit="submit" @onCancel="close"
             />
    </el-dialog>
</template>
<script lang="ts">
    import pageData from "@/views/system/user/service/pageService"
    import { defineComponent, onMounted, reactive, toRefs } from "vue"
    import { getUserPassword, resetUserPassword } from '../service/api'
    import { editPw,postAdd } from "@/views/system/user/service/api"
    import { ElForm, ElMessage } from "element-plus";
    import { ElMessageSuccess, ElMessageCancel,ElNotificationError } from "@/utils/index"
    export default defineComponent({
        name: "user",
        props: {
            type: {
                type: String
            },
            close:{
                type:Function
            },
        },
        setup(prop, { emit }) {
            const state = reactive({
                visible:true
            })
            const getCurrentUserPassword = () => {
                getUserPassword(pageData.formData).then(res => {
                    pageData.formData['currentPwd'] = res.data
                })
            }
            const submit = (formData) =>{

                resetUserPassword({password:formData.password,id:formData.id}).then((res)=>{
                    ElMessage.success("操作成功！")
                    prop.close()
                }).catch(() =>{
                    ElNotificationError('操作失败！')
                })
            }
            const handleClose = ()=>{
                prop.close()
            }
            onMounted(()=>{
                getCurrentUserPassword()
            })
            return {
                submit,
                handleClose,
                pageData,
                ...toRefs(state)
            }

        }
    })
</script>