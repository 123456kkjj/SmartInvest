<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList">
                </searcher>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <g-table-column v-for="(item,index) in pageData.tableData.TableHead" :key="index" :value="item"></g-table-column>
                <el-table-column fixed="right" align="center" label="操作" width="60">
                    <template #default="{ row }">
                        <el-button type="primary" text title="详情" @click="handleComponent('detail',row)">详情</el-button>
                    </template>
                </el-table-column>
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
import { defineComponent, onMounted } from 'vue'
import pageData from "./service/pageService"
import { page } from "./service/api"
import modal from "@/utils/modal"
import store from '@/store'
export default defineComponent({
    setup() {
        const handleComponent = (type, data) => {
            if(type == 'detail'){
                const components = () => import('./component/detail.vue')
                modal({
                    component: components,
                    data: data,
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
                pageData.tableData.list = res.records.map(item => {
                    const p = JSON.parse(item.requestParams)
                    console.log(p)
                    item.times = p.times
                    item.appId = p?.XFConfig?.APPID
                    item.voiceName = p?.XFConfig?.voiceName
                    item.speed = p?.XFConfig?.speed
                    item.nextPlayTimeGap = p?.XFConfig?.nextPlayTimeGap
                    return item
                })
                console.log(pageData.tableData.list)
                pageData.tableData.total = res.total
            })
        }
        onMounted(() => {
            store.dispatch("dict/getDict", ['request_method', 'xf_set_audio_name']);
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
