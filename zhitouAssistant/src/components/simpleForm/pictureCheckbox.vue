<template>
    <ul class="flex-list">
        <!-- 选项 -->
        <li class="item" :class="[size, borderShow && 'border', getActiveClass(item.value)]" :style="getItemStyle" v-for="item in options" :key="String(item)" @click="toggleCheck(item.value)">
            
            <!-- 大图片 -->
            <div class="picture-box">
                <div class="show-picture">
                    <el-icon v-bind="item" v-if="item.elementIcon"><component :is="item.elementIcon"></component></el-icon>
                    <img class="img" :src="item.icon" alt="" v-else-if="item.icon">

                    <el-icon class="zoom-in" @click="view(item)" v-if="!item.disabledZoomIn"><ZoomIn /></el-icon>
                </div>
                <div class="label" :title="item.label">{{ item.label }}</div>
            </div>

        </li>

        <!-- 输入 -->
        <li class="custom-input-box g-flex" :class="[size, borderShow && 'border']" :style="getItemStyle" v-if="showCustomInput">
            <el-input :placeholder="customInputPlaceholder" v-model="customInputValue"></el-input>
        </li>
    </ul>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
export default defineComponent({
    props: {
        size: {
            type: String,
            default: 'medium', // mini小，medium中等，large大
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
        // 是否显示边框
        borderShow: {
            type: Boolean,
            default: false,
        },
        checkboxType: {
            type: String,
            default: 'checkbox', // checkbox多选，radio单选
        },
        showCustomInput: {
            type: Boolean,
            default: false,
        },
        customInputPlaceholder: {
            type: String,
            default: '自定义内容',
        }
    },
    setup(prop, { emit }) {
        const router = useRouter()
        const state = reactive({
            choose: [], // 多选的值
            radioChoose: '', // 单选的值
            customInputValue: '', // 自定义输入框的值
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
        const view = (item) => {
            console.log('1')
            emit('zoomInCallback', item)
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
            view,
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
    line-height: 22px;
    transition: all 0.2s ease-in-out;
    background: #F4F6FF;
    border-radius: 6px;
    cursor: pointer;
    &.mini {
        margin-right: 8px;
        margin-bottom: 8px;
        font-size: 15px;
    }
    &.medium {
        margin-right: 16px;
        margin-bottom: 16px;
        font-size: 16px;
    }
    &.border {
        border: 2px solid transparent;
    }
    &.active {
        color: var(--primary-color);
        background: var(--primary-bg-0_1);
        border-color: var(--primary-color);
    }
}
.label {
    max-width: 132px;
    width: 100%;
    height: 22px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.custom-input-box {
    height: max-content;
}
.picture-box {
    padding: 20px 24px;
    box-sizing: border-box;
    text-align: center;
    .label {
        margin-top: 10px;
    }
}
.show-picture {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 132px;
    height: 160px;
    border-radius: 8px;
    background: #FFF;
    object-fit: cover;
    .img {
        max-width: 100%;
        max-height: 100%;
        object-fit: cover;
    }
}
.zoom-in {
    position: absolute;
    top: 10px;
    right: 10px;
    color: #535456;
}
</style>
