<template>
    <el-dialog class="verify-dialog" align-center width="382" v-model="visible" title="安全验证" :before-close="handleClose" :draggable="true" :close-on-click-modal="false">
        <slide-verify
            ref="slideRef"
            class="verify"
            slider-text="向右滑动，送标出发"
            :accuracy="5"
            :imgs="verifyImg"
            @success="onVerifySucc"
            @fail="onVerifyError"
        ></slide-verify>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs,ref, watch } from "vue"
import { genFileId } from 'element-plus'
import { ElMessage } from 'element-plus'

import SlideVerify, { type SlideVerifyInstance } from 'vue3-slide-verify';
import "vue3-slide-verify/dist/style.css";

export default defineComponent({
    name: "",
    components: {
        SlideVerify,
    },
    props: {
        close: {
            type: Function,
        },
        verifySucc: {
            type: Function,
        },
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible: true,
            verifyImg: [
                require('@/assets/img/brand/xinge-verify.svg'),
            ]
        })
        const slideRef = ref<SlideVerifyInstance>()

        const handleClose = () => {
            state.visible = false
            prop.close(300)
        }
        const onVerifySucc = (times: number) => {
            prop.verifySucc()
            handleClose()
        }
        // 滑动未对上：不提交登录（提交只会拿到后端的“请通过滑动码验证”），
        // 明确提示并自动刷新拼图，让用户直接重试
        const onVerifyError = () => {
            ElMessage.warning('验证未通过，请重新滑动')
            slideRef.value?.refresh()
        }
        onMounted(() =>{
        })
        return {
            ...toRefs(state),
            slideRef,
            handleClose,
            onVerifySucc,
            onVerifyError,
        }

    }
})
</script>

<style lang="scss" scoped>
.verify {
    :deep .slide-verify-refresh-icon {
        display: flex;
        align-items: center;
        justify-content: center;
        .icon-refresh {
            font-size: 22px !important;
        }
    }
}

/* ===== 信鸽智投 · 验证 ===== */
:deep(.slide-verify-slider) {
    height: 44px;
    line-height: 44px;
    margin-top: 14px;
    background: #DFF6EE;
    border: 1px solid #9FDCC8;
    border-radius: 100px;
    overflow: hidden;
}
:deep(.slide-verify-slider-text) {
    color: #5A7B73;
    font-size: 11px;
    letter-spacing: .1em;
}
:deep(.slide-verify-slider-mask) {
    height: 44px;
    border-radius: 100px;
    background: linear-gradient(90deg, #CFF3E6, #BEEFDF);
}
:deep(.slide-verify-slider-mask-item) {
    width: 44px;
    height: 44px;
    top: 0;
    border-radius: 50%;
    border: 1px solid rgba(255, 255, 255, .7);
    background: linear-gradient(135deg, #00795C 0%, #00A97F 52%, #19C6C6 100%) !important;
    box-shadow: 0 8px 16px -8px rgba(0, 121, 92, .65);
    transition: transform .2s ease, box-shadow .2s ease;
    &::after {
        content: "";
        position: absolute;
        left: 50%;
        top: 50%;
        width: 26px;
        height: 26px;
        transform: translate(-50%, -50%);
        background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23FFFFFF' stroke-width='1.5' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M16 7h.01' stroke='%23FFD23F' stroke-width='2.4'/%3E%3Cpath d='M3.4 18H12a8 8 0 0 0 8-8V7a4 4 0 0 0-7.28-2.3L2 20'/%3E%3Cpath d='m20 7 2 .5-2 .5'/%3E%3Cpath d='M10 18v3M14 17.75V21'/%3E%3Cpath d='M7 18a6 6 0 0 0 3.84-10.61'/%3E%3C/svg%3E") no-repeat center / contain;
    }
    &:hover {
        transform: scale(1.04);
        box-shadow: 0 10px 20px -8px rgba(0, 121, 92, .75);
    }
    .iconfont {
        display: none;
    }
}
:deep(.container-active .slide-verify-slider-mask) {
    height: 44px;
    border-width: 1px;
    border-color: #00A97F;
    background: linear-gradient(90deg, #D9F8EE, #C2F7EB);
}
:deep(.container-active .slide-verify-slider-mask-item) {
    height: 44px;
    top: 0;
    border: 1px solid rgba(255, 255, 255, .8);
    background: linear-gradient(135deg, #00795C 0%, #00A97F 52%, #19C6C6 100%) !important;
}
:deep(.container-success .slide-verify-slider-mask) {
    height: 44px;
    border-color: #8FD5BE;
    background: #BEEFDF;
}
:deep(.container-success .slide-verify-slider-mask-item) {
    height: 44px;
    top: 0;
    background: linear-gradient(135deg, #00795C 0%, #00A97F 52%, #19C6C6 100%) !important;
}
:deep(.container-fail .slide-verify-slider-mask) {
    height: 44px;
    border-color: #FFD3C3;
    background: #FFF1EC;
}
:deep(.container-fail .slide-verify-slider-mask-item) {
    height: 44px;
    top: 0;
    background: linear-gradient(135deg, #C74422, #E2552B 60%, #FF8A5C) !important;
}
:deep(.slide-verify-refresh-icon .iconfont) {
    color: #00795C;
}
</style>