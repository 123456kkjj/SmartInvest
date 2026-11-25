<!-- 
 * 分段控制器
 * @author: izengx
 * @params: options: 分段控制器选项
 * @params: data: 当前选中的
 * @example: <segmented :options="options" v-model:data="activeTab" />
-->

<template>
    <el-segmented class="segmented-content" v-model="activeTab" :options="options" @change="changeTab" v-bind="$attrs">
        <template #default="scope">
            <div>
                <img class="icon-20" :class="scope.item.disabled && 'disabled'" :src="activeTab === scope.item.value ? scope.item.activeIcon : scope.item.icon" alt="" v-if="scope.item.icon">
                <div>{{ scope.item.label }}</div>
            </div>
        </template>
    </el-segmented>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs, watch } from 'vue'

export default defineComponent({
    props: {
        options: {
            type: Array,
            required: true,
            default: () => []
        },
        data: {
            type: [String, Number],
            required: true,
        },
        // 是否显示图标
        showIcon: {
            type: Boolean,
            default: false,
        }
    },
    setup(prop, {emit}) {
        const state = reactive({
            activeTab: undefined,
        })

        watch(() => prop.data, (newVal, oldVal) => {
            if (newVal !== oldVal) {
                state.activeTab = newVal
            }
        })
        const changeTab = (value) => {
            emit('update:data', value)
            emit('change', value)
        }
        onMounted(() => {
            state.activeTab = prop.data
        })
        return {
            ...toRefs(state),
            changeTab,
       } 
    },
})
</script>
<style lang="scss" scoped>
.segmented-content {
  --el-segmented-item-selected-color: var(--selected-color);
  --el-segmented-item-selected-bg-color: var(--selected-bg-color);
  --el-border-radius-base: 6px;
  --el-segmented-padding: 12px;
  backdrop-filter: blur(10px);

  font-size: 15px;
  line-height: 20px;
  :deep .el-segmented__item {

    padding: 8px 0;
    width: 80px;
    box-sizing: border-box;
    text-align: center;
}
}
.disabled {
    opacity: 0.4;
}
</style>
