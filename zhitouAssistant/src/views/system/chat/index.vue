<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <template #list-action>
                <!-- v-has="'user:add'" -->
                <el-button type="primary" @click="handleComponent('add', {useType: 1})">
                    新建
                </el-button>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" align="center" header-align="center" width="60" />
                <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
                <el-table-column fixed="right" align="right" label="操作"  width="230" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-button :disabled="!(row.modelType == 5)" type="primary" text title="知识库" @click="handleComponent('database', row)">知识库</el-button>
                        <el-button  type="primary" text title="编辑" @click="handleComponent('edit', row)">编辑</el-button>
                        <el-button  type="primary" text title="推荐问题" @click="handleComponent('template', row)">推荐问题</el-button>
                        <el-button type="primary" text title="删除" @click="handleComponent('del', row)" :disabled="row.defaultKey">删除</el-button>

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
import { page, deleteSimple } from "./service/api"
import pageData from "./service/pageService"
import editPageData from "./service/editPageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    name: "chat",
    setup() {
        const getList = () => {
            page(pageData.query).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                
            })
        }
        const handleComponent = (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    deleteSimple(row.id).then((res) => {
                        if (res.code === 200) {
                            getList()
                            ElMessageSuccess()
                        } else {
                            ElMessage({
                                type: "error",
                                message: res.msg,
                            });
                        }
                    })

                })
                .catch(() => {
                    ElMessageCancel()
                });
            } else {
                pageData.formData = JSON.parse(JSON.stringify(row))
                editPageData.formData = JSON.parse(JSON.stringify(row))
                let components
                let id = null
                let modelType = null
                if(type == 'role'){
                    components = () => import('./component/role.vue')
                }
                if(type == 'password'){
                    components = () => import('./component/password.vue')
                }
                if(type == 'edit' || type == 'add'){
                    components = () => import('./component/edit.vue')
                }
                if(type == 'template'){
                    components = () => import('./component/question.vue')
                    id = row.id
                    modelType = row.modelType
                }
                if(type == 'database'){
                    id = row.id
                    components = () => import('./component/database.vue')
                }
                modal({
                    type:type,
                    getList: getList,
                    component: components,
                    id: id,
                    modelType: modelType
                })
            }
        }
        onMounted(() => {
            store.dispatch("dict/getDict", ['MODEL_TYPE', 'evaluate_type', 'stream_type']);
            getList()
        })
        return {
            pageData,
            getList,
            handleComponent,
            close,
        }
    }
})
</script>
<style lang="scss"  >
</style>
