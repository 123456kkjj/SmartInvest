<template>
    <div class="catalog-panel">
        <div class="catalog-header">
            <span class="tit">目录</span>
            <div class="icons">
                <img src="@/assets/img/aiDoc/tender/catalog_search.png" title="搜索" alt="" @click="page.showSearch = !page.showSearch" />
                <img src="@/assets/img/aiDoc/tender/catalog_up.png" title="全部收起" alt="" @click="collapseAll" />
                <img src="@/assets/img/aiDoc/tender/catalog_down.png" title="全部展开" alt="" @click="expandAll" />
                <img src="@/assets/img/aiDoc/tender/catalog_list.png" title="目录" alt="" />
            </div>
        </div>
        <el-input class="search-input" v-if="page.showSearch" v-model="page.keyword" size="small" placeholder="搜索章节" clearable />
        <div class="catalog-body" @wheel="onWheel" @scroll="closeMenu">
            <!-- 内容超出面板宽度时底部出现横向滚动条，生成按钮 sticky 固定在右侧可视区 -->
            <div class="catalog-tree">
                <catalog-node v-for="ch in filteredChapters" :key="ch.data.id" :node="ch" :level="1"
                    :loading-key="loadingKey" :expanded-keys="page.expandedKeys" :editing-key="page.editingKey"
                    @toggle="toggle" @generate="onGenerate" @rename="onRename"
                    @edit="onEdit" @editEnd="onEditEnd" @contextmenu="onContextmenu"
                    @locate="(n) => $emit('locate', n)" />
            </div>
            <el-empty v-if="!filteredChapters.length" description="暂无目录" :image-size="60" />
        </div>
        <!-- 右键操作菜单：点击遮罩/滚动/再次右键关闭 -->
        <teleport to="body">
            <div v-if="page.menu.show" class="ctx-mask" @click="closeMenu" @contextmenu.prevent="closeMenu"></div>
            <div v-if="page.menu.show" class="ctx-menu" :style="{ left: page.menu.x + 'px', top: page.menu.y + 'px' }">
                <div class="ctx-item" v-for="item in menuItems" :key="item" :class="[item === '删除' && 'danger']"
                    @click="menuAction(item)">{{ item }}</div>
            </div>
        </teleport>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, reactive, toRefs } from 'vue'
import catalogNode from './catalogNode.vue'

export default defineComponent({
    name: 'catalog',
    components: {
        catalogNode,
    },
    props: {
        // 大纲章节列表（form.outline 根节点的 children）
        data: {
            type: Array,
            default: () => []
        },
        // 正在生成中的节点id
        loadingKey: {
            type: String,
            default: ''
        },
    },
    emits: ['generate', 'rename', 'nodeAction', 'locate'],
    setup(prop, { emit }) {
        const state = reactive({
            page: {
                showSearch: false,
                keyword: '',
                expandedKeys: [] as string[], // 展开的章节id
                editingKey: '', // 标题编辑态的节点id
                menu: { show: false, x: 0, y: 0, node: null as any, level: 1 }, // 右键菜单
            },
        })
        const menuItems = ['上移', '下移', '编辑', '添加同级', '添加子级', '插入当前标题到文档', '删除']
        // Shift+滚轮 → 横向滚动（纵向滚轮默认行为不变）
        const onWheel = (e: WheelEvent) => {
            if (!e.shiftKey) return
            const el = e.currentTarget as HTMLElement
            el.scrollLeft += e.deltaY || e.deltaX
            e.preventDefault()
        }
        const toggle = (node) => {
            const id = node?.data?.id
            const idx = state.page.expandedKeys.indexOf(id)
            if (idx > -1) {
                state.page.expandedKeys.splice(idx, 1)
            } else {
                state.page.expandedKeys.push(id)
            }
        }
        // 收集全部节点id（递归）
        const collectIds = (nodes): string[] => {
            const ids: string[] = []
            ;(nodes || []).forEach((n: any) => {
                if (n?.data?.id) ids.push(n.data.id)
                ids.push(...collectIds(n?.children))
            })
            return ids
        }
        const collapseAll = () => {
            state.page.expandedKeys = []
        }
        const expandAll = () => {
            state.page.expandedKeys = collectIds(prop.data)
        }
        // 搜索过滤：章节自身或任意后代命中则保留（递归）
        const subtreeMatch = (node, keyword): boolean => {
            if (node?.data?.label?.includes(keyword)) return true
            return (node?.children || []).some((child: any) => subtreeMatch(child, keyword))
        }
        const filteredChapters = computed(() => {
            const keyword = state.page.keyword.trim()
            const list = prop.data || []
            if (!keyword) return list
            return list.filter((ch: any) => subtreeMatch(ch, keyword))
        })
        const onGenerate = (node) => {
            if (prop.loadingKey) return // 生成中，禁止并发
            emit('generate', node)
        }
        const onRename = (node, title) => {
            emit('rename', node, title)
        }
        // 标题编辑态（双击标题 / 右键菜单"编辑"）
        const onEdit = (node) => {
            state.page.editingKey = node?.data?.id || ''
        }
        const onEditEnd = () => {
            state.page.editingKey = ''
        }
        // 右键菜单：跟随鼠标位置，边界向内收拢，避免超出视口
        const onContextmenu = (node, level, e: MouseEvent) => {
            const menuW = 170
            const menuH = menuItems.length * 34 + 12
            state.page.menu = {
                show: true,
                x: Math.min(e.clientX, window.innerWidth - menuW - 8),
                y: Math.min(e.clientY, window.innerHeight - menuH - 8),
                node,
                level,
            }
        }
        const closeMenu = () => {
            state.page.menu.show = false
        }
        const menuAction = (action) => {
            const { node, level } = state.page.menu
            closeMenu()
            if (!node) return
            if (action === '编辑') {
                onEdit(node)
                return
            }
            emit('nodeAction', action, node, level)
        }
        return {
            ...toRefs(state),
            menuItems,
            onWheel,
            toggle,
            collapseAll,
            expandAll,
            filteredChapters,
            onGenerate,
            onRename,
            onEdit,
            onEditEnd,
            onContextmenu,
            closeMenu,
            menuAction,
        }
    },
})
</script>
<style lang="scss" scoped>
.catalog-panel {
    display: flex;
    flex-direction: column;
    width: 260px;
    min-width: 260px;
    height: 100%;
    background: #FFFFFF;
    border: 1px solid #E0E6F9;
    border-radius: 8px;
    box-sizing: border-box;
    overflow: hidden;
}
.catalog-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 14px;
    border-bottom: 1px solid #EBEDF3;
    .tit {
        font-size: 15px;
        font-weight: 600;
        color: #1D2129;
    }
    .icons {
        display: flex;
        align-items: center;
        img {
            width: 28px;
            height: 28px;
            margin-left: 10px;
            cursor: pointer;
        }
    }
}
.search-input {
    margin: 8px 12px 0;
    width: calc(100% - 24px);
}
.catalog-body {
    flex: 1;
    min-height: 0;
    overflow: auto; // 纵向/横向滚动（横向滚动条在底部）
    padding: 8px;
    box-sizing: border-box;
    // 加粗滚动条，便于拖动（Firefox）
    scrollbar-width: auto;
    scrollbar-color: #C4C9D4 #F2F3F7;
    // 加粗滚动条，便于拖动（Chrome/Safari/Edge）
    &::-webkit-scrollbar {
        width: 10px;
        height: 12px;
    }
    &::-webkit-scrollbar-track {
        background: #F2F3F7;
        border-radius: 6px;
    }
    &::-webkit-scrollbar-thumb {
        background: #C4C9D4;
        border-radius: 6px;
        border: 2px solid #F2F3F7;
        &:hover {
            background: #86909C;
        }
    }
}
.catalog-tree {
    width: max-content; // 按内容宽度撑开，超出时触发横向滚动
    min-width: 100%;
}
/* ===== 信鸽智投 · 目录 ===== */
.catalog-panel {
    border-color: #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 28px 50px -40px rgba(7, 86, 66, .45);
}
.catalog-header {
    border-bottom-color: #E9F7F2;
    background: linear-gradient(180deg, #FFFFFF, #F7FDFB);
    .tit { color: #0B2A24; }
}
.catalog-body {
    scrollbar-color: #BFD9D0 #F2FBF8;
    &::-webkit-scrollbar-track { background: #F2FBF8; }
    &::-webkit-scrollbar-thumb {
        background: #BFD9D0;
        border-color: #F2FBF8;
        &:hover { background: #93C8B8; }
    }
}
</style>
<!-- 右键菜单 teleport 到 body，样式需全局选择器 -->
<style lang="scss">
.ctx-mask {
    position: fixed;
    inset: 0;
    z-index: 2000;
}
.ctx-menu {
    position: fixed;
    z-index: 2001;
    min-width: 96px;
    padding: 6px 0;
    background: #FFFFFF;
    border-radius: 8px;
    box-shadow: 0px 4px 17px 0px rgba(71,88,113,0.3);
    user-select: none;
    .ctx-item {
        padding: 0 16px;
        height: 34px;
        line-height: 34px;
        font-size: 14px;
        color: #1D2129;
        white-space: nowrap;
        cursor: pointer;
        &:hover {
            background: #F0F5FE;
            color: #2B6CF6;
        }
        &.danger:hover {
            background: #FFF0F0;
            color: #F53F3F;
        }
    }
}
.ctx-menu {
    border: 1px solid #D8EEE7;
    box-shadow: 0 18px 40px -28px rgba(7, 86, 66, .4);
    .ctx-item {
        color: #123A32;
        &:hover {
            background: #ECFDF7;
            color: #00795C;
        }
    }
}
</style>
