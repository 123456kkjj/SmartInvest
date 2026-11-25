<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <template #list-action>
                <!-- v-has="'user:add'" -->
                <el-button @click="handleComponent('export', {})">导出</el-button>
                <el-button type="primary" @click="handleComponent('add', {})">新建</el-button>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" align="center" header-align="center" width="60" />
                <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
                <el-table-column fixed="right" align="left" label="操作"  width="220" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-button  type="primary" text title="编辑" @click="handleComponent('edit', row)" :disabled="row.username === 'admin'">编辑</el-button>
                        <!-- <el-icon @click="checkPwd(row)"><View /></el-icon> -->
                        <!-- <el-button  type="primary" text title="模型" @click="handleComponent('model', row)">模型</el-button> -->
                        <el-button  type="primary" text title="角色" @click="handleComponent('role', row)" :disabled="row.username === 'admin'">分配角色</el-button>
                        <el-button type="primary" text title="密码" @click="handleComponent('password', row)">密码</el-button>
                        <el-button type="primary" text title="删除" @click="handleComponent('del', row)" :disabled="row.username === 'admin'">删除</el-button>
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
import { page, deleteSimple, exportUsers } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox } from "element-plus"
import { ElMessageSuccess, ElMessageCancel, downloadFile } from "@/utils/index"
import { View } from '@element-plus/icons-vue'
export default defineComponent({
    
    name: "user",
    setup() {
        const getList = () => {
            const data = {
                ...pageData.query,
                status: 0
            }
            page(data).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                
            })
        }
        const checkPwd = (data) => {
            console.log('check',data);
            
        }
        const handleComponent = (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    const data = {
                        id: row.id
                    }
                    deleteSimple(data).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })

                })
                    .catch(() => {
                        ElMessageCancel()
                    });
            } else if (type == 'export') {
                const data = {
                    ...pageData.query,
                    pageNo: 1,
                    pageSize: -1,
                }
                exportUsers(data).then((res) => {
                    downloadFile(res)
                })
            } else {
                pageData.formData = row
                let components
                if(type == 'model'){
                    components = () => import('./component/model.vue')
                }
                if(type == 'password'){
                    pageData.formData['password'] = ''
                    components = () => import('./component/password.vue')
                }
                if(type == 'edit' || type == 'add'){
                    components = () => import('./component/edit.vue')
                }
                if(type == 'role'){
                    components = () => import('./component/role.vue')
                }
                modal({
                    type:type,
                    getList: getList,
                    component: components,
                    userId: row.id,
                })
            }
        }
        onMounted(() => {
            store.dispatch("dict/getDict", ['data_source']);
            getList()
        })
        return {
            pageData,
            getList,
            handleComponent,
            close,
            checkPwd
        }
    }
})
</script>
<style lang="scss"  >
</style>
