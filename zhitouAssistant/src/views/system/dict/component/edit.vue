<template>
    <el-dialog :model-value="visible" :title="type == 'edit'?'编辑':'新增'"
     :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
     width="800px">
        <g-simple-form :form="pageData.form" :inline="true" label-width="120px"
            :data="pageData.formData"
            :view="false"
            :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="close"
             />
    </el-dialog>
</template>
<script lang="ts">
    import pageData from "@/views/system/dict/service/pageService"
    import { defineComponent, reactive, toRefs } from "vue"
    import { postEdit,postAdd } from "@/views/system/dict/service/api"
    import { ElForm, ElMessage } from "element-plus";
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
                visible:true
            })
            const submit = (formData) =>{
                if(prop.type == 'copy'){
                    delete formData.id
                }
                let reqObj = formData.id?postEdit:postAdd
                reqObj(formData).then((res)=>{
                    ElMessage.success("保存成功！")
                    prop.getList()
                    prop.close()
                }).catch(() =>{
                    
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
                ...toRefs(state)
            }

        }
    })
</script>