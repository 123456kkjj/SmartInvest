<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <template #list-action>
                <g-btn-upload class="g-m-r-8" :showFileList="false" :action="page.uploadUrl" acceptType=".doc, .docx, .pdf, .xls, .xlsx, .txt, .md, .jpg, .jpeg, .png, .ico" @callback="uploadFileCB">
                    上传文件
                </g-btn-upload>
            </template>
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" width="60"></el-table-column>
                
                <template v-for="(item,index) in pageData.tableData.TableHead" :key="index">
                    <el-table-column prop="contentLength" v-bind="item" v-if="item.prop === 'contentLength'">
                        <template #default="{ row }">
                            {{ fileSizeFormatter(row.contentLength || 0) }}
                        </template>
                    </el-table-column>

                    <g-table-column :value="item" v-else></g-table-column>
                </template>
                <el-table-column fixed="right" label="操作" width="160">
                    <template #default="{ row }">
                        <el-link class="g-m-r-8" type="primary" :underline="false" @click="handleComponent('copy', row)">复制文件路径</el-link>
                        <el-link class="g-m-r-8" type="primary" :underline="false" @click="handleComponent('del', row)">删除</el-link>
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
import { defineComponent, reactive, ref, onMounted, onBeforeMount, toRefs } from "vue"
import { filesGetByIdList, deleteSimple } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import {ElMessageBox } from "element-plus"
import { ElMessageSuccess, ElMessageCancel, copyHandler, fileSizeFormatter } from "@/utils/index"
export default defineComponent({
    name: "",
    setup() {
        const state = reactive({
            page: {
                uploadUrl: process.env.VUE_APP_APIHOST + '/manage/sys/files',
            }
        })
        const getList = () => {
            filesGetByIdList(pageData.query).then((res:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
            })
        }
        const handleComponent = (type, row) => {
            if (type == 'copy') {
                copyHandler(row.fileUrl)
            }
            else if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    deleteSimple(row.id).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })

                }).catch(() => {
                    ElMessageCancel()
                });
            }
        }
        const uploadFileCB = () => {
            ElMessageSuccess('上传成功')
            getList()
        }
        onBeforeMount(() => {
            store.dispatch('dict/getDict', ['system_dict_param_type', 'system_dict_status'])
        })
        onMounted(() => {
            getList()
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            handleComponent,
            close,
            uploadFileCB,
            fileSizeFormatter,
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
