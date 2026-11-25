<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <template #list-action>
                <el-button type="primary" @click="handleComponent('add',0,0, {})">
                    添加
                </el-button>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <g-table-column v-for="(item, index) in pageData.tableData.tableHead" :key="index" :value="item"></g-table-column>
                <el-table-column fixed="right" alignment="center" label="操作" width="180" label-class-name="handle-label">
                    <template #default="{ row, $index }">
                        <g-button-list :rawData="pageData.buttonList" :row="row" :rowIndex="$index" @handleButton="handleComponent"  :loading="btnLoading" :ref="(el) => { buttonRef[$index] = el }"></g-button-list>
                    </template>
                </el-table-column>
            </g-table>
            <template #list-footer>
                <pager v-model:current-page="pageData.query.pageNum" v-model:page-size="pageData.query.pageSize"
                    :total="pageData.tableData.total" @getList="getList"> </pager>
            </template>
        </list>
    </page>
</template>
<script lang="ts">
import { defineComponent, onMounted,reactive, toRefs ,ref} from 'vue'
import modal from "@/utils/modal"
import store from '@/store'
import pageData from './service/pageService'
import { resume, deleteTasks, page,pause,run} from './service/api'
import { ElMessageBox } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    setup() {
        const state = reactive({
            btnLoading:false
        })
        const buttonRef = ref([])
        const getList = () => {
            page(pageData.query).then((res) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                pageData.tableData.limit = res.size
                pageData.tableData.current = res.current
            })
        }
        const handleComponent = (type, index, rowIndex, data) => {
            if(type == 'add' || type == 'edit' || type =='detail'){
                pageData.formData = data
                let components = () => import('./component/addDataDialog.vue')
                modal({
                    type: type,
                    getList: getList,
                    data: data,
                    component: components
                })
            }else if(type == 'log'){
                pageData.queryLog.createTime = []
                let components = () => import('./component/tableLog.vue')
                modal({
                    id: data.jobId,
                    component: components
                }) 
            }else{
                let api
                let text
                if(type == 'pause'){
                    api = pause
                    text = '确定暂停此任务吗'
                }
                if(type == 'run'){
                    api = run
                    text = '确定立即启动任务吗'
                }
                if(type == 'resume'){
                    api = resume
                    text = '确定恢复任务吗'
                }
                ElMessageBox.confirm(text, "提示").then(() => {
                    api(data.jobId).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })

                }).catch(() => { ElMessageCancel()});
            }
        }
        onMounted(() => {
            store.dispatch("dict/getDict", ['status']);
            getList()
        })
        return {
            getList,
            handleComponent,
            pageData,
            buttonRef,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>

</style>
