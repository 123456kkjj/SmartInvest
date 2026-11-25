<template>
    <el-dialog
        :model-value="visible"
        :title="title"
        :before-close="handleClose"
        :draggable="true"
        :close-on-click-modal="false"
        :width="1200"
    >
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
                    </div>
                </div>
            </div>
            <g-table class="g-flex-1" ref="tableRef" :data="pageData.tableData.list" :loading="pageData.tableData.loading" @select="handleSelectSingle" @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="55" :selectable="isSelectable" />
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
            </g-table>

            <div class="footer">
                <el-button @click="handleClose">取消</el-button>
                <el-button type="primary" @click="handleSubmit">确认</el-button>
            </div>
        </div>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick, onBeforeMount, computed } from "vue"
import { writeMaterialGetList } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { useRouter } from 'vue-router'
import { getFileIcon, fileSizeFormatter } from '@/utils/index'

export default defineComponent({
    components: {
    },
    props: {
        title: {
            type: String,
        },
        close: {
            type: Function,
        },
        // 单选，多选
        chooseType: {
            type: String,
            default: 'single', // single or multiple
        },
        submit: {
            type: Function,
        }
    },
    setup(prop, { emit }) {
        const tableRef = ref()
        const router = useRouter()
        const state = reactive({
            selection: [],
            page: {
                article: '',
                navs: [
                    { label: '根目录', value: -1 },
                ],
            },
            search: {
                pageNo: 1,
                pageSize: -1,
            },


            visible: true,
            btnLoading: false,
            formData: {},
        })
        const getActiveNavInfo = computed(() => {
            return state.page.navs[state.page.navs.length - 1]
        })
        const isSelectable = (row, index) => {
            const isFile = row.materialType === 2 // 文件
            const fileReady = row.materialStatus === 3 // 已就绪
            return isFile && fileReady
        }
        const getList = () => {
            const data = {
                ...state.search,
                parentId: state.page.navs[state.page.navs.length - 1].value
            }
            state.selection = []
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
        }
        const handleSelectionChange = (data) => {
            if (!(prop.chooseType === 'multiple')) {
                return
            }

            state.selection = data
        }
        const handleSelectSingle = (selection, row) => {
            if (!(prop.chooseType === 'single')) {
                return
            }

            const table = tableRef.value
            // 清除所有，然后只选当前
            table.clearSelection()
            table.toggleRowSelection(row, true)
            state.selection = [row]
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
            getList()
        }
        const handleClose = () => {
            state.visible = false
            prop.close(300);
        }
        const handleSubmit = () => {
            prop.submit && prop.submit(state.selection)

            handleClose()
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
            fileSizeFormatter,
            getActiveNavInfo,
            uploadSuccess,
            handleClose,
            tableRef,
            handleSelectSingle,
            handleSubmit,
            isSelectable,
        }
    }
})
</script>
<style lang="scss" scoped>
:deep .el-table__header-wrapper .el-checkbox {
  display: none !important;
}
.content {
    margin-top: 16px;
    padding: 12px 20px 0;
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
.footer {
    margin-top: 40px;
    text-align: center;
}
</style>
