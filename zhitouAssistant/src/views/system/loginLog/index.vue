<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" align="center" header-align="center" width="60" />
                <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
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
import { page } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
export default defineComponent({
    name: "loginlog",
    setup() {
        const getList = () => {
            page(pageData.query).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                
            })
        }
    
        onMounted(() => {
            store.dispatch("dict/getDict", ['login_status','data_source']);
            getList()
        })
        return {
            pageData,
            getList
        }
    }
})
</script>
<style lang="scss"  >
</style>
