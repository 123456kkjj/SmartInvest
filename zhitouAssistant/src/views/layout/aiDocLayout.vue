<template>
    <div class="app-wrapper">
        <!--左侧菜单栏（通高，含Logo）-->
        <sidebar class="main-sidebar" sideType="aiDoc" v-if="!isPersonalMode"></sidebar>
        <!--右侧-->
        <div class="right-wrapper">
            <!--个人版：一级导航改为顶部横排-->
            <aiDocTopNav v-if="isPersonalMode" />
            <!--顶部：个人版已用顶部一级导航，隐藏原来的返回栏，减少空白-->
            <Header v-if="!isPersonalMode"></Header>
            <!--主体-->
            <div class="main-wrapper" :style="'height:'+clientH+'px'">
                <!--右侧主体内容-->
                <div class="main-container">
                    <div class="main-contain" id="main-contain">
                        <router-view  :key="route.name"></router-view>
                    </div>
                    <!-- <right-footer></right-footer> -->
                </div>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, computed, ref, onMounted,watch ,reactive,toRefs} from "vue";
import Header from './components/aiDocHeader.vue';
import Sidebar from './components/aiDocSidebar.vue'
import AiDocTopNav from './components/aiDocTopNav.vue'
import Breadcrumb from './Breadcrumb.vue'
import { isPersonalMode } from '@/utils/env'
import { useRoute, useRouter } from 'vue-router'
import store from '@/store'
import '@/assets/css/layout.scss'
export default defineComponent({
    name: "layout",
    components: { Header, Sidebar, AiDocTopNav
     },
    setup() {
        const clientH = ref<any>(1000)
        const state = reactive({
            includeList: [],
        })
        const route = useRoute()
        const clientWidthResize = () => {
            clientH.value = document.body.clientHeight - (isPersonalMode.value ? 58 : 48)
        }
        watch(() => route, 
            (newVal, oldVal) => {
                if (newVal.meta.keepAlive && state.includeList.indexOf(newVal.name) === -1) {
                    state.includeList.push(newVal.name);
                }

            }, 
        { deep: true }
    )
    // 侧边菜单收起状态统一接管（单一写入点，避免各页面 onMounted/onBeforeUnmount 的卸载顺序竞态）：
    // 仅文档编辑独立页进入默认收起，其余页面（含我的文档列表）恢复展开
    const MENU_COLLAPSE_PAGES = ['/aiDoc/docEditor']
    watch(() => route.path, (path) => {
        store.commit('others/updateDict', { name: 'isMenuCollapse', value: MENU_COLLAPSE_PAGES.includes(path) })
    }, { immediate: true })
    onMounted(() => {
            clientWidthResize()
            window.addEventListener('resize',clientWidthResize)
        })
        return {
            clientH,
            isPersonalMode,
            ...toRefs(state),
            route
        }
    }
})
</script>
<style lang="scss" scoped>
.app-wrapper {
    position: relative;
    height: 100%;
    width: 100%;

    display: flex;
    flex-direction: row;
    overflow: hidden;
    // 整页连贯背景：信鸽航图 + 极光薄荷
    background:
        radial-gradient(900px 520px at 6% -8%, #D3FFF2 0%, rgba(211, 255, 242, 0) 60%),
        radial-gradient(760px 500px at 100% -4%, #FFE9DA 0%, rgba(255, 233, 218, 0) 55%),
        url('@/assets/img/brand/xinge-map.svg') no-repeat right -30px top 50px / 1180px auto,
        url('@/assets/img/brand/xinge-pigeon.svg') no-repeat right -90px bottom -80px / 640px auto,
        #F5FCF9;

    .right-wrapper {
        flex: 1;
        width: 100%;
        display: flex;
        flex-direction: column;
        overflow: hidden;
    }
    .main-wrapper {
        display: flex;
        position: relative;
        overflow: hidden;
    }

    .main-container {
        flex: 1;
        height: 100%;
        overflow: hidden;
        position: relative;
        width: 100%;
        // 内容区白色半透明面板，左上圆角
        padding-top: 16px;
        box-sizing: border-box;

        .main-right-header-nav {
            position: sticky;
            top:0px;
            z-index: 11;
            box-shadow: 0px 1px 4px 0px rgba(0, 0, 0, 0.1000);
        }

        .main-contain {
            width: calc(100% - 20px);
            height: calc(100% - 20px);
            overflow-x: hidden;
            background: transparent;
            border-radius: 18px;
            border: 1px solid rgba(255, 255, 255, .65);
            margin-bottom: 20px;
        }
    }
}
</style>
