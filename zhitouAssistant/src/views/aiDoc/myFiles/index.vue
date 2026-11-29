<template>
    <page>
        <div class="my-files-page">
            <div class="banner">
                <div class="banner-title">招标文件</div>
                <div class="banner-desc">集中管理所有招标文件，支持在线预览编辑及导出。</div>
            </div>
            <div class="search-card">
                <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
            </div>
            <div class="table-card">
                <div class="table-action">
                    <el-button type="primary" :disabled="selection?.length === 0" @click="handleComponent('batchDelete', {})">批量删除</el-button>
                </div>
                <g-table class="table" ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading" @selection-change="handleSelectionChange">
                    <el-table-column type="selection" width="55" />
                    <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
                        <el-table-column v-bind="item" v-if="item.prop === 'title'">
                            <template #default="scope">
                                <span class="title-cell" @click="toArticle(scope.row)">{{ scope.row[item.prop] }}</span>
                            </template>
                        </el-table-column>
                        <g-table-column :value="item" v-else />
                    </template>
                    <el-table-column fixed="right" align="left" label="操作"  width="160" header-align="left" label-class-name="handle-label"	>
                        <template #default="{ row }">
                            <el-link type="primary" :underline="false" class="op-link" @click="handleComponent('export', row)">导出</el-link>
                            <el-link type="primary" :underline="false" class="g-m-l-12 op-link" @click="handleComponent('rename', row)">重命名</el-link>
                            <el-link type="primary" :underline="false" class="g-m-l-12 op-link" @click="handleComponent('del', row)" :disabled="row.defaultKey">删除</el-link>
                        </template>
                    </el-table-column>
                </g-table>
                <div class="pager-wrap">
                    <pager v-model:current-page="pageData.query.pageNo" v-model:page-size="pageData.query.pageSize"
                        :total="pageData.tableData.total" @getList="getList"> </pager>
                </div>
            </div>
            <div class="article" id="article" v-html="page.article"></div>
        </div>
    </page>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick } from "vue"
import { docPageQuery, docDelete, docDetail, batchDelete } from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox } from "element-plus"
import { QuestionFilled } from '@element-plus/icons-vue'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { exportTalkToWord } from '../docEditor/components/service/utils'
import { openDownloadDialog } from '@/utils/download'
import { useRouter } from 'vue-router'
export default defineComponent({
    setup() {
        const router = useRouter()
        const state = reactive({
            selection: [],
            page: {
                article: '',
                uploadFileUrl: process.env.VUE_APP_APIHOST + '/write/doc/saveByFile',
            }
        })
        const getList = () => {
            docPageQuery(pageData.query).then((res?:any) => {
                pageData.tableData.list = res.records
                pageData.tableData.total = res.total
                
            })
        }
        const handleComponent = (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示", { customClass: 'g-confirm-box', type: 'warning', icon: QuestionFilled }).then(() => {
                    docDelete(row.id).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })
                })
                .catch(() => {
                });
            }
            else if (type == 'rename') {
                modal({
                    title: '文件重命名',
                    data: {
                        id: row.id,
                        title: row.title,
                    },
                    getList: getList,
                    component: () => import('./component/edit.vue'),
                })
            }
            else if (type == 'export') {
                exportArticle(row)
            }
            else if (type == 'batchDelete') {
                ElMessageBox.confirm("确定批量删除数据吗?", "提示", { customClass: 'g-confirm-box', type: 'warning', icon: QuestionFilled }).then(() => {
                    const ids = state.selection.map(item => item.id)
                    const data = {
                        ids,
                    }
                    batchDelete(data).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })
                })
                .catch(() => {
                });
            }
        }
        const toArticle = (row) => {
            router.push({
                path: '/aiDoc/docEditor',
                query: {
                    docId: row.id,
                }
            })
        }
        const exportArticle = (row) => {
            docDetail(row.id).then(res => {
                state.page.article = res.data.content || ''

                nextTick(() => {
                    const dom = document.getElementById('article')
                    openDownloadDialog({
                        fileName: `${row.title}.docx`,
                        download: (fileName) => exportTalkToWord(dom, { title: fileName.replace(/\.docx$/i, ''), }),
                    })
                })
            })
        }
        const handleSelectionChange = (data) => {
            state.selection = data
        }
        onMounted(() => {
            getList()
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            handleComponent,
            handleSelectionChange,
            toArticle,
        }
    }
})
</script>
<style lang="scss" scoped>
.article {
    width: 860px;
    display: none;
}
.upload-btn {
    display: inline;
}
.my-files-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    margin: 0 20px 0 17px;

    .banner {
        height: 160px;
        border-radius: 12px;
        background: url('~@/assets/images/myFiles_banner.jpg') no-repeat right center / cover;
        padding: 40px 48px;
        box-sizing: border-box;

        .banner-title {
            font-size: 26px;
            font-weight: 600;
            color: #13296D;
        }

        .banner-desc {
            margin-top: 14px;
            font-size: 15px;
            color: #686680;
        }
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

        .table-action {
            margin-bottom: 16px;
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

        .title-cell {
            cursor: pointer;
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
    }
}
/* ===== 信鸽智投 · 我的文档 ===== */
.my-files-page {
    .banner {
        height: 168px;
        border-radius: 18px;
        border: 1px solid #D8EEE7;
        background:
            radial-gradient(520px 240px at 12% 0%, rgba(75, 227, 191, .18), transparent 70%),
            radial-gradient(420px 220px at 100% 100%, rgba(255, 197, 61, .16), transparent 70%),
            url('@/assets/img/brand/banner-pigeon.svg') no-repeat right -30px center / auto 100%,
            linear-gradient(120deg, #FFFFFF 0%, #F5FFFB 55%, #FFF9EE 100%);
        box-shadow: 0 24px 44px -38px rgba(7, 86, 66, .45);
        padding: 42px 48px;
        .banner-title {
            color: #0B2A24;
            font-size: 26px;
            letter-spacing: .02em;
        }
        .banner-desc {
            color: #5A7B73;
            margin-top: 12px;
        }
    }
    .search-card,
    .table-card {
        background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
        border: 1px solid #D8EEE7;
        border-radius: 18px;
        box-shadow: 0 24px 44px -40px rgba(7, 86, 66, .45);
    }
    .table-card {
        :deep(.el-table) {
            .el-table__header-wrapper th.el-table__cell {
                background: #F2FDF9;
                color: #0B2A24;
            }
            .el-table__body-wrapper td.el-table__cell {
                color: #43635B;
            }
            .el-table__body tr:hover > td.el-table__cell {
                background: #ECFDF7;
            }
        }
        .title-cell {
            color: #00795C;
        }
    }
    .op-link {
        color: #00795C !important;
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

    // 警示图标（橙色问号圆图标）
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
