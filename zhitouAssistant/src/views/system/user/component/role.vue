<template>
    <el-dialog :model-value="visible" title="分配角色"
    :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
        width="800px">
        <g-simple-form :form="pageData.formEdit" :inline="true" label-width="120px"
            v-model:data="pageData.formData"
            :view="false"
            :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose" :submitLoading="btnLoading"
             />
    </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/rolePageService"
import { defineComponent, onBeforeMount, onMounted, reactive, toRefs } from "vue"
import { userRoleList, updateUserRole, roleList } from "../service/api"
import { ElMessage } from "element-plus";
import store from '@/store';
export default defineComponent({
    name: "user",
    props: {
        type: {
            type: String
        },
        close:{
            type:Function
        },
        getList:{
            type:Function
        },
        userId:{
            type: Number || String,
        },
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible:true,
            btnLoading: false,
            roleList: [],
        })
        const submit = (formData) =>{
            state.btnLoading = true
            updateUserRole(formData).then((res)=>{
                ElMessage.success("保存成功！")
                prop.getList()
                state.btnLoading = false
                prop.close()
            }).catch(() =>{
                state.btnLoading = false
            })
        }
        const getRoleList = () =>{
            const data = {
                status: 0 // 启用状态，0：启用，1：禁用
            }
            roleList(data).then((res)=>{
                const index = pageData.formEdit.findIndex(item => item.prop === 'roleIds')
                pageData.formEdit[index].options = res.data.map(item => {
                    item.label = item.name
                    item.value = item.id
                    return item
                })
            })
        }
        const handleClose = (done: () => void)=>{
            state.visible = false
            prop.close(300)
        }
        const getUserRoles = () => {
            userRoleList(prop.userId).then(res => {
                pageData.formData.roleIds = res.data.map(item => item.id)
            })
        }

        onBeforeMount(()=>{
            pageData.formData.userId = prop.userId
            getRoleList()
            getUserRoles()
        })
        return {
            submit,
            pageData,
            handleClose,
            ...toRefs(state)
        }

    }
    })
</script>