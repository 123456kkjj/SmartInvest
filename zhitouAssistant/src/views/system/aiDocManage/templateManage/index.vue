<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="search" @getList="getList" />
            </template>
            <template #list-action>
            <el-button type="primary" @click="handleComponent('deleteMore')" :disabled="page.chooseList?.length === 0">批量删除</el-button>
            <el-button type="primary" @click="addtemplateList">添加</el-button>
            </template>

            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading" row-key="templateId" @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="40" />
                <el-table-column label="序号" type="index" width="60">
                    <template #default="scope">
                        {{ scope.$index + 1 + (search.pageNo - 1) * search.pageSize }}
                    </template>
                </el-table-column>

                <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
                    <el-table-column label="分类" show-overflow-tooltip v-if="item.prop === 'subClassificationName'">
                        <template #default="{ row }">
                            <el-tag type="primary" class="g-m-r-6" v-for="tag in row.subClassificationName" :key="tag">{{ tag }}</el-tag>
                        </template>
                    </el-table-column>
                    <g-table-column :value="item" v-else />
                </template>

                <el-table-column fixed="right" align="left" label="操作"  width="100" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-link type="primary" :underline="false" @click="handleComponent('edit', row)">编辑</el-link>
                        <el-link type="primary" :underline="false" class="g-m-l-12" @click="handleComponent('del', row)">删除</el-link>
                    </template>
                </el-table-column>
            </g-table>

            <template #list-footer>
                <pager v-model:current-page="search.pageNo" v-model:page-size="search.pageSize"
                    :total="pageData.tableData.total" @getList="getList"> </pager>
            </template>
        </list>
    </page>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs } from "vue"
import { templatePageQuery, templateDelete, templateClassificationTree, sysTemplateDel } from "./service/api"
import pageData from "./service/templatePageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { useRouter } from 'vue-router'
export default defineComponent({
    name: "",
    setup() {
        const router = useRouter()
        const state = reactive({
            search: {
                pageNo: 1,
                pageSize: 10,
                subClassificationId: undefined,
                keyword: undefined,
            },
            page: {
                chooseList: [],
            }
        })

        const getList = () => {
            pageData.tableData.loading = true
            templatePageQuery(state.search).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
            }).finally(() => {
                pageData.tableData.loading = false
            })
        }
        const handleComponent = (type, row?) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    templateDelete(row.templateId).then((res) => {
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
            } else if (type === 'edit') {
                templateListEdit(row)
            }
            else if (type == 'deleteMore') {
                deleteMore()
            }
        }
        const templateListEdit = (row) => {
            router.push({
                path: '/system/aiDocManage/templateEdit',
                query: {
                    type: 'edit',
                    sid: row.templateId,
                }
            })
        }
        const addtemplateList = () => {
            router.push({
                path: '/system/aiDocManage/templateEdit'
            })
        }
        const getClassificationData = async () => {
            templateClassificationTree().then(res => {
                // 整理数据
                const data = res.data?.filter(item => item.children && item.children?.length > 0)?.map(item => {
                    const children = item.children?.map(item2 => {

                        // 二级数据
                        const d = {
                            ...item2,
                            label: item2.name,
                            value: item2.id,
                        }
                        return d
                    })

                    // 一级数据
                    const d = {
                        ...item,
                        label: item.name,
                        value: item.id,
                        children,
                    }
                    return d
                })


                // 赋值
                const fIndex = pageData.searchForm.findIndex(item => item.prop === 'subClassificationId');
                pageData.searchForm[fIndex].options = data;
            })
        }
        const deleteMore = () => {
            ElMessageBox.confirm("确定批量删除数据吗?", "提示").then(() => {
                const ids = state.page.chooseList?.map(item => item?.templateId)
                sysTemplateDel({ ids }).then((res) => {
                    getList()
                    ElMessageSuccess()
                })
            })
            .catch(() => {
            });
        }
        const handleSelectionChange = (val) => {
            state.page.chooseList = val
        }

        onMounted(() => {
            getClassificationData()
            getList()
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            handleComponent,
            close,
            templateListEdit,
            addtemplateList,
            handleSelectionChange,
        }
    }
})
</script>
<style lang="scss"  >
</style>
