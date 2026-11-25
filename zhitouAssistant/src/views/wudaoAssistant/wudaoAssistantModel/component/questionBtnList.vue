<template>
    <li class="item" @click="$emit('copy')">
        <el-icon class="icon-12 g-m-r-4"><CopyDocument /></el-icon>
        <span>复制</span>
    </li>
    <li class="item" @click="$emit('edit')">
        <el-icon class="icon-12 g-m-r-4"><Edit /></el-icon>
        <span>编辑</span>
    </li>
    <li class="item" @click="$emit('reWrite')">
        <el-icon class="icon-12 g-m-r-4"><RefreshRight /></el-icon>
        <span>重新生成</span>
    </li>
</template>

<script>
import { toRefs, reactive, watch, provide, inject, onMounted, computed, nextTick, onBeforeMount, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import store from '@/store'
import { ElMessage } from "element-plus"
import { deepCopy } from '@/utils/index'

export default {
    props: {
    },
    components: {},
    emits: ['copy', 'edit', 'reWrite'],
    setup(prop, { emit }) {
        const state = reactive({
        })

        onMounted(() => {
        })
        onBeforeMount(async () => {
        })

        return {
            ...toRefs(state),
        }
    },
}
</script>

<style lang="scss" scoped>
.item {
    display: flex;
    padding: 6px 12px;
    margin-right: 10px;
    background: #FFF;
    border-radius: 12px;
    cursor: pointer;
    &.disabled {
        cursor: not-allowed;
    }
}
</style>