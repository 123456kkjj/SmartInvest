<template>
    <el-dialog v-model="visible" title="选择素材" width="560px" class="lib-dialog" :close-on-click-modal="false" append-to-body>
        <div class="modal-card">
            <div class="ms-tip">{{ tipText }}</div>
            <el-tabs v-model="activeTab">
                <!-- 商务素材 -->
                <el-tab-pane label="商务素材" name="material">
                    <el-input class="ms-search" v-model="keyword" placeholder="输入名称搜索" clearable @change="getMaterialList">
                        <template #suffix>
                            <el-icon @click="getMaterialList"><Search /></el-icon>
                        </template>
                    </el-input>
                    <div class="ms-list" v-loading="materialLoading">
                        <div class="ms-row" v-for="item in materialList" :key="item.templateId"
                            :class="[materialIds.includes(item.templateId) && 'selected']"
                            @click="toggleMaterial(item)">
                            <el-checkbox class="row-check" :model-value="materialIds.includes(item.templateId)" @click.stop @change="toggleMaterial(item)" />
                            <el-icon class="file-icon"><Document /></el-icon>
                            <span class="ms-name" :title="item.templateName">{{ item.templateName }}</span>
                        </div>
                        <el-empty v-if="!materialLoading && !materialList.length" description="暂无数据" :image-size="60" />
                    </div>
                </el-tab-pane>
                <!-- 知识库 -->
                <el-tab-pane label="知识库" name="knowledge">
                    <div class="ms-tree">
                        <el-tree v-if="visible" ref="treeRef" lazy show-checkbox node-key="id" :props="treeProps" :load="loadKnowledgeNode"
                            :default-expand-all="false" @check="onKnowledgeCheck">
                            <template #default="{ data }">
                                <span class="ms-node">
                                    <img class="ms-node-icon" src="@/assets/img/file/folder.png" alt="" v-if="data.nodeType === 1" />
                                    <img class="ms-node-icon" :src="getFileIcon(data.nodeName)" alt="" v-else />
                                    <span class="ms-node-name" :title="data.nodeName">{{ data.nodeName }}</span>
                                </span>
                            </template>
                        </el-tree>
                    </div>
                </el-tab-pane>
                <!-- 图片库 -->
                <el-tab-pane label="图片库" name="image">
                    <el-select class="img-lib-select" v-model="currentLibraryId" placeholder="选择图库" @change="getImageList">
                        <el-option v-for="lib in libraries" :key="lib.id" :label="lib.libraryName" :value="lib.id" />
                    </el-select>
                    <div class="img-grid" v-loading="imageLoading">
                        <div class="img-card" v-for="img in imageList" :key="img.id || img.url"
                            :class="{ selected: isImageSelected(img) }" @click="toggleImage(img)">
                            <img class="img-thumb" :src="imgSrc(img.url)" :alt="img.imageName" />
                            <span class="img-name" :title="img.imageName">{{ img.imageName }}</span>
                        </div>
                        <el-empty v-if="!imageLoading && !imageList.length" description="暂无图片" :image-size="60" />
                    </div>
                </el-tab-pane>
            </el-tabs>
        </div>
        <template #footer>
            <div class="modal-footer">
                <span class="sel-count">已选 {{ selectedCount }} 项</span>
                <el-button type="primary" @click="onConfirm">{{ confirmText }}</el-button>
                <el-button @click="visible = false">取消</el-button>
            </div>
        </template>
    </el-dialog>
</template>
<script lang="ts">
import { computed, defineComponent, reactive, ref, toRefs } from 'vue'
import { templatePageQuery } from '@/views/aiDoc/template/service/api'
import { knowledgeGetList } from '@/views/aiDoc/knowledge/service/api'
import { imageLibraryPageQuery, imageLibraryImagePageQuery } from '@/views/aiDoc/pictures/service/api'
import { getFileIcon } from '@/utils/index'
import { Search, Document } from '@element-plus/icons-vue'

export default defineComponent({
    name: 'materialSelect',
    components: { Search, Document },
    emits: ['confirm'],
    setup(prop, { emit }) {
        const treeRef = ref()
        const state = reactive({
            visible: false,
            activeTab: 'material',
            smartFill: false, // 智能填写模式（由选中文案的快捷菜单进入）
            node: null as any, // 当前要抽取的目录节点
            // 商务素材
            keyword: '',
            materialLoading: false,
            materialList: [] as any[],
            materialIds: [] as any[], // 多选
            // 知识库
            knowledgeIds: [] as any[], // 勾选节点（含文件夹）id
            treeProps: {
                label: 'nodeName',
                isLeaf: (data: any) => data.nodeType !== 1,
            },
            // 图片库
            libraries: [] as any[],
            currentLibraryId: '' as any,
            imageLoading: false,
            imageList: [] as any[],
            images: [] as any[], // 多选的图片对象 { id, url, imageName }
        })
        const nodeLabel = computed(() => state.node?.data?.label || '')
        const selectedCount = computed(() => state.materialIds.length + state.knowledgeIds.length + state.images.length)
        // 提示文案与确认按钮：默认"从原文档抽取"模式；智能填写模式（选中文案回填）文案不同
        const tipText = computed(() => state.smartFill
            ? `将对所选文案「${nodeLabel.value}」与所选素材一起交由智能体回填处理；素材支持多选，也可不选`
            : `将按标题「${nodeLabel.value}」从原文档抽取对应内容，与所选素材一起交由智能体填充处理；素材支持多选，也可不选`)
        const confirmText = computed(() => state.smartFill ? '智能填写' : '开始抽取')

        // ============ 商务素材（多选） ============
        const getMaterialList = () => {
            state.materialLoading = true
            templatePageQuery({ pageNo: 1, pageSize: 100, keyword: state.keyword || undefined }).then((res?: any) => {
                state.materialList = res?.records || []
            }).finally(() => {
                state.materialLoading = false
            })
        }
        const toggleMaterial = (item) => {
            const idx = state.materialIds.indexOf(item.templateId)
            if (idx === -1) state.materialIds.push(item.templateId)
            else state.materialIds.splice(idx, 1)
        }

        // ============ 知识库（懒加载树，多选） ============
        // 与知识库列表一致：parentId=-1 为根目录，文件夹（nodeType=1）下懒加载其子文件
        const loadKnowledgeNode = (node, resolve) => {
            const parentId = node.level === 0 ? -1 : node.data.id
            knowledgeGetList({ parentId, fileName: null }).then((res: any) => {
                const list = res.data || []
                const folder = list.filter(item => item.nodeType === 1)
                const file = list.filter(item => item.nodeType === 2)
                resolve([...folder, ...file])
            }).catch(() => {
                resolve([])
            })
        }
        const onKnowledgeCheck = () => {
            state.knowledgeIds = treeRef.value?.getCheckedKeys() || []
        }

        // ============ 图片库（图库 → 图片网格，多选） ============
        const getLibraries = () => {
            imageLibraryPageQuery({ pageNo: 1, pageSize: 100 }).then((res?: any) => {
                state.libraries = res?.records || res?.data?.records || []
                if (state.libraries.length && !state.currentLibraryId) {
                    state.currentLibraryId = state.libraries[0].id
                    getImageList()
                }
            })
        }
        const getImageList = () => {
            if (!state.currentLibraryId) return
            state.imageLoading = true
            imageLibraryImagePageQuery({ libraryId: state.currentLibraryId, pageNo: 1, pageSize: 100 }).then((res?: any) => {
                state.imageList = res?.records || res?.data?.records || []
            }).finally(() => {
                state.imageLoading = false
            })
        }
        // 相对路径图片拼接服务源（与图片库页面一致）
        const imgSrc = (url = '') => {
            if (!url || url.startsWith('http')) return url
            try {
                const host = process.env.VUE_APP_APIHOST || ''
                if (host.startsWith('http')) return new URL(host).origin + url
            } catch (e) { /* ignore */ }
            return url
        }
        const isImageSelected = (img) => state.images.some(i => (i.id || i.url) === (img.id || img.url))
        const toggleImage = (img) => {
            const idx = state.images.findIndex(i => (i.id || i.url) === (img.id || img.url))
            if (idx === -1) state.images.push(img)
            else state.images.splice(idx, 1)
        }

        const open = (node, opts: any = {}) => {
            state.node = node
            state.smartFill = !!opts.smartFill
            state.visible = true
            state.activeTab = 'material'
            state.keyword = ''
            state.materialIds = []
            state.knowledgeIds = []
            state.images = []
            state.currentLibraryId = ''
            state.imageList = []
            getMaterialList()
            getLibraries()
        }
        // 确认：三类素材的勾选结果一起上抛（可多选或不选）
        const onConfirm = () => {
            state.visible = false
            emit('confirm', state.node, {
                materialIds: [...state.materialIds],
                knowledgeIds: [...state.knowledgeIds],
                images: [...state.images],
            })
        }
        return {
            ...toRefs(state),
            treeRef,
            nodeLabel,
            selectedCount,
            tipText,
            confirmText,
            getMaterialList,
            toggleMaterial,
            loadKnowledgeNode,
            onKnowledgeCheck,
            getLibraries,
            getImageList,
            imgSrc,
            isImageSelected,
            toggleImage,
            open,
            onConfirm,
            getFileIcon,
        }
    },
})
</script>
<style lang="scss" scoped>
.ms-tip {
    margin-bottom: 12px;
    font-size: 14px;
    color: #4E5969;
    line-height: 20px;
}
.ms-search {
    margin-bottom: 12px;
}
.ms-list {
    max-height: 320px;
    overflow-y: auto;
    border: 1px solid #EBEDF3;
    border-radius: 8px;
    padding: 4px 8px;
    box-sizing: border-box;
}
.ms-row {
    position: relative;
    display: flex;
    align-items: center;
    padding: 8px;
    border-bottom: 1px solid #F2F3F5;
    cursor: pointer;
    &:last-child {
        border-bottom: none;
    }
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
    .ms-name {
        flex: 1;
        min-width: 0;
        font-size: 14px;
        color: #1D2129;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
}
.ms-tree {
    max-height: 360px;
    overflow-y: auto;
    border: 1px solid #EBEDF3;
    border-radius: 8px;
    padding: 8px;
    box-sizing: border-box;
}
.ms-node {
    display: flex;
    align-items: center;
    min-width: 0;
    .ms-node-icon {
        width: 14px;
        height: 14px;
        margin-right: 6px;
        flex-shrink: 0;
    }
    .ms-node-name {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 14px;
        color: #1D2129;
    }
}
.img-lib-select {
    width: 100%;
    margin-bottom: 12px;
}
.img-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 8px;
    max-height: 320px;
    overflow-y: auto;
    border: 1px solid #EBEDF3;
    border-radius: 8px;
    padding: 8px;
    box-sizing: border-box;
    .img-card {
        border: 2px solid transparent;
        border-radius: 6px;
        overflow: hidden;
        cursor: pointer;
        &.selected {
            border-color: #2B6CF6;
        }
        &:hover {
            border-color: #A8C3FA;
        }
        .img-thumb {
            width: 100%;
            height: 72px;
            object-fit: cover;
            display: block;
            background: #F2F3F5;
        }
        .img-name {
            display: block;
            font-size: 13px;
            color: #4E5969;
            padding: 4px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
    }
}
.sel-count {
    font-size: 14px;
    color: #4E5969;
    margin-right: 16px;
}
</style>
<!-- 弹窗 teleport 到 body，外壳样式需用全局选择器（与新增图库 lib-dialog 一致） -->
<style lang="scss">
.el-dialog.lib-dialog {
    border-radius: 12px;
    overflow: hidden;
    background:
        linear-gradient(180deg, rgba(255, 255, 255, .55), rgba(255, 255, 255, .72)),
        url('~@/assets/img/brand/xinge-pigeon.svg') no-repeat right -10px bottom -14px / 170px auto,
        linear-gradient(180deg, #F1FBF7 0%, #FBFEFC 100%);

    .el-dialog__header {
        padding: 16px 20px 12px;
        margin-right: 0;
    }

    .el-dialog__title {
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
    }

    .el-dialog__body {
        padding: 0 16px 16px;
    }

    // global.scss 将 .el-tabs 高度固定为 32px，会把页签内容区压成 0，这里还原
    .el-tabs {
        height: auto;
    }

    .el-dialog__footer {
        padding: 4px 16px 20px;
    }

    .el-button--default {
        background: transparent;
    }

    .modal-card {
        background: #FFF;
        border-radius: 8px;
        padding: 24px 20px 16px;
    }
    .modal-footer {
        display: flex;
        justify-content: center;
        align-items: center;
    }
}
</style>
