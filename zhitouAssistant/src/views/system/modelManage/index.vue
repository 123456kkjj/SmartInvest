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
                <el-table-column fixed="right" align="left" label="操作"  width="100" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-link type="primary" :underline="false" @click="handleComponent('edit', row)">编辑</el-link>
                        <el-link type="primary" :underline="false" class="g-m-l-12" @click="handleComponent('del', row)" :disabled="row.defaultKey">删除</el-link>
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
import { botPageQuery, botRemove } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    name: "chat",
    setup() {
        const getList = () => {
            botPageQuery(pageData.query).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                
            })
        }
        const handleComponent = (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    botRemove(row.id).then((res) => {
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
                let components
                let id = null
                let modelType = null
                
                if(type == 'edit' || type == 'add'){
                    components = () => import('./component/edit.vue')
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
