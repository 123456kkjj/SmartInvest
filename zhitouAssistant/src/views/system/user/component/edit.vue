<template>
    <el-dialog :model-value="visible" :title="type == 'edit'?'编辑':'新增'"
    :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
        width="800px">
        <g-simple-form :form="type == 'edit'?pageData.formEdit:pageData.formAdd" :inline="true" label-width="120px"
            :data="pageData.formData"
            :view="false"
            :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="close" :submitLoading="btnLoading"
             />
    </el-dialog>
</template>
<script lang="ts">
    import pageData from "@/views/system/user/service/pageService"
    import { defineComponent, reactive, toRefs } from "vue"
    import { postEdit,postAdd } from "@/views/system/user/service/api"
    import { ElMessage } from "element-plus";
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
            const submit = (formData) =>{
                state.btnLoading = true
                let reqObj = formData.id?postEdit:postAdd
                reqObj(formData).then((res)=>{
                    ElMessage.success("保存成功！")
                    prop.getList()
                    state.btnLoading = false
                    prop.close()
                }).catch(() =>{
                    state.btnLoading = false
                })
            }
            const handleClose = (done: () => void)=>{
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