<template>
    <div class="outline-bg columnFlex">
        <div class="step-box" :class="[page.activeStep === 'step3' && 'step-box-4']">
            <g-step class="step" direction="vertical" :steps="page.steps" v-model:activeValue="page.activeStep" @changeStep="changeStep"></g-step>
        </div>
        <div class="content" :class="[page.activeStep === 'step3' && 'content-4']">
            <!-- 刷新后先恢复上次编辑进度（步骤/文件/抽取结果/大纲），避免回到第一步重新上传 -->
            <div class="wizard-restoring" v-if="!page.activeStep">
                <el-icon class="is-loading"><Loading /></el-icon>
                <span>正在恢复上次编辑进度…</span>
            </div>
            <step1 v-model:isChangeStep="page.isChangeStep" v-model:data="form" v-model:fileList="page.fileList"  @nextStep="changeStep('stepExtract')" v-else-if="page.activeStep === 'step1'" ref="step1Ref"></step1>
            <!-- <step2 v-model:isChangeStep="page.isChangeStep" v-model:data="form" @prevStep="changeStep('step1')" @nextStep="changeStep('step3')" v-if="page.activeStep === 'step2'" ref="step2Ref"></step2> -->
            <!-- <step3 v-model:isChangeStep="page.isChangeStep" v-model:data="form" @prevStep="changeStep('step2')" @nextStep="changeStep('step4')" v-if="page.activeStep === 'step3'" ref="step3Ref"></step3> -->
            <stepExtract v-model:isChangeStep="page.isChangeStep" v-model:data="form" :fileList="page.fileList" @nextStep="changeStep('step2')" v-else-if="page.activeStep === 'stepExtract'" ref="stepExtractRef"></stepExtract>
            <stepOutline v-model:isChangeStep="page.isChangeStep" v-model:data="form" :fileList="page.fileList" @nextStep="changeStep('step3')" v-else-if="page.activeStep === 'step2'" ref="stepOutlineRef"></stepOutline>
            <step6 v-model:isChangeStep="page.isChangeStep" v-model:data="form" :menuCollapsed="menuCollapsed" :showCatalog="true" @prevStep="changeStep('step2')" @nextStep="submit" v-model:fileList="page.fileList" v-else-if="page.activeStep === 'step3'" ref="step5Ref"></step6>
        </div>
        <!-- 第四步：左下角侧边菜单收缩开关 -->
        <div class="menu-toggle" v-if="page.activeStep === 'step3'" @click="toggleMenu">
            <el-icon class="menu-toggle-icon"><Expand v-if="menuCollapsed" /><Fold v-else /></el-icon>
            <span>{{ menuCollapsed ? '展开菜单' : '收起菜单' }}</span>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onBeforeUnmount, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import store from '@/store'
import step1 from './components/step1.vue'
// import step2 from './components/step2.vue'
// import step3 from './components/step3.vue'
import stepExtract from './components/stepExtract.vue'
import stepOutline from './components/stepOutline.vue'
// import step4 from './components/step4.vue' // 旧版脑图大纲，已被 stepOutline 替代
// import step5 from './components/step5.vue'
import step6 from '../../aiDoc/docEditor/index.vue'
import getThemeConfig from '@/theme/index'
import { loadDraftMeta, loadDraftBlob, saveWizardState, loadWizardState } from './components/service/draftStore'

export default defineComponent({
    components: {
        step1,
        // step2,
        // step3,
        stepExtract,
        stepOutline,
        // step4,
        // step5,
        step6
    },
    name:'outline',
    setup() {
        const step1Ref = ref()
        const step2Ref = ref()
        const step3Ref = ref()
        const stepExtractRef = ref()
        const stepOutlineRef = ref()
        const step4Ref = ref()
        const step5Ref = ref()
        const router = useRouter()
        const route = useRoute()
        const state = reactive({
            page: {
                activeStep: '', // 空值表示恢复中，恢复完成后才渲染对应步骤（刷新后停留在上次步骤）
                // steps: [
                //     { label: '写作场景', value: 'step1' },
                //     { label: '基础信息', value: 'step2' },
                //     { label: '摘要信息', value: 'step3' },
                //     { label: '大纲信息', value: 'step4' },//第二部生成大纲
                //     { label: '参考文档', value: 'step5' }, //第一步上传的  有最后一部
                // ],
                steps: [
                    { label: '招标文件解析', value: 'step1', sub: '收 标' },
                    { label: '关键信息抽取', value: 'stepExtract', sub: '识 标' },
                    { label: '大纲生成', value: 'step2', sub: '拟 标' },//第二部生成大纲
                    { label: '标书智写', value: 'step3', sub: '送 标' }, //第一步上传的  有最后一部
                ],
                isChangeStep: false, // 切换步骤时，激活，直至完成渲染

                fileList: [], // 暂存step5的文件信息
            },
            form: {
                docId: '',
                title: '',
                summary: '',//摘要信息
                tenderFileName: '',// 当前招标文件名，恢复草稿时回填，避免重复解析
                parseText: '',// MinerU 解析出的招标文件全文，供关键信息抽取/大纲生成使用
                parseBlocks: [],// MinerU content_list 结构化块，供"从原文档抽取"按标题层级精确截取
            }
        })

        // 缓存表单到 sessionStorage：剔除 parseText/parseBlocks（解析全文与结构化块较大），避免超出 5MB 限额导致写缓存异常
        const cacheForm = () => {
            const { parseText, parseBlocks, ...rest } = state.form as any
            sessionStorage.setItem('aiDocForm', JSON.stringify(rest))
        }
        const changeStep = (step) => {
            if (!['step1', 'stepExtract', 'step2', 'step3'].includes(step)) return
            console.log('changeStep----',step);
            if (state.page.activeStep === 'step1') {
                toStep(step)
            }
            else if (state.page.activeStep === 'step2') {
                // step4Ref?.value?.valid((res) => { //生成大纲后
                    cacheForm()

                    toStep(step)
                // })
            }
            else if (state.page.activeStep === 'step3') {
                // step5Ref?.value?.valid((res) => {
                    toStep(step)
                // })
            }
            else {
                toStep(step)
            }
        }
        const toStep = (step) => {
            state.page.isChangeStep = true
            state.page.activeStep = step
            // 同步 URL 的 step，避免用户点“上一步”后刷新又跳回上一步
            const query = { ...route.query }
            if (step === 'step1') {
                delete query.step
            } else {
                query.step = step
            }
            router.replace({ path: route.path, query }).catch(() => {})
        }
        const submit = () => {
            cacheForm()
            router.push({
                path: '/aiDoc/docEditor',
            })
        }
        // 左侧菜单收起状态（全局）
        const menuCollapsed = computed(() => store.getters.isMenuCollapse)
        // 切换侧边菜单收缩状态
        const toggleMenu = () => {
            store.commit('others/updateDict', { name: 'isMenuCollapse', value: !menuCollapsed.value })
        }
        // 第四步标书智写：默认收起侧边菜单，其余步骤展开
        const setMenuByStep = (step) => {
            store.commit('others/updateDict', { name: 'isMenuCollapse', value: step === 'step3' })
        }
        // ===== 向导进度持久化：刷新后回到上次步骤，并恢复文件/抽取/大纲，不用重新上传 =====
        const WIZARD_STEPS = ['step1', 'stepExtract', 'step2', 'step3']
        let wizardReady = false
        let wizardTimer: any = null
        // 保存当前进度快照（剔除 parseText/parseBlocks，这两项随文件草稿单独保存）
        const saveWizard = () => {
            if (!wizardReady || !WIZARD_STEPS.includes(state.page.activeStep)) return
            const { parseText, parseBlocks, ...rest } = state.form as any
            saveWizardState({ activeStep: state.page.activeStep, form: rest })
                .catch(e => console.warn('[wizard] 保存向导进度失败', e))
        }
        const scheduleSaveWizard = () => {
            if (!wizardReady) return
            clearTimeout(wizardTimer)
            wizardTimer = setTimeout(saveWizard, 600)
        }
        // 恢复上次进度：query.step 优先 → 向导快照记录的步骤 → 第一步。
        // 应用内去模型配置/模板库/我的文档再返回时，必须继续上次工作，不能在重新进入时清空。
        const restoreWizard = async () => {
            let wizard: any = null
            try {
                wizard = await loadWizardState()
            } catch (e) {
                console.warn('[wizard] 读取向导进度失败', e)
            }
            let targetStep = String(route.query.step || '')
            if (!WIZARD_STEPS.includes(targetStep)) targetStep = ''
            if (!targetStep && WIZARD_STEPS.includes(wizard?.activeStep)) targetStep = wizard.activeStep
            if (!targetStep) targetStep = 'step1'
            // 表单结果：向导快照优先，缺失字段用旧的 sessionStorage 缓存兜底
            const cachedForm = (() => {
                try {
                    return JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
                } catch (e) {
                    return {}
                }
            })()
            state.form = { ...state.form, ...cachedForm, ...(wizard?.form || {}) }
            // 目标不是第一步时 step1 不会挂载，由向导恢复文件与解析全文，避免提示重新上传
            if (targetStep !== 'step1') {
                try {
                    const draft = await loadDraftMeta()
                    if (draft?.files?.length) {
                        const items: any[] = []
                        for (const f of draft.files) {
                            const raw = f.uid ? await loadDraftBlob(f.uid) : null
                            items.push({ ...f, raw: raw || undefined })
                        }
                        state.page.fileList = items
                        if (!state.form.parseText && draft.parseText) state.form.parseText = draft.parseText
                        if (!state.form.parseBlocks?.length && draft.parseBlocks?.length) state.form.parseBlocks = draft.parseBlocks
                        if (!state.form.tenderFileName && items[0]?.name) state.form.tenderFileName = items[0].name
                        if (!state.form.title && items[0]?.name) state.form.title = items[0].name
                    }
                } catch (e) {
                    console.warn('[wizard] 恢复文件草稿失败', e)
                }
            }
            state.page.activeStep = targetStep
            setMenuByStep(targetStep)
            wizardReady = true
            saveWizard()
        }
        watch(() => state.page.activeStep, (step) => {
            setMenuByStep(step)
            saveWizard()
        })
        watch(() => state.form, () => scheduleSaveWizard(), { deep: true })
        onMounted(() => {
            restoreWizard()
        })
        // 刷新前兜底保存一次，避免防抖窗口内直接刷新丢改动
        const onBeforeUnload = () => saveWizard()
        onMounted(() => window.addEventListener('beforeunload', onBeforeUnload))
        onBeforeUnmount(() => window.removeEventListener('beforeunload', onBeforeUnload))
        // 离开向导的菜单状态由布局层（aiDocLayout）统一接管（按目标页面设置收起/展开），不再在卸载时恢复
        return {
            ...toRefs(state),
            changeStep,
            submit,
            getThemeConfig,
            menuCollapsed,
            toggleMenu,
            step1Ref,
            step2Ref,
            step3Ref,
            stepExtractRef,
            stepOutlineRef,
            step4Ref,
            step5Ref,
        }
    },
})
</script>
<style lang="scss" scoped>
.outline-bg{
    position: relative;
    width: 100%;
    height: 100%;
    box-sizing: border-box;
}
// 步骤条通宽白色条
.step-box {
    position: relative;
    z-index: 1;
    margin: 12px;
    padding: 20px 48px;
    box-sizing: border-box;
    width: calc(100% - 24px);
    background: #F5F7FB;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px 12px 12px 12px;
    border: 1px solid #EFF0F3;
    transition: all 0.3s ease-in-out;
    // 第四步标书智写：隐藏步骤条，内容区占用全部区域
    &.step-box-4 {
        display: none;
    }
    .step {
        width: 900px;
        margin: 0 auto;
    }
    :deep(.flow-step-number) {
        width: 26px;
        height: 26px;
        min-width: 26px;
        min-height: 26px;
        line-height: 26px;
        font-size: 15px;
        background: #FFFFFF;
        border: 1px solid #E5E6EB;
        color: #C9CDD4;
        &.active {
            background: #2B6CF6;
            border-color: #2B6CF6;
            color: #FFFFFF;
            box-shadow: 0 0 0 4px rgba(43, 108, 246, 0.15);
        }
    }
    :deep(.label) {
        font-size: 16px;
        color: #86909C;
        &.active {
            color: #2B6CF6;
            font-weight: 600;
        }
    }
    :deep(.flow-step-line) {
        background: #E2E8F2;
    }
}
.content {
    position: relative;
    z-index: 1;
    flex: 1;
    width: calc(100% - 24px);
    margin: 0 auto;
    box-sizing: border-box;
    overflow: hidden;
    overflow-y: auto;
    // 第四步：内容区通宽占满
    &.content-4 {
        width: 100%;
        overflow: hidden;
    }
}
// 刷新后恢复进度的占位提示
.wizard-restoring {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 100%;
    min-height: 320px;
    font-size: 14px;
    color: #8AA9A0;
    .el-icon {
        margin-right: 8px;
        font-size: 18px;
        color: #00A97F;
    }
}
// 第四步：左下角侧边菜单收缩开关
.menu-toggle {
    position: fixed;
    left: 16px;
    bottom: 16px;
    z-index: 100;
    display: flex;
    align-items: center;
    padding: 8px 12px;
    background: #FFFFFF;
    border: 1px solid #E0E6F9;
    border-radius: 8px;
    box-shadow: 0px 2px 8px 0px rgba(43,108,246,0.15);
    font-size: 14px;
    color: #2B6CF6;
    cursor: pointer;
    .menu-toggle-icon {
        margin-right: 4px;
        font-size: 15px;
    }
}
/* ===== 信鸽智投 · 航程容器 ===== */
.outline-bg {
    position: relative;
}
.step-box {
    background: linear-gradient(180deg, rgba(255, 255, 255, .96), rgba(250, 255, 253, .92));
    border: 1px solid #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 1px 0 rgba(255, 255, 255, .9) inset, 0 18px 34px -30px rgba(7, 86, 66, .4);
    overflow: hidden;
    /* 顶部装饰横线已移除 */
    .step {
        width: 940px;
    }
    :deep(.flow-step-number) {
        width: 30px;
        height: 30px;
        min-width: 30px;
        min-height: 30px;
        line-height: 30px;
        font-size: 14px;
        background: #FFFFFF;
        border: 1px solid #D8EEE7;
        color: #8AA9A0;
        &.active {
            background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%);
            border-color: transparent;
            color: #FFFFFF;
            box-shadow: 0 0 0 5px rgba(0, 169, 127, .14), 0 0 0 6px rgba(201, 162, 39, .18), 0 8px 18px -8px rgba(0, 121, 92, .55);
        }
    }
    :deep(.label) {
        font-size: 15px;
        color: #8AA9A0;
        &.active {
            color: #0B2A24;
            font-weight: 700;
        }
        small {
            display: block;
            margin-top: 4px;
            font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
            font-size: 10px;
            font-weight: 400;
            letter-spacing: .22em;
            color: #A0BDB4;
            line-height: 1;
        }
        &.active small {
            color: #C08A1E;
        }
    }
    :deep(.flow-step-line) {
        background-image: linear-gradient(90deg, #C8EFDF 0 6px, transparent 6px 12px);
        background-size: 12px 1px;
        background-color: transparent;
        height: 1px;
    }
}

/* personal: vertical step nav as left rail */
.outline-bg {
  flex-direction: row !important;
  align-items: stretch;
}
.step-box,
.step-box.step-box-4 {
  width: 236px !important;
  min-width: 236px;
  margin: 12px 0 12px 12px !important;
  padding: 18px 14px !important;
  height: calc(100% - 24px);
  box-sizing: border-box;
  overflow-y: auto;
}
.step-box :deep(.flow-step-title) {
  width: 100% !important;
}
.content,
.content.content-4 {
  width: auto !important;
  flex: 1;
  margin: 12px !important;
  min-width: 0;
}

/* distribute the 4 vertical steps evenly across the left rail */
.step-box :deep(.flow-step-title.vertical) {
  height: auto;
}
.step-box :deep(.flow-step-title.vertical) .flow-step-line {
  flex: 0 0 auto;
  height: 36px;
  min-height: 0;
}

/* pigeon watermark background for the left step rail */
.step-box {
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(240px 180px at 50% 112%, rgba(0, 169, 127, .10), rgba(0, 169, 127, 0) 72%),
    linear-gradient(180deg, #FFFFFF 0%, #F3FBF7 100%) !important;
}
.step-box::after {
  content: "";
  position: absolute;
  left: 50%;
  bottom: -14px;
  width: 190px;
  height: 190px;
  transform: translateX(-50%);
  background: url('~@/assets/img/brand/xinge-pigeon.svg') no-repeat center / contain;
  opacity: .07;
  pointer-events: none;
  z-index: 0;
}
.step-box > * {
  position: relative;
  z-index: 1;
}
</style>
