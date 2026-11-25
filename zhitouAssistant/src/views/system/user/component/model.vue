<template>
    <el-dialog :model-value="visible" :title="type == 'edit'?'编辑':'角色'"
     :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
     width="800px">
        <el-checkbox v-model="checkAll" :indeterminate="isIndeterminate" @change="handleCheckAllChange">全选</el-checkbox>
        <el-checkbox-group v-model="modelIds" @change="handleChecked">
            <el-checkbox v-for="(item, index) in modelList" :key="index" :label="item.id" :disabled="item.defaultKey">
                {{item.modelName }}</el-checkbox>
        </el-checkbox-group>
        <div class="text-center" style="margin-top:50px">
            <el-button type="primary" :loading="submitLoading" @click="submit">
                保存
            </el-button>
            <el-button @click="resetFields">
                重置
            </el-button>
          </div>
    </el-dialog>
</template>
<script lang="ts">
    import pageData from "@/views/system/user/service/pageService"
    import { defineComponent, onMounted, reactive, toRefs } from "vue"
    import { getUserModels, updateUsreModels } from "@/views/system/user/service/api"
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
                isIndeterminate:true,
                modelList:[],
                checkAll:false,
                modelIds:[],
                submitLoading:false,
            })
            const submit = () =>{
                updateUsreModels({userId:(pageData.formData as any).id,modelIds:state.modelIds}).then((res)=>{
                    ElMessage.success("保存成功！")
                    prop.close()
                }).catch(() =>{
                    
                })
            }
            const resetFields = ()=>{
                state.isIndeterminate = false
                state.modelIds = []
            }
            const getRole = () =>{
                getUserModels((pageData.formData as any).id).then((res) => {
                    state.modelList = res.data
                    res.data.forEach(element => {
                        if(element.selectKey){
                            state.modelIds.push(element.id)
                        } 
                    });
                })
            }
            const handleCheckAllChange =(val: boolean)=>{
                if( val ) {
                    state.modelIds = state.modelList.map(item=> item.id )
                }else {
                    state.modelIds = []
                }
                state.isIndeterminate = false
            }
            const handleChecked=(value:any[])=>{
                let checkedCount = value.length
                state.checkAll = checkedCount === state.modelList.length
                state.isIndeterminate = (checkedCount > 0) && checkedCount <  state.modelList.length
            }
            const handleClose = ()=>{
                prop.close()
            }
            onMounted(() => {
                getRole()
            })
            return {
                submit,
                pageData,
                getRole,
                handleCheckAllChange,
                handleChecked,
                handleClose,
                resetFields,
                ...toRefs(state)
            }

        }
    })
</script>