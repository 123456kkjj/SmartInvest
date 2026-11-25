<template>
    <el-dialog
        :model-value="visible"
        :title="title"
        :before-close="handleClose"
        :draggable="true"
        :close-on-click-modal="false"
        :width="800"
    >
        <div class="content">
            <div class="g-m-b-20">
                <searcher :columns="pageData.searchForm" :spaceBetween="false" v-model:form="search" @getList="getList" />
            </div>
            <g-table class="g-flex-1" ref="tableRef" :data="pageData.tableData.list" :loading="pageData.tableData.loading" @select="handleSelectSingle" @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="55" :selectable="isSelectable" />
                <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
                    <g-table-column :value="item" />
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
import { articlePageQuery } from "./service/api"
import pageData from "./service/pageService"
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
            },
            search: {
                pageNo: 1,
                pageSize: 10,
            },


            visible: true,
            btnLoading: false,
            formData: {},
        })
        const isSelectable = (row, index) => {
            return true
        }
        const getList = () => {
            const data = {
                ...state.search,
            }
            state.selection = []
            pageData.tableData.loading = true
            articlePageQuery(data).then((res?:any) => {
                const records = res.records?.map(item => {
                    return {
                        ...item,
                        labelName: `${item.classificationName} - ${item.subClassificationName}`,
                    }
                })
                pageData.tableData.list = [...records]
            }).finally(() => {
                pageData.tableData.loading = false
            })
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
        })
        onMounted(() => {
            initData()
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            handleSelectionChange,
            getFileIcon,
            fileSizeFormatter,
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
