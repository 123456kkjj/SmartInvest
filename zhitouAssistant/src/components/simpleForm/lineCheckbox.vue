<template>
    <ul class="flex-list">
        
        <li class="item g-flex" :class="[size, getAllCheckStatus && 'active']" :style="getItemStyle" @click="toggleAllCheck" v-if="isShowAllCheck">
            <span class="label">全部</span>
        </li>
        <li class="item g-flex" :class="[size, getActiveClass(item.value)]" :style="getItemStyle" v-for="item in options" :key="String(item)" @click="toggleCheck(item.value)">
            <img class="icon-24 g-m-r-10" :src="item.icon" alt="" v-if="item.icon">
            <span class="label" :title="item.label">{{ item.label }}</span>
        </li>
    </ul>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
export default defineComponent({
    props: {
        size: {
            type: String,
            default: 'mini', // mini小，medium中等，large大
        },
        data: {
            type: Array || String || Number,
        },
        options: {
            type: Array,
        },
        gridNumber: {
            type: Number,
            default: 0, // 0则不固定每行个数
        },
        checkboxType: {
            type: String,
            default: 'checkbox', // checkbox多选，radio单选
        },
        isShowAllCheck: {
            type: Boolean,
            default: false,
        }
    },
    setup(prop, { emit }) {
        const router = useRouter()
        const state = reactive({
            choose: [], // 多选的值
            radioChoose: '', // 单选的值
            customInputValue: '', // 自定义输入框的值
            allCheckStatus: false,
        })
        watch(() => state.choose, () => {
            const diff = JSON.stringify(prop.data) !== JSON.stringify(state.choose)
            if (diff) {
                emit('update:data', state.choose)
            }
        }, {deep: true})
        watch(() => state.radioChoose, () => {
            const diff = JSON.stringify(prop.data) !== JSON.stringify(state.radioChoose)
            if (diff) {
                emit('update:data', state.radioChoose)
            }
        }, {deep: true})
        watch(() => state.customInputValue, (newVal, oldVal) => {
            updateCustomInputFormData(newVal, oldVal)
        }, {deep: true})
        watch(() => prop.data, () => {
            let diff

            if (prop.checkboxType === 'checkbox') {
                diff = JSON.stringify(prop.data) !== JSON.stringify(state.choose)
            }
            else {
                diff = prop.data !== state.radioChoose
            }

            if (diff) {
                initData()
            }
        })
        const getAllCheckStatus = computed(() => {
            const chooseLen = state.choose.length
            const optionsLen = prop.options.length

            if (chooseLen === optionsLen) {
                return true
            }
            else if (chooseLen < optionsLen) {
                return false
            }
            else {
                return false
            }
        })
        const getActiveClass = computed(() => {
            return (value) => {
                if (prop.checkboxType === 'radio') {
                    return state.radioChoose === value && 'active'
                }
                else {
                    return state.choose.includes(value) && 'active'
                }
            }
        })
        const getItemStyle = computed(() => {
            return prop.gridNumber > 0
                ? {
                    flex: `0 0 calc(100% / ${prop.gridNumber} - 16px)`,
                }
                : {};
        })

        const updateCustomInputFormData = (newVal, oldVal) => {
            if (newVal !== oldVal) {
                const index = state.choose.findIndex(item => item === oldVal)
                if (index >= 0) {
                    if (newVal) {
                        state.choose.splice(index, 1, newVal)
                    }
                    else {
                        state.choose.splice(index, 1)
                    }
                }
                else {
                    state.choose.push(newVal)
                }
            }
        }
        const toggleCheck = (value) => {
            // 单选
            if (prop.checkboxType === 'radio') {
                state.radioChoose = value
            }
            // 多选
            else {
                const index = state.choose.findIndex(item => item === value)
                if (index >= 0) {
                    state.choose.splice(index, 1)
                }
                else {
                    state.choose.push(value)
                }
            }
        }
        const toggleAllCheck = () => {
            const allCheckStatus = getAllCheckStatus.value   
            if (allCheckStatus) {
                state.choose = []
            }
            else {
                state.choose = prop.options.map((item: any) => item.value)
            }
        }
        const initData = () => {
            if (prop.checkboxType === 'radio') {
                (state as any).radioChoose = prop.data
            }
            else {
                if (Array.isArray(prop.data)) {
                    state.choose = prop.data
                }
            }
        }

        onMounted(() => {
            initData()
        })
        return {
            ...toRefs(state),
            getItemStyle,
            toggleCheck,
            getActiveClass,
            toggleAllCheck,
            getAllCheckStatus,
        }
    },
})
</script>
<style lang="scss" scoped>
.flex-list {
    display: flex;
    flex-wrap: wrap;
    padding: 0;
    margin: 0;
    list-style: none;
}
.item {
    width: max-content;
    overflow: hidden;
    box-sizing: border-box;
    color: #535456;
    line-height: 32px;
    transition: all 0.2s ease-in-out;
    cursor: pointer;
    &.mini {
        margin-right: 16px;
        margin-bottom: 8px;
        font-size: 15px;
    }
    &.medium {
        margin-right: 32px;
        margin-bottom: 8px;
        font-size: 15px;
    }
    &.border {
        border: 2px solid transparent;
    }
    &.active {
        position: relative;
        color: #0256FF;
        overflow: visible;
        transition: all 0.2s ease-in-out;
        &::after {
            content: "";
            position: absolute;
            left: 0;
            bottom: 0px;
            width: 100%;
            height: 3px;
            background: #0256FF;
            border-radius: 16px;
        }
    }
}
.label {
    width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.custom-input-box {
    height: max-content;
}
</style>
