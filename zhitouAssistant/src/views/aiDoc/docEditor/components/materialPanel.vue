<template>
    <div class="material-panel columnFlex">
        <!-- 素材库：商务素材（一级目录，单选） -->
        <template v-if="!imageOnly">
            <el-input class="search-input" v-model="page.keyword" placeholder="输入名称搜索" clearable @change="getList">
                <template #suffix>
                    <el-icon @click="getList"><Search /></el-icon>
                </template>
            </el-input>
            <div class="material-body overflow-hidden overflow-y-auto" v-loading="page.loading">
                <!-- 列表头 -->
                <div class="list-head">
                    <span class="head-dot"></span>
                    <span class="head-name">名称</span>
                </div>
                <div class="file-row" v-for="item in page.list" :key="item.templateId"
                    :class="[page.selectedId === item.templateId && 'selected']"
                    @click="onRowClick(item)">
                    <el-checkbox class="row-check" :model-value="page.selectedId === item.templateId" @click.stop @change="onRowClick(item)" />
                    <el-icon class="file-icon"><Document /></el-icon>
                    <span class="file-name" :title="item.templateName">{{ item.templateName }}</span>
                </div>
                <el-empty v-if="!page.loading && !page.list.length" description="暂无数据" :image-size="60" />
            </div>
            <!-- 底部操作按钮 -->
            <div class="material-footer">
                <el-button :disabled="!page.selectedId" @click="previewSelected">预览</el-button>
                <el-button type="primary" :disabled="!page.selectedId" :loading="page.inserting" @click="insertSelected">插入</el-button>
            </div>
        </template>
        <!-- 图片库：左图库目录 + 右图片网格 -->
        <template v-else>
            <div class="image-panel overflow-hidden">
                <!-- 左：图库目录 -->
                <div class="lib-list overflow-y-auto" v-loading="page.libLoading">
                    <div class="lib-item" v-for="lib in page.libList" :key="lib.id"
                        :class="[page.currentLibraryId === lib.id && 'active']"
                        @click="selectLibrary(lib)">
                        <img class="lib-icon" :src="folderIcon" alt="" />
                        <span class="lib-name" :title="lib.libraryName">{{ lib.libraryName }}</span>
                    </div>
                    <el-empty v-if="!page.libLoading && !page.libList.length" description="暂无图库" :image-size="60" />
                </div>
                <!-- 右：选中图库下的图片 -->
                <div class="image-body overflow-y-auto" v-loading="page.loading">
                    <div class="image-grid" v-if="page.list.length">
                        <div class="image-item" v-for="item in page.list" :key="item.id" :title="item.imageName" @click="insertImage(item)">
                            <img v-if="imgSrc(item.url)" :src="imgSrc(item.url)" :alt="item.imageName" />
                            <div v-else class="image-placeholder">{{ item.imageName }}</div>
                        </div>
                    </div>
                    <el-empty v-else-if="!page.loading" :description="page.currentLibraryId ? '该图库暂无图片' : '请选择图库'" :image-size="60" />
                </div>
            </div>
        </template>
    </div>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs } from 'vue'
import { templatePageQuery, templateDetail } from '@/views/aiDoc/template/service/api'
import { imageLibraryPageQuery, imageLibraryImagePageQuery } from '@/views/aiDoc/pictures/service/api'
import modal from '@/utils/modal'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'

// eslint-disable-next-line @typescript-eslint/no-var-requires
const folderIcon = require('@/assets/img/file/folder.png')

export default defineComponent({
    name: 'materialPanel',
    props: {
        // 是否图片库（仅展示图片素材）
        imageOnly: {
            type: Boolean,
            default: false,
        },
    },
    emits: ['insertContent'],
    setup(prop, { emit }) {
        const route = useRoute()
        // 免登录预览模式（无后端调试），不发接口请求
        const isDebugPreview = route.path === '/docEditorDebug'
        const state = reactive({
            page: {
                loading: false,
                inserting: false,
                keyword: '',
                list: [] as any[],
                selectedId: null as any,
                // 图片库
                libLoading: false,
                libList: [] as any[],
                currentLibraryId: null as any,
            },
        })
        // 素材库列表（数据来自商务素材模板库，一级目录平铺）
        const getList = () => {
            state.page.selectedId = null
            if (isDebugPreview) {
                state.page.list = [
                    { templateId: 'm1', templateName: '企业简介素材.docx' },
                    { templateId: 'm2', templateName: '项目案例汇编.docx' },
                    { templateId: 'm3', templateName: '售后服务承诺书.docx' },
                ]
                return
            }
            state.page.loading = true
            templatePageQuery({ pageNo: 1, pageSize: 100, keyword: state.page.keyword || undefined }).then((res?: any) => {
                state.page.list = res?.records || []
            }).finally(() => {
                state.page.loading = false
            })
        }
        // 图库目录列表
        const loadLibraries = () => {
            if (isDebugPreview) {
                state.page.libList = [
                    { id: 'lib1', libraryName: '架构图' },
                    { id: 'lib2', libraryName: '部署图' },
                    { id: 'lib3', libraryName: '流程图' },
                ]
                selectLibrary(state.page.libList[0])
                return
            }
            state.page.libLoading = true
            imageLibraryPageQuery({ pageNo: 1, pageSize: 100, keyword: '' }).then((res?: any) => {
                state.page.libList = res?.records || []
                if (state.page.libList.length && !state.page.currentLibraryId) {
                    selectLibrary(state.page.libList[0])
                }
            }).finally(() => {
                state.page.libLoading = false
            })
        }
        // 选中图库，加载其图片
        const selectLibrary = (lib) => {
            if (!lib) return
            state.page.currentLibraryId = lib.id
            loadImages()
        }
        // 图库图片列表
        const loadImages = () => {
            if (isDebugPreview) {
                state.page.list = [
                    { id: 'p1', imageName: '平台架构图.png' },
                    { id: 'p2', imageName: '系统部署图.png' },
                    { id: 'p3', imageName: '业务流程图.png' },
                    { id: 'p4', imageName: '数据流向图.png' },
                ]
                return
            }
            state.page.loading = true
            imageLibraryImagePageQuery({ libraryId: state.page.currentLibraryId, pageNo: 1, pageSize: 100 }).then((res?: any) => {
                state.page.list = res?.records || []
            }).finally(() => {
                state.page.loading = false
            })
        }
        // 图片地址：相对路径时拼接服务源
        const imgSrc = (url = '') => {
            if (!url) return ''
            if (url.startsWith('http')) return url
            const host = process.env.VUE_APP_APIHOST || ''
            if (host.startsWith('http')) {
                try {
                    return new URL(host).origin + url
                }
                catch (e) {
                    return url
                }
            }
            return url
        }
        // 单选文件（再次点击取消选中）
        const onRowClick = (item) => {
            state.page.selectedId = state.page.selectedId === item.templateId ? null : item.templateId
        }
        const getSelected = () => state.page.list.find((item: any) => item.templateId === state.page.selectedId)
        // 预览选中的素材
        const previewSelected = () => {
            const item = getSelected()
            if (!item) return
            if (isDebugPreview) {
                ElMessage.info('预览模式，未连接后端，无法预览')
                return
            }
            modal({
                title: '预览',
                templateId: item.templateId,
                component: () => import('@/views/aiDoc/template/component/review.vue'),
            })
        }
        // 插入选中的素材到编辑器
        const insertSelected = async () => {
            const item = getSelected()
            if (!item) return
            if (isDebugPreview) {
                ElMessage.info('预览模式，未连接后端，无法插入')
                return
            }
            state.page.inserting = true
            try {
                const res: any = await templateDetail(item.templateId)
                const content = res?.data?.templateContent
                if (!content) {
                    ElMessage.warning('该素材暂无内容')
                    return
                }
                emit('insertContent', content)
            }
            finally {
                state.page.inserting = false
            }
        }
        // 插入图片到编辑器（正文最后鼠标操作区域，无则插入末尾）
        const insertImage = (item) => {
            if (isDebugPreview) {
                ElMessage.info('预览模式，未连接后端，无法插入')
                return
            }
            const url = imgSrc(item.url)
            if (!url) {
                ElMessage.warning('图片地址为空')
                return
            }
            emit('insertContent', `<img src="${url}" style="max-width:100%;" alt="${item.imageName || ''}" />`, 'image')
        }
        onMounted(() => {
            if (prop.imageOnly) {
                loadLibraries()
            }
            else {
                getList()
            }
        })
        return {
            ...toRefs(state),
            folderIcon,
            getList,
            loadLibraries,
            selectLibrary,
            loadImages,
            imgSrc,
            onRowClick,
            previewSelected,
            insertSelected,
            insertImage,
        }
    },
})
</script>
<style lang="scss" scoped>
.material-panel {
    width: 100%;
    flex: 1;
    min-height: 0; // 允许收缩，内容超高时内部滚动，不顶出页签
    box-sizing: border-box;
    padding: 0 16px 16px;
    justify-content: flex-start;
    align-items: stretch;
}
.search-input {
    flex-shrink: 0;
    margin-top: 12px;
    :deep(.el-input__inner) {
        height: 36px;
    }
}
.material-body {
    flex: 1;
    min-height: 0;
    margin-top: 12px;
}
.material-footer {
    flex-shrink: 0;
    display: flex;
    justify-content: center;
    gap: 16px;
    padding-top: 12px;
    border-top: 1px solid #F2F3F5;
    .el-button {
        min-width: 96px;
        height: 36px;
        font-size: 15px;
    }
    .el-button + .el-button {
        margin-left: 0;
    }
}
.list-head {
    display: flex;
    align-items: center;
    padding: 6px 8px;
    background: #F7F8FA;
    border-radius: 6px;
    .head-dot {
        flex-shrink: 0;
        width: 8px;
        height: 8px;
        margin-left: 4px;
        background: #2B6CF6;
        border-radius: 1px;
    }
    .head-name {
        flex: 1;
        min-width: 0;
        font-size: 14px;
        font-weight: 600;
        color: #1D2129;
        text-align: center;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
}
.file-row {
    position: relative;
    display: flex;
    align-items: center;
    padding: 8px;
    border-bottom: 1px solid #F2F3F5;
    cursor: pointer;
    &.selected {
        background: #EAF1FE;
        &::before {
            content: '';
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            width: 3px;
            background: #2B6CF6;
            border-radius: 0 2px 2px 0;
        }
    }
    &:hover {
        background: #F5F8FF;
    }
    &.selected:hover {
        background: #EAF1FE;
    }
    .row-check {
        flex-shrink: 0;
        height: 18px;
        margin-right: 0;
        :deep(.el-checkbox__label) {
            display: none;
        }
    }
    .file-icon {
        flex-shrink: 0;
        margin: 0 8px;
        font-size: 18px;
        color: #F7BA1E;
    }
    .file-name {
        flex: 1;
        min-width: 0;
        font-size: 14px;
        color: #1D2129;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
}
// 图片库：左目录 + 右图片
.image-panel {
    display: flex;
    flex: 1;
    min-height: 0;
    margin-top: 12px;
    border: 1px solid #F2F3F5;
    border-radius: 6px;
    overflow: hidden;
}
.lib-list {
    width: 118px;
    min-width: 118px;
    padding: 6px;
    border-right: 1px solid #F2F3F5;
    box-sizing: border-box;
    .lib-item {
        position: relative;
        display: flex;
        align-items: center;
        padding: 7px 8px;
        border-radius: 6px;
        cursor: pointer;
        &:hover {
            background: #F5F8FF;
        }
        &.active {
            background: #EAF1FE;
            .lib-name {
                color: #2B6CF6;
            }
            &::before {
                content: '';
                position: absolute;
                left: 0;
                top: 50%;
                transform: translateY(-50%);
                width: 3px;
                height: 16px;
                background: #2B6CF6;
                border-radius: 0 2px 2px 0;
            }
        }
        .lib-icon {
            flex-shrink: 0;
            width: 14px;
            height: 14px;
            margin-right: 6px;
        }
        .lib-name {
            flex: 1;
            min-width: 0;
            font-size: 14px;
            color: #1D2129;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
    }
}
.image-body {
    // 行内 flex 容器中靠 align-stretch 定高，overflow-y 滚动；注意不能用 g-flex-1 类（其带 flex-wrap: wrap 会破坏高度约束）
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    padding: 10px;
    box-sizing: border-box;
    // 无图片时，空状态占满整个右侧区域
    :deep(.el-empty) {
        flex: 1;
        display: flex;
        flex-direction: column;
        justify-content: center;
    }
}
// 素材库/图片库列表滚动条：全局 ::-webkit-scrollbar 仅 2px 几乎不可见，这里加粗着色，明确可滚动
.material-body, .lib-list, .image-body {
    &::-webkit-scrollbar {
        width: 6px;
    }
    &::-webkit-scrollbar-thumb {
        background: #C9CDD4;
        border-radius: 3px;
    }
    &::-webkit-scrollbar-thumb:hover {
        background: #A9AEB8;
    }
}
.image-grid {
    // 禁止被 flex 父级压缩：内容超高时必须溢出由 .image-body 滚动，而不是整体压扁
    flex-shrink: 0;
    display: grid;
    grid-template-columns: repeat(2, 1fr); // 固定两列，每行2张图
    gap: 10px;
    width: 100%;
    .image-item {
        aspect-ratio: 4 / 3; // 卡片固定比例，同排等高
        border-radius: 6px;
        border: 1px solid #EBEDF3;
        overflow: hidden;
        cursor: pointer;
        background: #F2F3F5;
        &:hover {
            border-color: #2B6CF6;
        }
        img {
            display: block;
            width: 100%;
            height: 100%;
            object-fit: contain; // 完整显示不裁剪，不足部分留白
        }
        .image-placeholder {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 100%;
            height: 100%;
            padding: 8px;
            box-sizing: border-box;
            font-size: 13px;
            color: #86909C;
            text-align: center;
            background: linear-gradient(135deg, #EAF1FE 0%, #F2EDFA 100%);
        }
    }
}
</style>
