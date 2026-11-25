<template>
    <div class="app-wrapper">
        <!--顶部-->
        <Header></Header>
        <!--主体-->
        <div class="main-wrapper" :style="'height:'+clientH+'px'">
            <!--左侧菜单栏-->
            <sidebar class="main-sidebar" sideType="/system"></sidebar>
            <!--右侧主体内容-->
            <div class="main-container">
                <div class="main-contain" id="main-contain">
                    <router-view  :key="route.name"></router-view>
                </div>
                <!-- <right-footer></right-footer> -->
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, computed, ref, onMounted,watch ,reactive,toRefs} from "vue";
import Header from './components/systemHeader.vue';
import Sidebar from './components/systemSidebar.vue'
import Breadcrumb from './Breadcrumb.vue'
import { useRoute, useRouter } from 'vue-router'
import '@/assets/css/layout.scss'
export default defineComponent({
    name: "layout",
    components: { Header, Sidebar },
    setup() {
        const clientH = ref<any>(1000)
        const state = reactive({
            includeList: [],
        })
        const route = useRoute()
        const clientWidthResize = () => {
            clientH.value = document.body.clientHeight - 48
        }
        watch(() => route, 
            (newVal, oldVal) => {
                if (newVal.meta.keepAlive && state.includeList.indexOf(newVal.name) === -1) {
                    state.includeList.push(newVal.name);
                }
            }, 
            { deep: true }
        )
        onMounted(() => {
            clientWidthResize()
            window.addEventListener('resize',clientWidthResize)
        })
        return {
            clientH,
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
    flex-direction: column;
    overflow: hidden;
    .main-wrapper {
        display: flex;
        position: relative;
        overflow: hidden;
    }

    .main-sidebar {
        background-color: #FFFFFF;
    }


    .main-container {
        flex: 1;
        height: 100%;
        overflow: hidden;
        position: relative;
        width: 100%;

        .main-right-header-nav {
            position: sticky;
            top:0px;
            z-index: 11;
            box-shadow: 0px 1px 4px 0px rgba(0, 0, 0, 0.1000);
        }

        .main-contain {
            width: 100%;
            height: calc(100% - 54px);
            overflow-x: hidden;
        }
    }
}
/* ===== 信鸽智投 · 后台框架 ===== */
.app-wrapper {
    background:
        radial-gradient(900px 520px at 6% -8%, #D3FFF2 0%, rgba(211, 255, 242, 0) 60%),
        radial-gradient(760px 500px at 100% -4%, #FFE9DA 0%, rgba(255, 233, 218, 0) 55%),
        url('@/assets/img/brand/xinge-map.svg') no-repeat right -30px top 50px / 1180px auto,
        url('@/assets/img/brand/xinge-pigeon.svg') no-repeat right -90px bottom -80px / 640px auto,
        #F5FCF9;
    .main-sidebar {
        background-color: transparent;
    }
    .main-container .main-contain {
        background: transparent;
        overflow-y: auto;
    }
}
</style>
