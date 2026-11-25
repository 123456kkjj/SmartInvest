<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <template #list-action>
                <!-- v-has="'user:add'" -->
<!--                 <el-button type="primary" @click="handleComponent('add', {})">
                    新建
                </el-button> -->
                <el-button type="primary" @click="handleComponent({}, 'agreeMore')" :disabled="selection.length === 0">批量通过</el-button>
                <el-button type="primary" @click="handleComponent({}, 'disagreeMore')" :disabled="selection.length === 0">批量拒绝</el-button>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading" @selection-change="handleSelectionChange">
                <el-table-column label="" type="selection" align="center" :selectable="selectable" header-align="center" width="60"/>
                <el-table-column label="序号" type="index" align="center" header-align="center" width="60"/>
                <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
                <el-table-column label="创建时间" prop="createTime" align="center" width="180" />
                <el-table-column fixed="right" align="left" label="操作"  width="150" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-button  type="primary" text title="通过" @click="handleComponent(row, 'agree')" :disabled="row.auditStatus != 0">通过</el-button>
                        <el-button type="primary" text title="拒绝" @click="handleComponent(row, 'disagree')" :disabled="row.auditStatus != 0">拒绝</el-button>
                        <el-button type="primary" text title="删除" @click="handleComponent(row, 'delete')">删除</el-button>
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
import pageData from "./service/pageService"
import { auditUser, applyPage, deleteAuditUser } from "./service/api"
import {dictfilter} from '@/utils/index'
import { ElMessageBox } from "element-plus"
import { defineComponent, onMounted, reactive, toRefs } from 'vue'
import modal from "@/utils/modal"
import store from '@/store'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    setup() {
        const state = reactive({
            selection: [],
        })
        const getList = () => {
            applyPage(pageData.query).then((res) => {
                pageData.tableData.list = res.records
                //将申请助手的id字符串转成申请助手列表
                res.records.forEach((item) => {
                    const assistantList = item.applyAssistant.split(',')
                    const len = assistantList.length
                    let str = dictfilter('modelList',Number(assistantList[0]))
                    for(let i = 1;i<len;i++){
                        str+=(', ' + dictfilter('modelList',Number(assistantList[i])))
                    }
                    item.applyAssistantText = str
                })
                pageData.tableData.total = res.total

            })
        }
        const selectable = (row) => {
            const isAudit = [1, 2].includes(row.auditStatus)
            return !isAudit
        }
        const handleComponent = (row, type) => {
            if(['agree', 'disagree'].includes(type)){
                const components = () => import('./component/reject.vue')
                modal({
                    type: type,
                    id: row.id,
                    getList: getList,
                    component: components,
                    data: row,
                })
            }else if (['agreeMore', 'disagreeMore'].includes(type)) {
                const components = () => import('./component/rejectMore.vue')
                modal({
                    type: type,
                    data: state.selection,
                    getList: getList,
                    component: components,
                })
            }else if (type === 'delete') {
                ElMessageBox.confirm("确定删除此记录吗?", "提示").then(() => {
                    deleteAuditUser(row.id).then(() => { 
                        ElMessageSuccess()
                        getList()
                    })
                }).catch(() => {
                    ElMessageCancel()
                })
                
            }
        }
        const handleSelectionChange = (val) => {
            state.selection = val
        }
        onMounted(() => {
            store.dispatch("dict/getDict", ['audit_status']);
            store.dispatch("dict/getModelListAll")
            getList()
        })
        return {
            ...toRefs(state),
            getList,
            auditUser,
            selectable,
            handleComponent,
            dictfilter,
            pageData,
            handleSelectionChange,
        }
    },
})
</script>
<style lang="scss" scoped>

</style>