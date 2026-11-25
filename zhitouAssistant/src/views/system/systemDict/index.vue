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
                <el-table-column label="序号" type="index" width="60"></el-table-column>
                <g-table-column v-for="(item,index) in pageData.tableData.TableHead" :key="index" :value="item">
                </g-table-column>
                <el-table-column fixed="right" label="操作" width="140">
                    <template #default="{ row }">
                        <el-link class="g-m-r-6" type="primary" :underline="false" @click="handleComponent('edit', row)">编辑</el-link>
                        <el-link class="g-m-r-6" type="primary" :underline="false" @click="handleComponent('copy', row)">克隆</el-link>
                        <el-link class="g-m-r-6" type="primary" :underline="false" @click="handleComponent('del', row)">删除</el-link>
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
import { defineComponent, reactive, ref, onMounted, onBeforeMount } from "vue"
import { page, deleteSimple } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import {ElMessageBox } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    name: "",
    setup() {
        const getList = () => {
            page(pageData.query).then((res:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
            })
        }
        const handleComponent = (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    deleteSimple(row.id).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })

                })
                    .catch(() => {
                        ElMessageCancel()
                    });
            } else {
                pageData.formData = row
                modal({
                    type: type,
                    getList:getList,
                    component: () => import('./component/edit.vue')
                })
            }
        }
        onBeforeMount(() => {
            store.dispatch('dict/getDict', ['system_dict_param_type', 'system_dict_status'])
        })
        onMounted(() => {
            getList()
        })
        return {
            pageData,
            getList,
            handleComponent,
            close
        }
    }
})
</script>
<style lang="scss" scoped>
.color-block{
    width: 40px;
    height: 12px;
    display: inline-block;
}
</style>
