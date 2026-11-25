<template>
    <div class="container">
        <div class="desc-box">
            <div class="tit">
                <div>请简要告诉我</div>
                <div class="g-m-t-24 g-flex">
                    <span class="second-tit">您想要生成的</span>
                    <div class="third-tit">报告主题及摘要</div>
                </div>
            </div>
            <img class="scene-bg" src="@/assets/img/aiDoc/scene_bg_2.png" alt="">
        </div>

        <div class="content">
            <g-simple-form :form="pageData.form" :inline="true" label-width="160px" class="form"
                v-model:data="form" ref="formRef"
                :view="false" :loading="page.loading" labelPosition="top" 
                :rules-ref="pageData.rulesRef" :submitBtn="false" @keyEnterSubmit="nextStep"
            />

            <div class="g-flex g-flex-row-center g-m-t-20 g-m-b-40">
                <el-button @click="$emit('prevStep')">上一步</el-button>
                <el-button type="primary" @click="nextStep" :loading="page.loading">生成摘要</el-button>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onBeforeMount, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import pageData from './service/step2PageService'
import { summary } from './service/api'
import modal, { destroyAllModals } from '@/utils/modal'

export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
        isChangeStep: {
            type: Boolean,
        },
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            form: {
                summary: '',
                keywords: [],
            },
            page: {
                loading: false,
            }
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
        }, { deep: true })

        const createSummary = () => {
            const data = {
                ...state.form,
            }
            state.page.loading = true

            modal({
                title: '提示',
                time: '10000',
                tips: '生成摘要中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
            })

            summary(data).then(res => {
                state.form.summary = res.data.content
                emit('nextStep')
            }).finally(() => {
                state.page.loading = false
                destroyAllModals()
            })
        }
        const nextStep = () => {
            formRef.value?.validate(valid => {
                if (valid) {
                    createSummary()
                }
            })
        }
        const valid = (cb) => {
            formRef.value?.validate(valid => {
                if (valid) {
                    cb(valid)
                }
            })
        }
        const onSuffixBtnClick = () => {
            state.form.keywords.push(1)
            state.form.keywords.push(2)
            state.form.keywords.push(3)
        }

        const initData = () => {
            (state as any).form = {
                ...prop.data,
                keywords: prop.data.keywords || [],
            }

            emit('update:isChangeStep', false)
        }

        onBeforeMount(() => {
            const i = pageData.form.findIndex(item => item.prop === 'keywords')
            pageData.form[i].onSuffixBtnClick = onSuffixBtnClick
        })
        onMounted(() => {
            initData()
        })
        return {
            ...toRefs(state),
            pageData,
            nextStep,
            formRef,
            valid,
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    width: 100%;
    max-width: 1200px;
    margin: 60px auto 40px;
    background: var(--aiDoc-step2-bg);
    border-radius: 20px 20px 20px 20px;
}
.desc-box {
    position: relative;
    padding: 48px 0 50px 48px;
    .tit {
        font-weight: 700;
        font-size: 42px;
        color: #3D3D3D;
        line-height: 60px;
    }
    .second-tit {
        font-weight: 700;
        font-size: 32px;
        color: #3D3D3D;
        line-height: 32px;
    }
    .third-tit {
        margin-left: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        width: 224px;
        height: 58px;
        font-weight: 700;
        font-size: 26px;
        color: #FFFFFF;
        line-height: 26px;
        background-image: var(--aiDoc-step2-title-bg);
        background-repeat: no-repeat;
        background-size: 100% auto;
    }
    .scene-bg {
        position: absolute;
        top: 36px;
        right: 68px;
        height: 256px;
        z-index: 1;
    }
}
.desc {
    max-width: 580px;
    font-size: 15px;
    color: #78797B;
    line-height: 24px;
}
.content {
    position: relative;
    padding: 24px 120px;
    box-sizing: border-box;
    background: rgba(255,255,255,0.5);
    border-radius: 14px 14px 14px 14px;
    backdrop-filter: blur(12px);
    z-index: 2;
}
.form {
    min-height: 240px;
    :deep .el-form-item__content {
        width: 100%;
    }
}
</style>
