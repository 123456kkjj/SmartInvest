<!--
 * @Author: xqy xieqiaoyuan@grgbanking.com
 * @Date: 2024-11-13 13:53:54
 * @LastEditors: xqy xieqiaoyuan@grgbanking.com
 * @LastEditTime: 2024-11-13 15:06:11
 * @FilePath: \civil-assistance\src\views\system\role\component\edit.vue
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
-->
<template>
    <el-dialog :model-value="visible" :title="type == 'edit'?'编辑':'新增'"
    :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
        width="800px">
        <g-simple-form :form="isAdminRole ? pageData.formEditAdmin : pageData.formEdit" :inline="true" label-width="150px"
            v-model:data="pageData.formData"
            :view="false"
            :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose" :submitLoading="btnLoading"
             />
    </el-dialog>
</template>
<script lang="ts">
import pageData from "@/views/system/role/service/pageService"
import { computed, defineComponent, reactive, toRefs } from "vue"
import { editRole,addRole } from "../service/api"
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
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible:true,
            btnLoading: false
        })
        const isAdminRole = computed(() => {
            console.log(store.getters.roles)
            const isAdmin = store.getters.roles.includes('admin_role')
            return isAdmin
        })

        const submit = (formData) =>{
            state.btnLoading = true
            const reqObj = formData.id?editRole:addRole
            const data = formData.id ? formData : {
                ...formData,
                status: 0,
            }
            reqObj(data).then((res)=>{
                ElMessage.success("保存成功！")
                prop.getList()
                state.btnLoading = false
                prop.close()
            }).catch(() =>{
                state.btnLoading = false
            })
        }
        const handleClose = (done: () => void)=>{
            state.visible = false
            prop.close(300)
        }
        return {
            submit,
            pageData,
            handleClose,
            ...toRefs(state),
            isAdminRole,
        }

    }
})
</script>