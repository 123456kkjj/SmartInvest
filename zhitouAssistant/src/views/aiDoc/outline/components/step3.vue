<template>
    <div class="container">
        <div class="desc-box">
            <div class="tit">
                <div class="g-m-t-24 g-flex">
                    <div class="third-tit">公文摘要</div>
                </div>
            </div>
            <img class="scene-bg" :src="getThemeConfig.aiDoc.sceneBg3" alt="">
        </div>

        <div class="content">
            <g-simple-form :form="pageData.form" :inline="true" label-width="160px" class="form"
                v-model:data="form" ref="formRef"
                :view="false" :loading="page.loading" labelPosition="top"
                :rules-ref="pageData.rulesRef" :submitBtn="false" @keyEnterSubmit="nextStep"
            />

            <div class="g-flex g-flex-row-center g-m-t-20 g-m-b-40">
                <el-button @click="$emit('prevStep')">上一步</el-button>
                <el-button type="primary" @click="nextStep" :loading="page.loading">生成大纲</el-button>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import pageData from './service/step3PageService'
import { outline } from './service/api'
import getThemeConfig from '@/theme/index'
import modal, { destroyAllModals } from '@/utils/modal'
import { toTreeData } from '../../docEditor/service/editor'
export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
        step1Form: {
            type: Object,
            default: () => {}
        },
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            form: {
                outline: [],
            },
            page: {
                loading: false,
            }
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
        }, { deep: true })

        const createOutline = () => {
            state.page.loading = true

            modal({
                title: '提示',
                time: '10000',
                tips: '生成大纲中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
            })
            
            outline(state.form).then((res:any )=> {
                // let temp = toTreeData(pageData.test)
                // state.form.outline = temp
                state.form.outline = res.data.response
                emit('nextStep')
            }).finally(() => {
                state.page.loading = false
                destroyAllModals()
            })
        }
        const nextStep = () => {
            formRef.value?.validate(valid => {
                if (valid) {
                    createOutline()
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
        const initData = () => {
            (state as any).form = JSON.parse(JSON.stringify(prop.data))

            emit('update:isChangeStep', false)
        }
        onMounted(() => {
            initData()
        })
        return {
            ...toRefs(state),
            pageData,
            nextStep,
            formRef,
            getThemeConfig,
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
    padding: 60px 0 74px 68px;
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
        width: 180px;
        height: 66px;
        color: #FFFFFF;
        font-weight: 700;
        font-size: 34px;
        line-height: 34px;
        background-image: var(--aiDoc-step3-title-bg);
        background-repeat: no-repeat;
        background-size: 100% auto;
    }
    .scene-bg {
        position: absolute;
        top: 30px;
        right: 106px;
        height: 198px;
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
    padding: 32px 120px;
    box-sizing: border-box;
    background: rgba(255,255,255,0.5);
    border-radius: 14px 14px 14px 14px;
    backdrop-filter: blur(12px);
    z-index: 2;
}
.form {
    :deep .el-form-item__content {
        width: 100%;
    }
}
</style>
