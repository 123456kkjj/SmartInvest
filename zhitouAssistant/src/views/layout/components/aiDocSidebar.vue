<template>
    <div class="sidebar-container" :class="store.getters.isMenuCollapse ? 'sidebar-iscollapse' : ''">
        <div class="logo-area pointer" v-if="!isNoBrandEnv" @click="toHome">
            <div class="xg-brand">
                <img class="xg-mark" src="@/assets/img/brand/xinge-mark.svg" alt="信鸽智投" />
                <div class="xg-word">
                    <span class="xg-cn">信鸽智投</span>
                    <span class="xg-en">XINGE&nbsp;INTELLIGENT&nbsp;BID</span>
                </div>
            </div>
        </div>
        <div class="brand-tag" v-if="!isNoBrandEnv">信鸽标书，使命必达</div>
        <div class="sidebar">
            <el-menu
                class="menu"
                :default-active="activeMenu"
                :collapse="store.getters.isMenuCollapse"
                v-if="getMenu && getMenu.length > 0">
                <!-- <SystemMenus v-for="item in getMenu" :key="item.id" :item="item" /> -->

                <template v-for="item in getMenu" :key="item.id">
                    <!-- 分类 -->
                    <div v-if="item.type === 1" class="menu-group">
                        <div class="tit">{{ item.name }}</div>
                        <SystemMenus :item="item2" v-for="item2 in item.children" :key="item2.id" />
                    </div>

                    <!-- 普通菜单 -->
                    <SystemMenus :item="item" v-else />
                </template>
            </el-menu>
        </div>
        <img class="sidebar-deco" src="@/assets/img/brand/xinge-pigeon.svg" alt="">
    </div>
</template>
<script lang="ts">
import { defineComponent, computed ,ref,watch, reactive, toRefs,onMounted} from "vue";
import { useRoute, useRouter } from "vue-router";
import { getToken } from '@/utils/auth'
import { withoutHiddenMenu } from '@/utils/index'
import { isNoBrandEnv, isPersonalMode } from '@/utils/env'
import store from '@/store'
import getThemeConfig from '@/theme/index'

export default defineComponent({
    name: "SidebarIndex",
    props: {
        sideType: {
            type: String,
        }
    },
    setup(prop, { emit }) {
        const state = reactive({
            clientH:1000,
            menus: store.getters.menus,
        })
        const route = useRoute()
        const router = useRouter()
        // aiDoc 左侧菜单自定义图标（systemIcon 目录下的 png）
        const aiDocMenuIconMap: Record<string, string> = {
            '/aiDoc/generateOutline': 'menu-ai',
            '/aiDoc/myFiles': 'menu-myfiles',
            '/aiDoc/template': 'menu-materials',
            '/aiDoc/knowledge': 'menu-knowledge',
            '/aiDoc/pictures': 'menu-pictures',
            '/aiDoc/bidReview': 'menu-review',
        }
        const aiDocMenuNameIconMap: Record<string, string> = {
            'AI写作': 'menu-ai',
            '我的文档': 'menu-myfiles',
            '商务素材': 'menu-materials',
            '知识库': 'menu-knowledge',
            '图片库': 'menu-pictures',
            '标书审查': 'menu-review',
        }
        const setAiDocMenuIcon = (list: any[]) => {
            list.forEach((m: any) => {
                const icon = (m.url && aiDocMenuIconMap[m.url]) || aiDocMenuNameIconMap[m.name]
                if (icon) {
                    m.icon = icon
                }
                if (m.children && m.children.length) {
                    setAiDocMenuIcon(m.children)
                }
            })
        }
        const getMenu = computed<any>(()=> {
            const isManage = prop.sideType === 'manage'
            const isAIDoc = prop.sideType === 'aiDoc'

            if (!getToken()) {
                return []
            }

            let menu = JSON.parse(JSON.stringify(store.getters.menus))
            // 不同的sidebar
            if (isManage) {
                menu = menu.filter(item => item.url.includes('/system'))
            } else if (isAIDoc) {
                 menu = menu.filter(item => item.url.includes('/aiDoc'))
                if (menu?.length > 0) {
                    menu = menu[0].children
                    // console.log('menus--',menu);

                    // menu = menu.filter(item => !item.url.includes('/aiDoc/systemDoc'))
                    menu[0].children.splice(1,1) //剔除掉-文档对比的页面
                    menu[1].children.splice(1,1) //剔除掉-素材库的页面
                    // 商务素材移动到资源区块-我的文档下面
                    const templateMenu = menu[2].children
                        .filter(item => item.url === '/aiDoc/template')//系统文库-模板库
                        .map(item => ({ ...item, name: '商务素材' }))
                    menu[1].children.push(...templateMenu)
                    menu.splice(2, 1) //剔除掉-系统文库分组
                }
                // 写死：文库分组，知识库不走权限控制
                menu.push({
                    id: 'libraryGroup',
                    name: '文库',
                    type: 1,
                    visible: 1,
                    children: [
                        { id: 'knowledge', name: '知识库', url: '/aiDoc/knowledge', icon: 'Collection', visible: 1 },
                        { id: 'pictures', name: '图片库', url: '/aiDoc/pictures', icon: 'menu-pictures', visible: 1 },
                    ],
                })
                // 写死：审查分组，标书审查不走权限控制
                menu.push({
                    id: 'reviewGroup',
                    name: '审查',
                    type: 1,
                    visible: 1,
                    children: [
                        { id: 'bidReview', name: '标书审查', url: '/aiDoc/bidReview', icon: 'DocumentChecked', visible: 1 },
                    ],
                })
            }

            // 隐藏菜单不展示
            // 个人版：把「模型配置」放进左侧主导航
            if (isAIDoc && isPersonalMode.value) {
                menu.push({
                    id: 'settingsGroup',
                    name: '设置',
                    type: 1,
                    visible: 1,
                    children: [
                        { id: 'modelConfig', name: '模型配置', url: '/personal/modelConfig', icon: 'Setting', visible: 1 },
                    ],
                })
            }

            menu = withoutHiddenMenu(menu)
            if (isAIDoc) {
                setAiDocMenuIcon(menu)
            }
            return menu
        })
        // 激活菜单
        const activeMenu = computed<any>(()=> {
            const matchedRouterList = route.matched
            const list = matchedRouterList.map((item: any) => item.path)
            // 不取第0个，因为是根路由，只用作重定向
            return list[1]
        })

        onMounted(() => {
            state.clientH = document.body.clientHeight - 200
        })
        const toHome = () => {
            router.push('/aiDoc/generateOutline')
        }
        return {
            store,
            activeMenu,
            getMenu,
            isNoBrandEnv,
            toHome,
            ...toRefs(state)
        }
    }
})
</script>
<style lang="scss" scoped>
.sidebar-container {
    display: flex;
    flex-direction: column;
    width: 220px;
    min-width: 220px;
    height: 100%;
    position: relative;
    overflow: hidden;
    transition: width .3s;
    // 背景透明，与整页背景连贯
    background: transparent;
    // 顶部Logo区
    .logo-area {
        position: relative;
        z-index: 1;
        display: flex;
        align-items: center;
        height: 56px;
        min-height: 56px;
        box-sizing: border-box;
        .logo-img {
            // 侧栏宽 220px，左边距 26px，图宽最大 194px，等比缩放避免裁切
            width: 194px;
            height: auto;
            margin: 15px 0 15px 26px;
        }
    }
    .sidebar {
        position: relative;
        z-index: 1;
        width: 100%;
        padding: 0 18px;
        box-sizing: border-box;
        flex: 1;
        overflow-x: hidden;
        overflow-y: auto;
        margin-top: 8px;
    }
    // 左下角装饰插画
    .sidebar-deco {
        position: absolute;
        left: 0;
        bottom: 0;
        width: 100%;
        pointer-events: none;
        z-index: 0;
    }
    :deep .el-menu{
        border-right: none;
        background: transparent;
    }
    .sidebar-collapse {
        width: 10px;
        height: 94px;
        position: absolute;
        right: -10px;
        top: 50%;
        margin-top: -47px;
        cursor: pointer;
        z-index: 11;

        i {
            position: absolute;
            overflow: hidden;
            width: 0;
            height: 0;
            top: 50%;
            margin-top: -4px;
            left: -2px;
            overflow: hidden;
            border: 4px dashed transparent;
            border-right: 5px solid #676767;
            transition: .3s;
        }
    }

    &.sidebar-iscollapse {
        width: 0;
        min-width: 0;

        .collapse i {
            left: 2px;
            transform: rotate(180deg);
        }
    }
    .el-menu-item{
        height: 44px;
        padding-left: 12px !important;
        border-radius: 8px;
        margin-top: 4px;
        font-size: 15px;
        color: #3D4759;
    }
    :deep(.el-menu-item:hover), :deep(.el-sub-menu__title:hover){
        background: rgba(43, 108, 246, 0.08);
    }
    :deep(.el-sub-menu__title){
        height: 44px;
        padding-left: 12px !important;
        border-radius: 8px;
        color: #3D4759;
    }
    :deep(.el-sub-menu .el-menu-item){
        padding: 6px !important;
        height: 44px;
        border-radius: 8px;
        color: #3D4759;
    }
    :deep(.el-menu-item.is-active){
        background-color: var(--sidebar-active-menu-bg);
        background-image: url('@/assets/img/layout/menu_active_ai.png');
        background-repeat: no-repeat;
        background-position: center;
        background-size: 100% 100%;
        font-weight: 500;
        color: #FFF;
    }
}
.menu {
    background: transparent;
}
.menu-group {
    font-size: 13px;
    color: #86909C;
    .tit {
        margin: 16px 0 8px;
        padding-left: 12px;
    }
}
/* ===== 信鸽智投 · 翡翠侧栏 ===== */
.sidebar-container {
    width: 236px;
    min-width: 236px;
    height: 100%;
    background: linear-gradient(180deg, #FFFFFF 0%, #F5FDFA 60%, #ECFBF5 100%);
    border-right: 1px solid #D8EEE7;
    z-index: 3;
    &::before {
        content: "";
        position: absolute;
        right: -80px;
        top: -70px;
        width: 250px;
        height: 250px;
        border-radius: 50%;
        background: radial-gradient(circle, rgba(75, 227, 191, .24), transparent 68%);
        pointer-events: none;
    }
    &::after {
        content: "";
        position: absolute;
        left: -60px;
        bottom: 40px;
        width: 190px;
        height: 190px;
        border-radius: 50%;
        background: radial-gradient(circle, rgba(201, 162, 39, .12), transparent 70%);
        pointer-events: none;
    }
    .logo-area {
        height: 82px;
        min-height: 82px;
        padding: 16px 18px 0;
        display: flex;
        align-items: center;
        position: relative;
        z-index: 2;
    }
    .xg-brand {
        display: flex;
        align-items: center;
        gap: 11px;
    }
    .xg-mark {
        width: 42px;
        height: 42px;
        flex-shrink: 0;
        filter: drop-shadow(0 10px 16px rgba(0, 121, 92, .22));
    }
    .xg-word {
        display: flex;
        flex-direction: column;
        gap: 4px;
        min-width: 0;
    }
    .xg-cn {
        font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
        font-size: 20px;
        line-height: 1;
        letter-spacing: .12em;
        color: #0B2A24;
        font-weight: 700;
        white-space: nowrap;
    }
    .xg-en {
        font-size: 7px;
        line-height: 1;
        letter-spacing: .2em;
        color: #00A97F;
        white-space: nowrap;
    }
    .brand-tag {
        position: relative;
        z-index: 2;
        margin: 8px 18px 0 30px;
        font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
        font-size: 10px;
        letter-spacing: .12em;
        color: #6B857C;
        white-space: nowrap;
        &::before {
            content: "";
            display: inline-block;
            width: 14px;
            height: 1px;
            margin-right: 7px;
            vertical-align: middle;
            background: linear-gradient(90deg, #00A97F, #C9A227);
        }
    }
    .sidebar {
        padding: 0 16px;
        margin-top: 14px;
    }
    .sidebar-deco {
        left: -40px;
        bottom: -50px;
        width: 280px;
        opacity: .5;
        z-index: 0;
    }
    :deep(.el-menu) {
        border-right: none;
        background: transparent;
    }
    :deep(.el-menu-item) {
        height: 44px;
        padding-left: 12px !important;
        border-radius: 12px;
        margin-top: 5px;
        font-size: 15px;
        color: #3D5F56;
        transition: background .2s, color .2s, transform .2s;
        .icon,
        .icon-active {
            width: 16px;
            height: 16px;
            margin-right: 10px;
        }
        .icon-active {
            display: none;
        }
        &:hover {
            background: #ECFDF7;
            color: #00795C;
            transform: translateX(1px);
        }
    }
    :deep(.el-sub-menu__title) {
        height: 44px;
        padding-left: 12px !important;
        border-radius: 12px;
        color: #3D5F56;
        &:hover {
            background: #ECFDF7;
            color: #00795C;
        }
    }
    :deep(.el-sub-menu .el-menu-item) {
        padding: 6px !important;
        height: 44px;
        border-radius: 12px;
        color: #3D5F56;
    }
    :deep(.el-menu-item.is-active) {
        background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%) !important;
        background-image: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%) !important;
        font-weight: 600;
        color: #FFFFFF !important;
        box-shadow: 0 16px 30px -16px rgba(0, 121, 92, .55), inset 0 1px 0 rgba(255, 255, 255, .4), inset 0 0 0 1px rgba(232, 195, 106, .22);
        .icon {
            filter: brightness(0) invert(1);
            opacity: 1;
        }
        .el-icon {
            color: #FFFFFF;
        }
    }
    &.sidebar-iscollapse {
        width: 0;
        min-width: 0;
        border-right: none;
    }
}
.menu-group {
    font-size: 13px;
    color: #8AA9A0;
    .tit {
        margin: 18px 0 8px;
        padding-left: 12px;
        font-size: 10px;
        letter-spacing: .16em;
    }
}
</style>