<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList">
                </searcher>
            </template>
            <template #list-action>
                <el-button type="primary" title="导出"  v-has="'dict:edit'" @click="handleComponent('export', {})">导出</el-button>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <g-table-column v-for="(item,index) in pageData.tableData.TableHead" :key="index" :value="item"></g-table-column>
            </g-table>
            <template #list-footer>
                <pager v-model:current-page="pageData.query.pageNo" v-model:page-size="pageData.query.pageSize"
                    :total="pageData.tableData.total" @getList="getList">
                </pager>
            </template>
        </list>
    </page>
</template>
<script lang="ts">
import { defineComponent, onBeforeMount, onMounted } from 'vue'
import store from '@/store'
import pageData from "./service/pageService"
import { downloadFile } from '@/utils/index'
import { page, exportFile } from "./service/api"
export default defineComponent({
    setup() {
        const handleComponent = (type, data) => {
            if(type == 'export'){
                exportFile(pageData.query).then((res) => {
                    downloadFile(res)
                })
            }
        }
        const getList = () => {
            if(pageData.query.dateTime && pageData.query.dateTime.length == 2){
                pageData.query.startTime = pageData.query.dateTime[0]
                pageData.query.endTime = pageData.query.dateTime[1]
            }else{
                pageData.query.startTime = undefined
                pageData.query.endTime = undefined
            }
            page(pageData.query).then((res: any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
            })
        }
        onBeforeMount(() => {
            store.dispatch('dict/getUserList')
            store.dispatch("dict/getModelListAll")
        })
        onMounted(() => {
            getList()
        })
        return {
            getList,
            handleComponent,
            pageData
        }
    },
})
</script>
<style lang="scss" scoped>
:deep(.search-left .el-form-item__content){
    width: 240px;
}
:deep(.searchBox_container .el-input__wrapper){
    padding: 0 5px;
}
</style>
