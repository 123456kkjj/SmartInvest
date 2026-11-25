<template>
    <page>
        <list>
            <template #list-search>
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </template>
            <!-- 暂时先屏蔽 -->
            <!-- <template #list-action>
                <el-button type="primary" @click="handleComponent('download', {})" :disabled="downloadLoading">
                    下载模板
                </el-button>
                <el-button type="primary" @click="handleComponent('import', {})">
                    导入模板
                </el-button>
            </template> -->
            <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
                <el-table-column label="序号" type="index" align="center" header-align="center" width="60" />
                <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
                <el-table-column fixed="right" align="left" label="操作"  width="100" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-button  type="primary" text title="编辑" @click="handleComponent('read', row)">阅读</el-button>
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
import { defineComponent, onBeforeUnmount, onMounted, reactive, toRefs } from 'vue'
import pageData from "./service/pageService"
import { page, generateImportTemplate } from './service/api'
import { ElMessage} from "element-plus"
import modal from "@/utils/modal"
import { downloadFile } from "@/utils/index"
export default defineComponent({
    props:{
        modelId: {
            type: Number 
        },
    },
    setup(prop) {
        const state = reactive({
            downloadLoading: false
        })
        const handleComponent = (type, row) => {
            if(type == 'read'){
                let components = () => import('@/components/previewDialog/previewPDFAndWord.vue')
                modal({
                    url: row.fileUrl,
                    component: components,
                })
            }
            if(type == 'download'){
                state.downloadLoading = true
                generateImportTemplate().then((res) => {
                    downloadFile(res)
                    state.downloadLoading = false
                }).catch(() => {
                    ElMessage.error('下载失败')
                    state.downloadLoading = false
                })
            }
            if(type == 'import'){
                let components = () => import('./component/importDialog.vue')
                modal({
                    getList: getList,
                    component: components,
                    modelId: prop.modelId
                })
            }
        }
        const getList = () => {
            if(pageData.query.dateTime && pageData.query.dateTime.length){
                pageData.query.publishDateBegin = pageData.query.dateTime[0]
                pageData.query.publishDateEnd = pageData.query.dateTime[1]
            }else{
                pageData.query.publishDateBegin = pageData.query.publishDateEnd = undefined
            }
            page({...pageData.query, modelId: prop.modelId}).then((res: any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
            })
        }
        const initQuery = () => {
            pageData.query.fileName = undefined
            pageData.query.dataFrom = undefined
            pageData.query.publishOrg = undefined
            pageData.query.dateTime = undefined
        }
        onMounted(() => {
            getList()
        })
        onBeforeUnmount(() => {
            initQuery()
        })
        return {
            getList,
            handleComponent,
            pageData,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
:deep(.searchBox_container .el-input__wrapper){
    padding: 0 5px;
}
/* 暂时隐藏 */
:deep(.list-action){
    padding: 0px;
}
</style>
