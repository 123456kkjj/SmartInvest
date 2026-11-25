<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" align="center" header-align="center" width="60" />
                <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
                <el-table-column fixed="right" align="left" label="操作" width="100">
                    <template #default="{ row }">
                        <el-button type="primary" text title="处理" @click="handleComponent('deal',row)">处理</el-button>
                        <el-button type="primary" text title="删除" @click="handleComponent('delete',row)">删除</el-button>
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
import { defineComponent, onMounted } from "vue"
import { page, handleResult, delFeedback } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import {ElMessageBox } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    name: "loginlog",
    setup() {
        const getList = () => {
            page(pageData.query).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                
            })
        }
    
        const handleComponent = (type,data) => {
            let text
            let api
            if(type == 'deal') {
                text = "是否已处理"
                api = handleResult
            }else {
                text = '确认删除此数据'
                api = delFeedback
            }
            ElMessageBox.confirm(text, "提示").then(() => {
                api(data.id).then((res) => {
                    getList()
                    ElMessageSuccess()
                })

            })
                .catch(() => {
                    ElMessageCancel()
                });
        }
        onMounted(() => {
            store.dispatch("dict/getDict", ['feedback_type','data_source','handle_result']);
            getList()
        })
        return {
            pageData,
            getList,
            handleComponent
        }
    }
})
</script>
<style lang="scss"  >
</style>
