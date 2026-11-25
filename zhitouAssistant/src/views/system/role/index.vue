<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <template #list-action>
                <el-button type="primary" @click="handleComponent('add', {})">
                    新建
                </el-button>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" align="center" header-align="center" width="60" />
                <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
                <!-- <el-table-column  label="状态" align="center"> 
                    <template #default="{row}">
                        <el-switch :active-value="0" :inactive-value="1" v-model="row.status" @change="toggleRowStatus(row)" />
                    </template>
                </el-table-column> -->
                <el-table-column fixed="right" align="left" label="操作"  width="240" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-button type="primary" :disabled="row.roleType === 0" text title="编辑" @click="handleComponent('edit', row)">编辑</el-button>
                        <el-button type="primary" :disabled="row.roleType === 0" text title="模型权限" @click="handleComponent('modelEdit', row)">模型权限</el-button>
                        <el-button type="primary" text title="菜单权限" @click="handleComponent('menu', row)">菜单权限</el-button>
                        <el-button type="primary" :disabled="row.roleType === 0" text title="删除" @click="handleComponent('del', row)">删除</el-button>
                    </template>
                </el-table-column>

            </g-table>
            <template #list-footer>
                <pager v-model:current-page="pageData.query.pageNo" v-model:page-size="pageData.query.pageSize"
                    :total="pageData.tableData.total" @getList="getList"> </pager>
            </template>
        </list>
    </page>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted } from "vue"
import { botListAll, modelListAll, roleAppAuth, roleDel, roleList, roleSaveAppAuth, updateStatus, wdConfigList } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElLoading, ElMessageBox } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    
    name: "role",
    setup() {
        const getList = () => {
            const data = {
                ...pageData.query,
            }
            roleList(data).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                
            })
        }
        const toggleRowStatus = (row: any) => {
            ElMessageBox.confirm(`确定更改【角色：${row.name}】状态吗`, "提示").then(() => {
                updateStatus(row.id, row.status).then((res) => {
                    ElMessageSuccess()
                })
            }).catch(() => {
                row.status = row.status == 0 ? 1 : 0
            })
        }
        const getBotList = async () => {
            let list = []
            await botListAll().then((res) => {
                list = res?.data?.map(item => {
                    item.label = item.modelName
                    item.value = item.id
                    return item
                })
            })
            return list
        }
        const getModelList = async () => {
            let list = []
            await modelListAll().then((res) => {
                list = res?.data?.map(item => {
                    item.label = item.modelName
                    item.value = item.id
                    return item
                })
            })
            return list
        }
        const getWdAppList = async () => {
            let list = []
            await wdConfigList().then((res) => {
                list = res?.data?.filter(item => item.showKey === true)?.map(item => {
                    item.label = item.appName
                    item.value = item.id
                    return item
                })
            })
            return list
        }
        const getRoleAppAuth = async (roleId) => {
            let data = {}
            await roleAppAuth(roleId).then((res) => {
                data = res?.data
            })
            return data
        }
        const setOptions = async () => {
            const modelList = await getModelList() // 助手
            const botList = await getBotList() // 模型
            const wuAppList = await getWdAppList() // 悟道应用

            const modelIndex = pageData.modelForm.findIndex(item => item.prop === 'assistantIds') // 助手
            const botIndex = pageData.modelForm.findIndex(item => item.prop === 'botIds') // 模型
            const wdIndex = pageData.modelForm.findIndex(item => item.prop === 'wdIds') // 悟道应用

            pageData.modelForm[modelIndex].options = modelList
            pageData.modelForm[botIndex].options = botList
            pageData.modelForm[wdIndex].options = wuAppList
        }
        const handleComponent = async (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    roleDel(row.id).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })
                })
            } else if (type === 'modelEdit') {
                const loadingInstance = ElLoading.service({
                    lock: true,
                    text: '数据加载中',
                    background: 'rgba(0, 0, 0, 0.7)',
                })
                
                // 获取选项
                await setOptions()
                // 获取角色应用权限
                const roleAuth = await getRoleAppAuth(row.id)
                loadingInstance.close()

                modal({
                    labelWidth: '100px',
                    width: 1000,
                    data: roleAuth,
                    form: pageData.modelForm,
                    submit: (data) => {
                        roleSaveAppAuth(data).then(() => {
                            ElMessageSuccess()
                        })
                    },
                    component: () => import('@/views/components/commonForm.vue'),
                })
            } else {
                pageData.formData = row
                let components

                if(type == 'edit' || type == 'add'){
                    components = () => import('./component/edit.vue')
                }
                if(type == 'menu'){
                    components = () => import('./component/menu.vue')
                }
                modal({
                    type:type,
                    getList: getList,
                    component: components,
                    roleId: row.id,
                    roleInfo: row,
                })
            }
        }
        onMounted(() => {
            store.dispatch("dict/getDict", ['data_source', 'role_status', 'role_type']);
            getList()
        })
        return {
            pageData,
            getList,
            handleComponent,
            close,
            toggleRowStatus,
        }
    }
})
</script>
<style lang="scss"  >
</style>
