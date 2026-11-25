<template>
    <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
        <el-table-column label="序号" type="index" align="center" header-align="center" width="80">
            <template #default="scope">
                {{ scope.$index + 1 + (pageData.query.pageNo - 1) * pageData.query.pageSize }}
            </template>
        </el-table-column>

        <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
            <g-table-column :value="item" />
        </template>

        <el-table-column fixed="right" align="left" label="操作"  width="100" header-align="left" label-class-name="handle-label"	>
            <template #default="{ row }">
                <el-link type="primary" :underline="false" @click="handleComponent('edit', row)">编辑</el-link>
                <el-link type="primary" :underline="false" class="g-m-l-12" @click="handleComponent('del', row)">删除</el-link>
            </template>
        </el-table-column>
    </g-table>

    <div class="g-flex g-flex-row-right">
        <pager v-model:current-page="pageData.query.pageNo" v-model:page-size="pageData.query.pageSize"
            :total="pageData.tableData.total" @getList="getList"> </pager>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs } from "vue"
import { articlePageQuery, articleDelete } from "./service/api"
import pageData from "./service/articlePageService"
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
            page: {
            }
        })

        const getList = () => {
            pageData.tableData.loading = true
            articlePageQuery(pageData.query).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
            }).finally(() => {
                pageData.tableData.loading = false
            })
        }
        const handleComponent = (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    articleDelete(row.id).then((res) => {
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
        }
        const templateListEdit = (row) => {
            router.push({
                path: '/system/aiDocManage/articleEdit',
                query: {
                    id: row.id,
                }
            })
        }
        onMounted(() => {
            pageData.query.pageNo = 1
            getList()
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            handleComponent,
            close,
            templateListEdit,
        }
    }
})
</script>
<style lang="scss"  >
</style>
