<template>
    <div class="cat-node">
        <div class="cat-row" :class="['lv' + level, hasChildren && isExpanded && 'expanded']"
            :style="{ paddingLeft: 8 + (level - 1) * 14 + 'px' }" @click="hasChildren && $emit('toggle', node)"
            @contextmenu.prevent.stop="(e) => $emit('contextmenu', node, level, e)">
            <template v-if="hasChildren">
                <img class="tri" v-if="isExpanded" src="@/assets/img/aiDoc/tender/catalog_tri_down.png" alt="" />
                <img class="tri" v-else src="@/assets/img/aiDoc/tender/catalog_tri_right.png" alt="" />
            </template>
            <span v-else class="tri tri-empty"></span>
            <!-- 标题行内编辑：双击标题或右键菜单"编辑"进入，Enter/失焦提交，Esc 取消 -->
            <el-input v-if="editing" ref="inputRef" v-model="draft" class="rename-input" size="small"
                @click.stop @keyup.enter="commitRename" @keyup.esc="cancelRename" @blur="commitRename" />
            <span v-else class="label" :title="node.data.label" @click.stop="$emit('locate', node)" @dblclick.stop="$emit('edit', node)">{{ node.data.label }}</span>
            <!-- 生成按钮固定在可视区右侧，横向滚动时保持可见，方便点击生成 -->
            <span class="row-ops">
                <span class="gen-btn" :class="[hasChildren && 'solid', loadingKey === node.data.id && 'loading']"
                    @click.stop="onGenerate">{{ loadingKey === node.data.id ? '生成中' : (hasChildren ? '批量生成' : '生成本段') }}</span>
            </span>
        </div>
        <div v-if="hasChildren" v-show="isExpanded">
            <catalog-node v-for="child in node.children" :key="child.data.id" :node="child" :level="level + 1"
                :loading-key="loadingKey" :expanded-keys="expandedKeys" :editing-key="editingKey"
                @toggle="(n) => $emit('toggle', n)" @generate="(n) => $emit('generate', n)"
                @rename="(n, t) => $emit('rename', n, t)" @edit="(n) => $emit('edit', n)"
                @editEnd="() => $emit('editEnd')" @contextmenu="(n, l, e) => $emit('contextmenu', n, l, e)"
                @locate="(n) => $emit('locate', n)" />
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, ref, watch } from 'vue'

// 第四步标书智写：递归目录节点（章=1级，子章节最深 4 级）
export default defineComponent({
    name: 'catalogNode',
    props: {
        node: {
            type: Object,
            required: true,
        },
        // 当前层级：1=章，最深 4
        level: {
            type: Number,
            default: 1,
        },
        // 正在生成中的节点id
        loadingKey: {
            type: String,
            default: '',
        },
        // 展开的节点id列表（由 catalog 统一管理，支持全部展开/收起）
        expandedKeys: {
            type: Array,
            default: () => [],
        },
        // 处于标题编辑态的节点id（双击标题或右键菜单"编辑"时由 catalog 设置）
        editingKey: {
            type: String,
            default: '',
        },
    },
    emits: ['toggle', 'generate', 'rename', 'edit', 'editEnd', 'contextmenu', 'locate'],
    setup(prop, { emit }) {
        const hasChildren = computed(() => (prop.node?.children || []).length > 0)
        const isExpanded = computed(() => (prop.expandedKeys as string[]).includes(prop.node?.data?.id))
        const onGenerate = () => {
            if (prop.loadingKey) return // 生成中，禁止并发
            emit('generate', prop.node)
        }
        // 标题行内编辑：编辑态由父级 editingKey 驱动，便于右键菜单触发
        const editing = computed(() => !!prop.editingKey && prop.editingKey === prop.node?.data?.id)
        const draft = ref('')
        const inputRef = ref()
        watch(editing, (v) => {
            if (!v) return
            draft.value = prop.node?.data?.label || ''
            nextTick(() => inputRef.value?.focus())
        })
        const commitRename = () => {
            if (!editing.value) return
            const title = draft.value.trim()
            if (title && title !== prop.node?.data?.label) emit('rename', prop.node, title)
            emit('editEnd')
        }
        const cancelRename = () => {
            emit('editEnd')
        }
        return {
            hasChildren,
            isExpanded,
            onGenerate,
            editing,
            draft,
            inputRef,
            commitRename,
            cancelRename,
        }
    },
})
</script>
<style lang="scss" scoped>
.cat-row {
    display: flex;
    align-items: center;
    padding: 7px 8px;
    border-radius: 6px;
    cursor: pointer;
    border-left: 2px solid transparent;
    transition: background 0.2s ease;
    &:hover {
        background: #F5F8FF;
    }
    &.expanded {
        border-left-color: #2B6CF6;
        background: #F0F5FE;
        > .label {
            color: #2B6CF6;
            font-weight: 600;
        }
    }
    .tri {
        width: 8px;
        height: 8px;
        margin-right: 6px;
        flex-shrink: 0;
        &.tri-empty {
            visibility: hidden;
        }
    }
    // 超出横向滚动，不截断省略
    .label {
        flex: 1;
        font-size: 14px;
        color: #1D2129;
        white-space: nowrap;
        user-select: none;
    }
    &.lv2 .label {
        font-size: 13px;
        color: #4E5969;
    }
    &.lv3 .label, &.lv4 .label {
        font-size: 13px;
        color: #4E5969;
    }
}
// 操作区 sticky 固定在滚动容器右侧，background 继承行背景（含 hover/展开态）
.row-ops {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    position: sticky;
    right: 0;
    margin-left: 8px;
    padding-left: 8px;
    background: inherit;
}
.rename-input {
    flex: 1;
    min-width: 120px;
}
.gen-btn {
    flex-shrink: 0;
    padding: 0 8px;
    height: 22px;
    line-height: 22px;
    font-size: 13px;
    color: #2B6CF6;
    border: 1px solid #2B6CF6;
    border-radius: 4px;
    cursor: pointer;
    box-sizing: border-box;
    background: #FFFFFF;
    &.solid {
        color: #FFFFFF;
        background: #2B6CF6;
    }
    &.loading {
        color: #C4C9D4;
        border-color: #C4C9D4;
        background: #F2F3F7;
        cursor: not-allowed;
    }
}
/* ===== 信鸽智投 · 目录节点 ===== */
.cat-row {
    &:hover {
        background: #F2FDF9;
    }
    &.expanded {
        border-left-color: #00A97F;
        background: #ECFDF7;
        > .label {
            color: #00795C;
        }
    }
    .label {
        color: #123A32;
    }
    &.lv2 .label,
    &.lv3 .label,
    &.lv4 .label {
        color: #5A7B73;
    }
}
.gen-btn {
    color: #00795C;
    border-color: #00A97F;
    border-radius: 7px;
    &.solid {
        background: linear-gradient(120deg, #00795C, #00A97F 55%, #19C6C6);
        border-color: transparent;
    }
}
</style>
