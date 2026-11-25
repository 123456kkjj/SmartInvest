<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <template #list-action>
                <el-button type="primary" v-has="'dict:add'" @click="handleComponent('add', {})">
                    新建
                </el-button>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" width="60"></el-table-column>
                <template v-for="(item,index) in pageData.tableData.TableHead" :key="index">
                    <el-table-column prop="color" label="颜色" width="60" v-if="item.prop === 'color'">
                        <template #default="{row}">
                            {{ row.color }} &nbsp;
                            <span :style="{backgroundColor: row.color}" class="color-block"></span>
                        </template>
                    </el-table-column>
                    <g-table-column :value="item" v-else></g-table-column>
                </template>
                <el-table-column fixed="right" align="center" label="操作" width="220">
                    <template #default="{ row }">
                        <el-button type="primary" text title="编辑"  v-has="'dict:edit'" @click="handleComponent('edit', row)">编辑</el-button>
                        <el-button type="primary" text title="删除"  v-has="'dict:clone'" @click="handleComponent('copy', row)">克隆</el-button>
                        <el-button type="primary" text title="删除"  v-has="'dict:delete'" @click="handleComponent('del', row)">删除</el-button>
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
    import store from '@/store'
    import modal from "@/utils/modal"
    import {ElMessageBox } from "element-plus"
    import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
    export default defineComponent({
        name: "dict",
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
