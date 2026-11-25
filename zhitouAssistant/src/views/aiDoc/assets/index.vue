<template>
    <div class="box">
        <div>
            <gPageBrand title="知识库" brandName="assets" bgColor="#e2edff" desc="积累个人专属的写作语料库，丰富表达储备，便于写作时引用素材"></gPageBrand>
        </div>
        <div class="content">
            <div class="g-m-b-20">
                <searcher :columns="pageData.searchForm" :spaceBetween="false" v-model:form="search" @getList="getList" />

                <div class="rowFlexBetween">
                    <el-breadcrumb class="breadcrumb" separator="/" v-if="page.navs && page.navs.length">
                        <el-breadcrumb-item v-for="(item, i) in page.navs" :key="i" @click="handleBread(item, i)">
                            <span :class="['crumbSpan', i === (page.navs.length - 1) && 'end']" :title="item.label">{{ item.label }}</span>
                        </el-breadcrumb-item>
                    </el-breadcrumb>

                    <div class="g-flex">
                        <span class="choose-tip g-m-r-28" v-if="selection?.length > 0">已选{{ selection?.length }}个</span>
                        <el-button class="g-m-r-10" type="danger" size="small" v-if="selection?.length > 0" @click="handleComponent('batchDelete')">批量删除</el-button>
                        <uploadFolder class="g-m-r-10" title="上传文件" buttonSize="small" chooseType="file" accept=".pdf, .doc, .docx" :folder-id="getActiveNavInfo.value" @uploadSucces="uploadSuccess" />
                        <uploadFolder class="g-m-r-10" title="上传文件夹" buttonSize="small" chooseType="folder" accept=".pdf, .doc, .docx" :folder-id="getActiveNavInfo.value" @uploadSucces="uploadSuccess" />
                        <el-button type="success" size="small" @click="newFolder">新建文件夹</el-button>
                    </div>
                </div>
            </div>
            <g-table class="g-flex-1" ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading" @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="55" />
                <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
                    <el-table-column v-bind="item" v-if="item.prop === 'fileName'">
                        <template #default="scope">
                            <el-link class="file-name" type="primary" :underline="false" @click="toFolder(scope.row)">
                                <img class="icon-14 g-m-r-6" src="@/assets/img/file/folder.png" alt="" v-if="scope.row.materialType === 1">
                                <img class="icon-14 g-m-r-6" :src="getFileIcon(scope.row[item.prop])" alt="" v-else>
                                <span class="text">{{ scope.row[item.prop] }}</span>
                            </el-link>
                        </template>
                    </el-table-column>
                    <el-table-column v-bind="item" v-else-if="item.prop === 'materialSize'">
                        <template #default="scope">
                            {{ fileSizeFormatter(scope.row[item.prop]) }}
                        </template>
                    </el-table-column>
                    <g-table-column :value="item" v-else />
                </template>
                <el-table-column fixed="right" align="left" label="操作"  width="120" header-align="left" label-class-name="handle-label"	>
                    <template #default="{ row }">
                        <el-link type="primary" :underline="false" :disabled="row.materialType === 1" @click="handleComponent('editTag', row)">编辑标签</el-link>
                        <el-link type="primary" :underline="false" class="g-m-l-12" @click="handleComponent('del', row)" :disabled="row.defaultKey">删除</el-link>
                    </template>
                </el-table-column>
            </g-table>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick, onBeforeMount, computed } from "vue"
import { writeMaterialGetList, writeMaterialDel } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { useRouter } from 'vue-router'
import PageBrand from '@/views/platform/components/PageBrand.vue'
import { getFileIcon, fileSizeFormatter } from '@/utils/index'
import uploadFolder from './component/uploadFolder.vue'

export default defineComponent({
    components: {
        uploadFolder,
    },
    setup() {
        const router = useRouter()
        const state = reactive({
            selection: [],
            page: {
                article: '',
                uploadFileUrl: process.env.VUE_APP_APIHOST + '/write/doc/saveByFile',
                navs: [
                    { label: '根目录', value: -1 },
                ],
            },
            search: {
                pageNo: 1,
                pageSize: 20,
            },
        })
        const getActiveNavInfo = computed(() => {
            return state.page.navs[state.page.navs.length - 1]
        })

        const getList = () => {
            const navId = state.page.navs[state.page.navs.length - 1].value
            const data = {
                ...state.search,
                parentId: navId,
            }
            pageData.tableData.loading = true
            writeMaterialGetList(data).then((res?:any) => {
                const folder = res.data.filter(item => item.materialType === 1)
                const file = res.data.filter(item => item.materialType === 2)
                pageData.tableData.list = [...folder, ...file]
            }).finally(() => {
                pageData.tableData.loading = false
            })
        }
        const handleBread = (item, index) => {
            state.page.navs.length = index + 1
            
            searchPageOne()
        }
        const handleComponent = (type, row?) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                    writeMaterialDel({ ids: [row.id] }).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })
                })
                .catch(() => {
                });
            }
            else if (type == 'batchDelete') {
                ElMessageBox.confirm("确定批量删除数据吗?", "提示").then(() => {
                    const ids = state.selection.map(item => item.id)
                    writeMaterialDel({ ids }).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })
                })
                .catch(() => {
                });
            }
            else if (type == 'editTag') {
                modal({
                    title: '编辑',
                    data: {
                        materialId: row.id,
                        labelNames: row.labelName?.split(',')
                    },
                    getList: getList,
                    component: () => import('./component/editTag.vue'),
                })
            }
        }
        const handleSelectionChange = (data) => {
            state.selection = data
        }
        const toFolder = (row) => {
            const isFolder = row.materialType === 1
            if (isFolder) {
                const nav = {
                    label: row.fileName,
                    value: row.id,
                }
                state.page.navs.push(nav)

                searchPageOne()
            }
            else {
                const fileReady = row.materialStatus === 3
                if (fileReady) {
                    filePreview(row)
                }
                else {
                    ElMessage({
                        type: 'warning',
                        message: '文件未准备好，请稍后再试！',
                    })
                }
            }
        }
        const newFolder = () => [
            modal({
                title: '新建文件夹',
                data: {
                    parentId: state.page.navs[state.page.navs.length - 1].value,
                },
                getList: getList,
                component: () => import('./component/newFolder.vue'),
            })
        ]
        const filePreview = (row) => {
            sessionStorage.setItem('filePreviewBreadcrumb', JSON.stringify(state.page.navs))
            router.push({
                path: '/aiDoc/filePreview',
                query: {
                    assetId: row.id,
                }
            })
        }

        const searchPageOne = () => {
            state.search.pageNo = 1
            getList()
        }
        const uploadSuccess = () => {
            getList()
            ElMessageSuccess()
        }
        const initData = () => {
            const breadParams = JSON.parse(sessionStorage.getItem('dataCenterBreadcrumb') || '{}')
            const isExistBread = Object.keys(breadParams).length > 0

            if (isExistBread) {
                initNavs()
            }
            else {
                getList()
            }
        }
        const initNavs = () => {
            const breadParams = JSON.parse(sessionStorage.getItem('dataCenterBreadcrumb') || '{}')
            sessionStorage.removeItem('dataCenterBreadcrumb')

            state.page.navs = breadParams.navs
            const i = breadParams.navs.length - 1
            handleBread(breadParams.navs[i], i)
        }
        
        onBeforeMount(() => {
            store.dispatch('dict/getDict', ['material_status'])
        })
        onMounted(() => {
            initData()
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            handleComponent,
            handleSelectionChange,
            toFolder,
            handleBread,
            getFileIcon,
            newFolder,
            fileSizeFormatter,
            getActiveNavInfo,
            uploadSuccess,
        }
    }
})
</script>
<style lang="scss" scoped>
.box {
    display: flex;
    flex-direction: column;
    height: 100%;
    padding: 20px;
    overflow: hidden;
    box-sizing: border-box;
}
.content {
    margin-top: 16px;
    padding: 20px;
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    border-radius: 8px;
    box-sizing: border-box;
    background: #FFF;
}
.choose-tip {
    font-size: 15px;
    color: #535456;
    line-height: 22px;
}
.crumbSpan {
  overflow: hidden;
  text-overflow: ellipsis;
  display: inline-block;
  max-width: 400px;
  line-height: 22px;
}
.end {
    color: #161630;
}



.file-name {
    width: 100%;
    overflow: hidden;
    white-space: nowrap;
    :deep .el-link__inner {
        width: 100%;
        justify-content: flex-start;
    }
    .text {
        overflow: hidden;
        text-overflow: ellipsis;
    }
}
</style>
