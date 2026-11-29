<template>
    <page>
        <div class="knowledge-page">
            <div class="banner">
                <div class="banner-title">知识库</div>
                <div class="banner-desc">沉淀项目资料、模板范例、企业资质等私有内容，AI 可关联检索调用，实现标书内容智能引用。</div>
            </div>
            <el-alert
                v-if="!embeddingReady"
                class="embedding-tip"
                type="warning"
                :closable="false"
                show-icon
                title="当前未配置 Embedding 模型：知识库上传已暂停，请先启用 Embedding，上传后系统才能建立可检索的本地索引。"
            >
                <el-button link type="primary" @click="goEmbeddingConfig">去配置 Embedding</el-button>
            </el-alert>
            <div class="search-card">
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="searchPageOne" />
            </div>
            <div class="table-card">
                <div class="table-header">
                    <div class="header-left">
                        <span class="crumb-title-bar"></span>
                        <el-breadcrumb separator="/">
                            <el-breadcrumb-item v-for="(item, i) in page.navs" :key="i" @click="handleBread(item, i)">
                                <span :class="['crumbSpan', i === (page.navs.length - 1) && 'end']" :title="item.label">{{ item.label }}</span>
                            </el-breadcrumb-item>
                        </el-breadcrumb>
                        <span class="choose-tip" v-if="selection?.length > 0">已选<span class="num">{{ selection?.length }}</span>个</span>
                    </div>
                    <div class="header-right">
                        <uploadFolder class="g-m-r-10" title="上传文件" chooseType="file" accept=".pdf, .doc, .docx, .txt, .md" :folder-id="String(getActiveNavInfo.value)" :disabled="!embeddingReady" @uploadSucces="uploadSuccess" />
                        <uploadFolder class="g-m-r-10" v-if="isRoot" title="上传文件夹" chooseType="folder" btnType="" accept=".pdf, .doc, .docx, .txt, .md" :folder-id="String(getActiveNavInfo.value)" :disabled="!embeddingReady" @uploadSucces="uploadSuccess" />
                        <el-button class="g-m-r-10" v-if="isRoot" @click="newFolder">
                            <el-icon><FolderAdd /></el-icon>
                            <span class="g-m-l-4">新建文件夹</span>
                        </el-button>
                        <el-button class="g-m-r-10" @click="refreshStatus">
                            <el-icon><Refresh /></el-icon>
                            <span class="g-m-l-4">刷新状态</span>
                        </el-button>
                        <el-button class="g-m-r-10" :disabled="!embeddingReady" :loading="reindexing" @click="reindexAll">
                            <el-icon><Refresh /></el-icon>
                            <span class="g-m-l-4">重建索引</span>
                        </el-button>
                        <el-button :disabled="selection?.length === 0" @click="handleComponent('batchDelete')">
                            <el-icon><Delete /></el-icon>
                            <span class="g-m-l-4">批量删除</span>
                        </el-button>
                    </div>
                </div>
                <g-table class="table" ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading" @selection-change="handleSelectionChange">
                    <el-table-column type="selection" width="55" />
                    <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
                        <el-table-column v-bind="item" v-if="item.prop === 'nodeName'">
                            <template #default="scope">
                                <span class="file-name" @click="toFolder(scope.row)">
                                    <img class="icon-14 g-m-r-6" src="@/assets/img/file/folder.png" alt="" v-if="scope.row.nodeType === 1">
                                    <img class="icon-14 g-m-r-6" :src="getFileIcon(scope.row[item.prop])" alt="" v-else>
                                    <span class="text">{{ scope.row[item.prop] }}</span>
                                </span>
                            </template>
                        </el-table-column>
                        <el-table-column v-bind="item" v-else-if="item.prop === 'nodeSize'">
                            <template #default="scope">
                                {{ fileSizeFormatter(scope.row[item.prop]) }}
                            </template>
                        </el-table-column>
                        <el-table-column v-bind="item" v-else-if="item.prop === 'indexStatus'">
                            <template #default="scope">
                                <template v-if="scope.row.nodeType === 1">
                                    {{ scope.row.completedCount || 0 }}/{{ scope.row.totalCount || 0 }}
                                </template>
                                <template v-else>
                                    <span :class="['status-text', `st-${scope.row.indexStatus}`]">{{ scope.row.indexStatusText || INDEX_STATUS[scope.row.indexStatus] }}</span>
                                    <span v-if="scope.row.indexStatus === 1 && scope.row.totalSegments">
                                        {{ Math.round((scope.row.completedSegments || 0) / scope.row.totalSegments * 100) }}%
                                    </span>
                                    <el-tooltip v-if="scope.row.indexStatus === 3 && scope.row.errorMsg" :content="scope.row.errorMsg">
                                        <el-icon class="status-warn"><Warning /></el-icon>
                                    </el-tooltip>
                                </template>
                            </template>
                        </el-table-column>
                        <g-table-column :value="item" v-else />
                    </template>
                    <el-table-column fixed="right" align="left" label="操作" width="120" header-align="left" label-class-name="handle-label">
                        <template #default="{ row }">
                            <el-link type="primary" :underline="false" class="op-link" @click="handleComponent('del', row)" :disabled="row.defaultKey">删除</el-link>
                        </template>
                    </el-table-column>
                </g-table>
                <div class="pager-wrap">
                    <pager v-model:current-page="pageData.query.pageNo" v-model:page-size="pageData.query.pageSize"
                        :total="pageData.tableData.total" @getList="applyPage"> </pager>
                </div>
            </div>
        </div>
    </page>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, onBeforeUnmount, toRefs, computed } from "vue"
import { useRouter } from 'vue-router'
import { knowledgeGetList, knowledgeDel, knowledgeRefreshStatus, knowledgeReindex, knowledgePreview } from "./service/api"
import { getEmbeddingModelConfigList } from '@/views/system/llmModelConfig/service/embeddingApi'
import pageData from "./service/pageService"
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { QuestionFilled, Warning } from '@element-plus/icons-vue'
import { ElMessageSuccess, ElMessageCancel, getFileIcon, fileSizeFormatter } from "@/utils/index"
import uploadFolder from './component/uploadFolder.vue'

const INDEX_STATUS = { 0: '排队中', 1: '解析中', 2: '已完成', 3: '失败', 4: '未索引' }

export default defineComponent({
    components: {
        uploadFolder,
    },
    setup() {
        const router = useRouter()
        const embeddingReady = ref(false)
        const reindexing = ref(false)
        const state = reactive({
            selection: [],
            allList: [],
            page: {
                navs: [
                    { label: '根目录', value: -1 },
                ],
            },
        })
        let refreshTimer = null
        const getActiveNavInfo = computed(() => {
            return state.page.navs[state.page.navs.length - 1]
        })
        // 是否在根目录：只有根目录允许新建文件夹、上传文件夹（不允许多层文件夹）
        const isRoot = computed(() => {
            return state.page.navs.length === 1
        })

        // 接口一次返回全部节点，前端分页
        const applyPage = () => {
            const { pageNo, pageSize } = pageData.query
            const start = (pageNo - 1) * pageSize
            pageData.tableData.list = state.allList.slice(start, start + pageSize)
            pageData.tableData.total = state.allList.length
        }
        const getList = (silent = false) => {
            const navId = state.page.navs[state.page.navs.length - 1].value
            const data = {
                parentId: navId,
                fileName: pageData.query.fileName || null,
            }
            if (!silent) pageData.tableData.loading = true
            knowledgeGetList(data).then((res?: any) => {
                const folder = (res.data || []).filter(item => item.nodeType === 1)
                const file = (res.data || []).filter(item => item.nodeType === 2)
                state.allList = [...folder, ...file]
                const maxPage = Math.max(1, Math.ceil(state.allList.length / pageData.query.pageSize))
                if (pageData.query.pageNo > maxPage) pageData.query.pageNo = maxPage
                applyPage()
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
                ElMessageBox.confirm("确定删除此数据吗?", "提示", { customClass: 'g-confirm-box', type: 'warning', icon: QuestionFilled }).then(() => {
                    knowledgeDel({ ids: [row.id] }).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })
                })
                .catch(() => {
                });
            }
            else if (type == 'batchDelete') {
                ElMessageBox.confirm("确定批量删除数据吗?", "提示", { customClass: 'g-confirm-box', type: 'warning', icon: QuestionFilled }).then(() => {
                    const ids = state.selection.map(item => item.id)
                    knowledgeDel({ ids }).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })
                })
                .catch(() => {
                });
            }
        }
        const handleSelectionChange = (data) => {
            state.selection = data
        }
        const toFolder = (row) => {
            const isFolder = row.nodeType === 1
            if (isFolder) {
                // 不允许多层文件夹：文件夹内不允许再进入子文件夹（接口已限制，此处仅做导航）
                if (!isRoot.value) return
                const nav = {
                    label: row.nodeName,
                    value: row.id,
                }
                state.page.navs.push(nav)
                searchPageOne()
            }
            else {
                filePreview(row)
            }
        }
        const newFolder = () => {
            modal({
                title: '新建文件夹',
                data: {
                    parentId: -1,
                },
                getList: getList,
                component: () => import('./component/newFolder.vue'),
            })
        }
        const filePreview = (row) => {
            knowledgePreview(row.id).then((res: any) => {
                const url = res.data?.previewUrl || res.data?.fileUrl
                if (url) {
                    window.open(url)
                }
                else {
                    ElMessage.warning('暂无预览地址')
                }
            })
        }
        const refreshStatus = () => {
            knowledgeRefreshStatus().then(() => {
                getList()
            })
        }
        const reindexAll = () => {
            ElMessageBox.confirm('将重新解析并索引当前知识库全部文件，已完成索引的文件也会重建。是否继续？', '重建索引', {
                customClass: 'g-confirm-box',
                type: 'warning',
                icon: QuestionFilled,
            }).then(async () => {
                reindexing.value = true
                try {
                    const res: any = await knowledgeReindex()
                    ElMessage.success(res.msg || '已提交重建索引')
                    getList()
                } finally {
                    reindexing.value = false
                }
            }).catch(() => {})
        }
        const searchPageOne = () => {
            pageData.query.pageNo = 1
            getList()
        }
        const uploadSuccess = () => {
            getList()
            ElMessageSuccess()
        }
        // 有文件处于排队/解析中时，定时静默刷新列表
        const autoRefresh = () => {
            const hasIndexing = pageData.tableData.list.some(item => item.nodeType === 2 && (item.indexStatus === 0 || item.indexStatus === 1))
            if (hasIndexing) getList(true)
        }
        const loadEmbeddingStatus = async () => {
            try {
                const res: any = await getEmbeddingModelConfigList()
                embeddingReady.value = (res?.data || []).some((item: any) => item.enabled)
            } catch (e) {
                embeddingReady.value = false
            }
        }
        const goEmbeddingConfig = () => router.push('/personal/modelConfig?tab=embedding')

        onMounted(() => {
            getList()
            loadEmbeddingStatus()
            window.addEventListener('focus', loadEmbeddingStatus)
            refreshTimer = setInterval(autoRefresh, 5000)
        })
        onBeforeUnmount(() => {
            clearInterval(refreshTimer)
            window.removeEventListener('focus', loadEmbeddingStatus)
        })
        return {
            ...toRefs(state),
            pageData,
            embeddingReady,
            reindexing,
            goEmbeddingConfig,
            reindexAll,
            getList,
            applyPage,
            handleComponent,
            handleSelectionChange,
            toFolder,
            handleBread,
            getFileIcon,
            newFolder,
            fileSizeFormatter,
            getActiveNavInfo,
            isRoot,
            uploadSuccess,
            searchPageOne,
            refreshStatus,
            INDEX_STATUS,
        }
    }
})
</script>
<style lang="scss" scoped>
.knowledge-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    margin: 0 20px 0 17px;

    .banner {
        height: 160px;
        border-radius: 12px;
        background: url('~@/assets/images/knowledge.jpg') no-repeat right center / cover;
        padding: 40px 48px;
        box-sizing: border-box;

        .banner-title {
            font-size: 26px;
            font-weight: 600;
            color: #13296D;
        }

        .banner-desc {
            margin-top: 14px;
            width: 60%;
            min-width: 400px;
            font-size: 15px;
            color: #686680;
            line-height: 22px;
        }
    }

    .embedding-tip {
        margin-top: 16px;
        border-radius: 8px;
    }

    .search-card {
        margin-top: 16px;
        background: #fff;
        border-radius: 8px;
        padding: 20px 20px 0 20px;
    }

    .table-card {
        margin-top: 16px;
        background: #fff;
        border-radius: 8px;
        padding: 20px;
        flex: 1;
        min-height: 0;
        display: flex;
        flex-direction: column;

        .table-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 16px;

            .header-left {
                display: flex;
                align-items: center;

                .crumb-title-bar {
                    width: 5px;
                    height: 18px;
                    margin-right: 12px;
                    background: #0256FF;
                    flex-shrink: 0;
                }

                .choose-tip {
                    margin-left: 24px;
                    font-size: 15px;
                    color: #535456;

                    .num {
                        color: #0256FF;
                    }
                }
            }
        }

        .table {
            flex: 1;
            min-height: 0;
        }

        :deep(.el-table) {
            .el-table__header-wrapper th.el-table__cell {
                background: #F3F3F5;
                color: #161630;
                font-size: 15px;
                font-weight: 600;
            }

            .el-table__body-wrapper td.el-table__cell {
                color: #535456;
                font-size: 15px;
            }

            .el-table__body tr:hover > td.el-table__cell {
                background: #E9F1FC;
            }
        }

        .op-link {
            font-size: 15px;
            color: #0256FF;
        }

        .pager-wrap {
            display: flex;
            justify-content: center;
            padding-top: 20px;
        }

        .status-text {
            &.st-0 {
                color: #e6a23c;
            }

            &.st-1 {
                color: #409eff;
            }

            &.st-2 {
                color: #67c23a;
            }

            &.st-3 {
                color: #f56c6c;
            }

            &.st-4 {
                color: #909399;
            }
        }

        .status-warn {
            margin-left: 4px;
            color: #f56c6c;
            vertical-align: -2px;
        }
    }
}
.crumbSpan {
    overflow: hidden;
    text-overflow: ellipsis;
    display: inline-block;
    max-width: 400px;
    font-size: 16px;
    font-weight: 600;
    color: #161630;
    line-height: 22px;
    cursor: pointer;
}
.end {
    color: #161630;
    cursor: default;
}
.file-name {
    display: flex;
    align-items: center;
    width: 100%;
    overflow: hidden;
    white-space: nowrap;
    cursor: pointer;
    color: #535456;
    font-size: 15px;
    .text {
        overflow: hidden;
        text-overflow: ellipsis;
    }
}
/* ===== 信鸽智投 · 知识库 ===== */
.knowledge-page {
    .banner {
        height: 168px;
        border-radius: 18px;
        border: 1px solid #D8EEE7;
        background:
            radial-gradient(520px 240px at 10% 0%, rgba(75, 227, 191, .2), transparent 70%),
            radial-gradient(420px 220px at 100% 100%, rgba(255, 197, 61, .16), transparent 70%),
            url('@/assets/img/brand/banner-pigeon.svg') no-repeat right -30px center / auto 100%,
            linear-gradient(120deg, #FFFFFF 0%, #F3FFFB 55%, #FFF9EE 100%);
        box-shadow: 0 24px 44px -38px rgba(7, 86, 66, .45);
        padding: 42px 48px;
        .banner-title { color: #0B2A24; font-size: 26px; letter-spacing: .02em; }
        .banner-desc { color: #5A7B73; margin-top: 12px; }
    }
    .search-card,
    .table-card {
        background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
        border: 1px solid #D8EEE7;
        border-radius: 18px;
        box-shadow: 0 24px 44px -40px rgba(7, 86, 66, .45);
    }
    .table-card {
        .table-header .header-left {
            .crumb-title-bar {
                border-radius: 3px;
                background: linear-gradient(180deg, #00795C, #00A97F 55%, #C9A227);
            }
            .choose-tip { color: #5A7B73; .num { color: #00795C; } }
        }
        :deep(.el-table) {
            .el-table__header-wrapper th.el-table__cell {
                background: #F2FDF9;
                color: #0B2A24;
            }
            .el-table__body-wrapper td.el-table__cell { color: #43635B; }
            .el-table__body tr:hover > td.el-table__cell { background: #ECFDF7; }
        }
    }
}
</style>
<!-- ElMessageBox teleport 到 body，需用全局选择器 -->
<style lang="scss">
.el-message-box.g-confirm-box {
    border-radius: 12px;
    border: none;
    padding-bottom: 24px;

    .el-message-box__title {
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
    }

    .el-message-box__container {
        align-items: center;
        gap: 8px;
    }

    .el-message-box__status {
        font-size: 20px;
    }

    .el-message-box__message {
        font-size: 15px;
        color: #1D2129;

        p {
            line-height: 22px;
        }
    }

    .el-message-box__btns {
        justify-content: center;
        padding-top: 24px;
    }

    // 底部常规按钮背景透明
    .el-button--default {
        background: transparent;
    }
}
</style>
