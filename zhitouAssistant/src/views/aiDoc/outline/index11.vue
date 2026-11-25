<template>
    <div class="outline-bg columnFlex">
        <div class="step-box" :class="[page.activeStep === 'step4' && 'step-box-4']">
            <g-step class="step" :steps="page.steps" v-model:activeValue="page.activeStep" @changeStep="changeStep"></g-step>
        </div>
        <div class="content">
            <step1 v-model:isChangeStep="page.isChangeStep" v-model:data="form" @nextStep="changeStep('step2')" v-if="page.activeStep === 'step1'" ref="step1Ref"></step1>
            <step2 v-model:isChangeStep="page.isChangeStep" v-model:data="form" @prevStep="changeStep('step1')" @nextStep="changeStep('step3')" v-if="page.activeStep === 'step2'" ref="step2Ref"></step2>
            <step3 v-model:isChangeStep="page.isChangeStep" v-model:data="form" @prevStep="changeStep('step2')" @nextStep="changeStep('step4')" v-if="page.activeStep === 'step3'" ref="step3Ref"></step3>
            <step4 v-model:isChangeStep="page.isChangeStep" v-model:data="form" @prevStep="changeStep('step3')" @nextStep="changeStep('step5')" v-else-if="page.activeStep === 'step4'" ref="step4Ref"></step4>
            <step5 v-model:isChangeStep="page.isChangeStep" v-model:data="form" @prevStep="changeStep('step4')" @nextStep="submit" v-model:fileList="page.fileList" v-else-if="page.activeStep === 'step5'" ref="step5Ref"></step5>
        </div>
    </div>    
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, ref, toRefs } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import step1 from './components/step1.vue'
import step2 from './components/step2.vue'
import step3 from './components/step3.vue'
import step4 from './components/step4.vue'
import step5 from './components/step5.vue'
import getThemeConfig from '@/theme/index'

export default defineComponent({
    components: {
        step1,
        step2,
        step3,
        step4,
        step5,
    },
    setup() {
        const step1Ref = ref()
        const step2Ref = ref()
        const step3Ref = ref()
        const step4Ref = ref()
        const step5Ref = ref()
        const router = useRouter()
        const state = reactive({
            page: {
                activeStep: 'step1',
                steps: [
                    { label: '写作场景', value: 'step1' },
                    { label: '基础信息', value: 'step2' },
                    { label: '摘要信息', value: 'step3' },
                    { label: '大纲信息', value: 'step4' },
                    { label: '参考文档', value: 'step5' },
                ],
                isChangeStep: false, // 切换步骤时，激活，直至完成渲染

                fileList: [], // 暂存step5的文件信息
            },
            form: {
                docId: '',
            }
        })

        const changeStep = (step) => {
            if (state.page.activeStep === 'step1') {
                step1Ref?.value?.valid((res) => {
                    toStep(step)
                })
            }
            else if (state.page.activeStep === 'step2') {
                step2Ref?.value?.valid((res) => {
                    toStep(step)
                })
            }
            else if (state.page.activeStep === 'step3') {
                step3Ref?.value?.valid((res) => {
                    toStep(step)
                })
            }
            else {
                toStep(step)
            }
        }
        const toStep = (step) => {
            state.page.isChangeStep = true
            state.page.activeStep = step
        }
        const submit = () => {
            sessionStorage.setItem('aiDocForm', JSON.stringify(state.form))
            router.push({
                path: '/aiDoc/docEditor',
            })
        }
        onMounted(() => {
            
        })
        return {
            ...toRefs(state),
            changeStep,
            submit,
            getThemeConfig,
            step1Ref,
            step2Ref,
            step3Ref,
            step4Ref,
            step5Ref,
        }
    },
})
</script>
<style lang="scss" scoped>
.outline-bg{
    width: 100%;
    height: 100%;
    background-image: var(--aiDoc-container-bg);
    background-repeat: no-repeat;
    background-size: cover;
    background-position: center center;
}
.step-box {
    margin: 56px auto 20px;
    transition: all 0.3s ease-in-out;
    &.step-box-4 {
        width: 100%;
        margin: 0 auto;
        padding: 10px 0;
        border-bottom: 1px solid #DEDFE2;
        background: #fafbfc;
    }
    .step {
        width: 1000px;
    }
}
.content {
    flex: 1;
    width: 100%;
    overflow: hidden;
    overflow-y: auto;
}
</style>
