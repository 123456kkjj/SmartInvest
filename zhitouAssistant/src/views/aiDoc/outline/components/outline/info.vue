<template>
    <div class="container columnFlex">
        <div class="header w-full">
            <div class="tit">要求提取</div>
            <img class="header-bg" :src="getThemeConfig.aiDoc.sceneInfoHeaderBg4" alt="">
        </div>
        <div class="content-box columnFlex g-flex-1 w-full">
            <div class="title">{{ data.title }}</div>
            <!--要求： {{ data.summary }} -->
            <div class="content g-flex-1" v-html="data.summary"></div>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import getThemeConfig from '@/theme/index'

export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            form: {
                summary: '',
            },
            page: {
                loading: false,
            }
        })

        onMounted(() => {
        })
        return {
            ...toRefs(state),
            formRef,
            getThemeConfig,
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    margin: 16px;
    padding: 20px 16px;
    width: 320px;
    height: calc(100% - 32px);
    overflow: hidden;
    box-sizing: border-box;
    
    background: var(--aiDoc-step4-bg);
    box-shadow: 0px 4px 20px 0px rgba(179,184,206,0.2);
    border: 2px solid #FFFFFF;
    border-radius: 10px;
}
.header {
    position: relative;
    margin-bottom: 16px;
}
.tit {
    width: 102px;
    height: 28px;
    line-height: 24px;
    font-size: 15px;
    text-align: center;
    background: url('@/assets/img/aiDoc/info_title_bg.png');
    background-size: 100% auto;
    color: #FFF;
}
.header-bg {
    position: absolute;
    top: 0;
    right: 20px;
    width: 92px;
    z-index: 1;
}
.content-box {
    height: 100%;
    padding: 20px 16px;
    overflow: hidden;
    box-sizing: border-box;
    background: rgba(255, 255, 255, 0.5);
    backdrop-filter: blur(10px);
    border-radius: 10px;
    z-index: 2;
    .title {
        font-weight: 500;
        font-size: 16px;
        color: #161630;
        line-height: 26px;
        word-break: break-all;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
    }
}
.content  {
    flex: 1;
    word-break: break-all;
    overflow: hidden;
    overflow-y: auto;
    font-size: 15px;
    color: #535456;
    line-height: 24px;
}
</style>
