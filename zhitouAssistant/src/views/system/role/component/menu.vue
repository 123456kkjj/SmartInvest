<template>
    <el-dialog :model-value="visible" :title="'菜单权限'" :before-close="handleClose" 
    :draggable="true" :close-on-click-modal="false" width="800px">
        <el-form :model="formData">
            <el-form-item label="角色名称：">{{ roleInfo?.name }}</el-form-item>
            <el-form-item label="角色编码：">{{ roleInfo?.code }}</el-form-item>
            <el-form-item label="菜单权限：">
                <el-tree :data="getTreeData" node-key="id" ref="menuTreeRef"
                    show-checkbox
                    :props="{
                        children: 'children',
                        label: 'name',
                        value: 'id',
                        disabled: 'disabled'
                    }"
                />
            </el-form-item>
        </el-form>
        <div class="text-center" style="margin-top:50px">
            <el-button type="primary" :disabled="roleInfo.roleType === 0" :loading="submitLoading" @click="submit">
                保存
            </el-button>
            <el-button @click="handleClose">
                取消
            </el-button>
          </div>
    </el-dialog>
</template>
<script lang="ts">
import store from '@/store'
import pageData from "../service/pageService"
import { defineComponent, onMounted, reactive, toRefs, ref, onBeforeMount, computed, watch, nextTick } from "vue"
import { assignRoleMenu, roleDetail, roleMenu } from "../service/api"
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
        roleId: {
            type:Number
        },
        roleInfo: {
            type: Object
        }
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible: true,
            submitLoading: false,
            selectedMenu: [],
            formData: {
                roleId: undefined,
                menuIds: [],
            }
        })
        const menuTreeRef = ref()
        watch(() => store.getters.menuTreeData, (newVal) => {
            nextTick(() => {
                getMenu()
            })
        })

        const getTreeData = computed(() => {
            const t = store.getters.menuTreeData ? JSON.parse(JSON.stringify(store.getters.menuTreeData)) : []
            const isAdminRole = prop.roleInfo.roleType === 0
            if (isAdminRole) {
                return transTreeToDisabled(t)
            }
            else {
                return t
            }
        })
        const transTreeToDisabled = (data) => {
            return data.map(item => {
                if (item.children && item.children.length) {
                    item.children = transTreeToDisabled(item.children)
                }
                item.disabled = true
                return item
            })
        }
        const submit = () =>{
            state.submitLoading = true
            state.formData.menuIds = [...menuTreeRef.value.getCheckedKeys(false), ...menuTreeRef.value.getHalfCheckedKeys()]
            
            assignRoleMenu(state.formData).then((res)=>{
                ElMessage.success("保存成功！")
                prop.getList && prop.getList()
                handleClose()
            }).finally(() =>{
                state.submitLoading = false
            })
        }
        const getMenu = async () =>{
            // 获取角色绑定的菜单id
            await roleMenu(prop.roleId).then((res) => {
                menuTreeRef.value?.setCheckedNodes([])
                res.data.forEach((item) => {
                    menuTreeRef.value.setChecked(item, true, false)
                })
            })
        }
        const handleClose = ()=>{
            state.visible = false
            prop.close(300)
        }
        onBeforeMount(async () => {
            state.formData.roleId = prop.roleId
            await store.dispatch("dict/getMenus")
        })
        onMounted(async () => {
            getMenu()
        })
        return {
            store,
            submit,
            pageData,
            getMenu,
            menuTreeRef,
            handleClose,
            getTreeData,
            ...toRefs(state)
        }

    }
})
</script>