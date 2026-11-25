<template>
    <el-dialog :model-value="visible" title="运行日志" :before-close="handleClose" :draggable="true"
        :close-on-click-modal="false" width="1200px">
        <list>
        <template #list-search>
            <searcher :columns="pageData.searchLogForm" v-model:form="pageData.queryLog" @getList="getLog" />
        </template>
        <g-table ref="table" :data="pageData.tableLogData.list" :loading="pageData.tableLogData.loading" height="330px">
            <g-table-column v-for="(item, index) in pageData.tableLogData.tableHead" :key="index"
                :value="item"></g-table-column>
            <el-table-column fixed="right" alignment="center" label="操作" width="80" label-class-name="handle-label">
                    <template #default="{ row }">
                        <el-button type="primary" text title="删除" @click="handleComponent(row.logId)">删除</el-button>
                    </template>
                </el-table-column>
        </g-table>
        <template #list-footer>
                <pager v-model:current-page="pageData.queryLog.pageNum" v-model:page-size="pageData.queryLog.pageSize"
                    :total="pageData.tableLogData.total" @getList="getLog"> </pager>
            </template>
        </list>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onBeforeMount, } from "vue";
import pageData from "../service/pageService";
import { log,deletelog } from "../service/api"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import moment from 'moment'
import { ElMessageBox } from "element-plus"
export default defineComponent({
    props: {
        type: {
            type: String,
        },
        id: {
            type: String,
        },
        getList: {
            type: Function
        },
        close: {
            type: Function,
        },
    },
    setup(prop) {
        const state = reactive({
            visible: true,
            refresh: undefined,
        });
        const handleClose = () =>{
            prop.close()
        }
        const getLog = ()=>{
            pageData.queryLog.jobId = prop.id
            if(pageData.queryLog.createTime && pageData.queryLog.createTime.length>0){
                pageData.queryLog.createTimeFrom = moment(pageData.queryLog.createTime[0]).format('YYYY-MM-DD HH:mm:ss')
                pageData.queryLog.createTimeTo = moment(pageData.queryLog.createTime[1]).format('YYYY-MM-DD HH:mm:ss')
            }else{
                pageData.queryLog.createTimeFrom = undefined
                pageData.queryLog.createTimeTo = undefined
            }
            log(pageData.queryLog).then((res) => {
                pageData.tableLogData.list = res.records
                pageData.tableLogData.total = res.total
            })
        }
        const handleComponent = (logId) => {
            ElMessageBox.confirm('确定删除此日志吗', "提示").then(() => {
                deletelog(logId).then((res) => {
                    getLog()
                    ElMessageSuccess()
                })

            }).catch(() => { ElMessageCancel()});
        }
        onBeforeMount(() => {
            getLog()
        })
        return {
            handleComponent,
            pageData,
            handleClose,
            getLog,
            ...toRefs(state),
        };
    },
    
})
</script>
<style lang="scss" scoped>

</style>
