<template>
    <el-dialog :model-value="visible" :title="type == 'edit'?'编辑':'新增'"
     :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
     width="800px">
        <el-checkbox v-model="checkAll" :indeterminate="isIndeterminate" @change="handleCheckAllChange">全选</el-checkbox>
        <el-checkbox-group v-model="roleIds" @change="handleChecked">
            <el-checkbox v-for="(item,index) in roleList" :key="index" :label="item.roleId">
                {{item.roleName }}</el-checkbox>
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
    import { roles,updateRoles} from "@/views/system/user/service/api"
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
                roleList:[],
                checkAll:false,
                roleIds:[],
                submitLoading:false,
            })
            const submit = () =>{
                updateRoles({id:(pageData.formData as any).id,roleIds:state.roleIds.toString()}).then((res)=>{
                    ElMessage.success("保存成功！")
                    prop.close()
                }).catch(() =>{
                    
                })
            }
            const resetFields = ()=>{
                state.isIndeterminate = false
                state.roleIds = []
            }
            //获取该用户的角色
            const getUserRole = () =>{
                roles((pageData.formData as any).id).then((res) => {
                    state.roleList = res.data
                    res.data.forEach(element => {
                        if(element.checked){
                            state.roleIds.push(element.roleId)
                        } 
                    });
                })
            }
            const handleCheckAllChange =(val: boolean)=>{
                if( val ) {
                    state.roleIds = state.roleList.map(item=> item.roleId )
                }else {
                    state.roleIds = []
                }
                state.isIndeterminate = false
            }
            const handleChecked=(value:any[])=>{
                let checkedCount = value.length
                state.checkAll = checkedCount === state.roleList.length
                state.isIndeterminate = (checkedCount > 0) && checkedCount <  state.roleList.length
            }
            const handleClose = ()=>{
                prop.close()
            }
            
            onMounted(() => {
                getUserRole()
            })
            return {
                submit,
                pageData,
                getUserRole,
                handleCheckAllChange,
                handleChecked,
                handleClose,
                resetFields,
                ...toRefs(state)
            }

        }
    })
</script>