<template>
    <div class="w-full h-full columnFlex overflow-hidden overflow-y-auto">
        <g-simple-form :form="pageData.form" :inline="true" label-width="160px" class="form g-flex-1 overflow-hidden overflow-y-auto"
            v-model:data="form" ref="formRef"
            :view="false" :loading="page.loading" labelPosition="top"
            :rules-ref="pageData.rulesRef" :submitBtn="false"
        />

        <div class="footer">
            <el-button class="generate-btn" :loading="page.loading" @click="generate">开始生成</el-button>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import { ElMessage } from 'element-plus'
import pageData from '../service/polishPageService'
import getThemeConfig from '@/theme/index'

export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
    },
    components: {
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            page: {
                loading: false,
            },
            form: {
                add_on: {},
                requirements: [],
                style: [],
                length: '',
            },
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
        }, { deep: true })
        watch(() => prop.data, () => {
            const diff = JSON.stringify(prop.data) !== JSON.stringify(state.form)
            if (diff) {
                (state as any).form = prop.data
            }
        }, { immediate: true })

        const generate = () => {
            formRef.value.validate((valid) => {
                if (valid) {
                    submit()
                }
            })
        }
        const submit = () => {
            const data = {
                ...state.form,
                add_on: {
                    requirements: state.form.requirements,
                    style: state.form.style,
                    length: state.form.length,
                },
            }
            console.log(data)
            state.form = data

            nextTick(() => {
                emit('submit', data)
            })
        }

        onMounted(() => {
        })
        return {
            ...toRefs(state),
            pageData,
            submit,
            generate,
            formRef,
            getThemeConfig,
        }
    },
})
</script>
<style lang="scss" scoped>
// 表单样式还原设计稿
:deep(.el-form-item__label) {
    font-size: 15px;
    font-weight: 500;
    color: #1D2129;
}
:deep(.el-textarea__inner) {
    border-radius: 8px;
    border-color: #DEE3F4;
}
:deep(.el-textarea .el-input__count) {
    background: transparent;
}
// 标签选项：灰底圆角，选中蓝边蓝字
:deep(.flex-list .item) {
    background: #F2F3F7;
    border: 1px solid transparent;
    &.active {
        color: #2B6CF6;
        background: #FFFFFF;
        border-color: #2B6CF6;
    }
}
.footer {
    width: 100%;
    padding-bottom: 8px;
}
// 开始生成：通宽蓝色渐变按钮
.generate-btn {
    width: 100%;
    height: 44px;
    border: none;
    border-radius: 8px;
    font-size: 15px;
    color: #FFFFFF;
    background: linear-gradient(90deg, #4E8DFF 0%, #2B6CF6 100%);
    &:hover,
    &:focus {
        color: #FFFFFF;
        background: linear-gradient(90deg, #3D7FF5 0%, #1F5CE8 100%);
    }
}
/* ===== 信鸽智投 · 润色 ===== */
:deep(.flex-list .item) {
    background: #F3FDF9;
    border: 1px solid transparent;
    &.active {
        color: #00795C;
        background: #FFFFFF;
        border-color: #00A97F;
    }
}
.generate-btn {
    background: linear-gradient(120deg, #00795C 0%, #00A97F 52%, #19C6C6 100%);
    border-radius: 12px;
    &:hover,
    &:focus {
        background: linear-gradient(120deg, #008E6B 0%, #00B98C 52%, #2ED9C0 100%);
    }
}
</style>
