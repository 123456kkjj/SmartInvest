<template>
    <div class="sec-node" :style="{ marginLeft: (level - 2) * 16 + 'px' }">
        <!-- 编辑态：标题 + 撰写要点输入 -->
        <template v-if="editable">
            <div class="sec-edit-head">
                <el-input :model-value="node.data.label" class="sec-title-input" size="small" placeholder="请输入小节标题"
                    @update:model-value="(v) => $emit('updateNode', node, 'label', v)" />
                <span v-if="level < maxLevel" class="add-child-btn" @click="$emit('addChild', node, level)">
                    <img src="@/assets/img/aiDoc/tender/icon_add.png" alt="" />子章节
                </span>
                <span class="del-child-btn" @click="$emit('removeChild', node)">
                    <img src="@/assets/img/aiDoc/tender/icon_del.png" alt="" />删除
                </span>
            </div>
            <el-input class="sec-content-input" type="textarea" :autosize="{ minRows: 2 }" placeholder="请输入小节撰写要点"
                :model-value="contentText" @update:model-value="(v) => $emit('updateNode', node, 'content', v)" />
        </template>
        <!-- 只读态 -->
        <template v-else>
            <div class="sec-title" :class="['lv' + level]">{{ displayTitle }}</div>
            <div class="sec-content" v-if="contentText">{{ contentText }}</div>
        </template>
        <!-- 子章节递归 -->
        <section-node v-for="(child, ci) in node.children || []" :key="child.data.id"
            :node="child" :level="level + 1" :editable="editable" :no="`${no}.${ci + 1}`"
            @addChild="(n, l) => $emit('addChild', n, l)"
            @removeChild="(n) => $emit('removeChild', n)"
            @updateNode="(n, f, v) => $emit('updateNode', n, f, v)" />
    </div>
</template>
<script lang="ts">
import { computed, defineComponent } from 'vue'

// 第三步大纲生成：递归小节节点（章=1级，小节最深 4 级）
export default defineComponent({
    name: 'sectionNode',
    props: {
        node: {
            type: Object,
            required: true,
        },
        // 当前层级：2=章下小节，最深 4
        level: {
            type: Number,
            default: 2,
        },
        // 所属章是否处于编辑态
        editable: {
            type: Boolean,
            default: false,
        },
        // 展示编号（如 1.1 / 1.1.2），label 自带编号时不重复展示
        no: {
            type: String,
            default: '',
        },
    },
    emits: ['addChild', 'removeChild', 'updateNode'],
    setup(prop) {
        const maxLevel = 4
        const contentText = computed(() => {
            const content = prop.node?.data?.content
            return Array.isArray(content) ? content.join('\n') : ''
        })
        // 已带编号（如 1.1 xxx）直接展示，避免重复编号
        const displayTitle = computed(() => {
            const label = prop.node?.data?.label || ''
            if (/^\d+(\.\d+)+/.test(label)) return label
            return prop.no ? `${prop.no} ${label}` : label
        })
        return {
            maxLevel,
            contentText,
            displayTitle,
        }
    },
})
</script>
<style lang="scss" scoped>
.sec-node {
    margin-bottom: 12px;
}
.sec-edit-head {
    display: flex;
    align-items: center;
    margin-bottom: 6px;
    .sec-title-input {
        flex: 1;
    }
}
.add-child-btn {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    margin-left: 12px;
    font-size: 14px;
    color: #2B6CF6;
    cursor: pointer;
    img {
        width: 14px;
        height: 14px;
        margin-right: 4px;
    }
}
.del-child-btn {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    margin-left: 12px;
    font-size: 14px;
    color: #F53F3F;
    cursor: pointer;
    img {
        width: 14px;
        height: 14px;
        margin-right: 4px;
    }
}
.sec-title-input {
    :deep(.el-input__inner) {
        font-weight: 600;
        color: #1D2129;
    }
}
.sec-content-input {
    :deep(.el-textarea__inner) {
        font-size: 14px;
        color: #4E5969;
        line-height: 24px;
    }
}
.sec-title {
    font-size: 15px;
    font-weight: 600;
    color: #1D2129;
    line-height: 24px;
    &.lv3 {
        font-size: 14px;
    }
    &.lv4 {
        font-size: 14px;
        font-weight: 500;
    }
}
.sec-content {
    margin-top: 4px;
    font-size: 14px;
    color: #4E5969;
    line-height: 24px;
    white-space: pre-wrap;
}
/* ===== 信鸽智投 · 小节节点 ===== */
.add-child-btn { color: #00795C; }
.del-child-btn { color: #E2552B; }
.sec-title-input :deep(.el-input__inner) { color: #123A32; }
.sec-content-input :deep(.el-textarea__inner) { color: #5A7B73; }
.sec-title { color: #123A32; }
.sec-title.lv2 { color: #0B2A24; }
.sec-content { color: #5A7B73; }
</style>
