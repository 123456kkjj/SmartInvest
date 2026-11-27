<template>
    <div class="sidebar-container" :class="store.getters.isMenuCollapse ? 'sidebar-iscollapse' : ''">
        <div class="aside-caption"><span class="dot"></span>管理航站<span class="en">ADMIN</span></div>
        <div class="sidebar">
            <el-menu
                :default-active="activeMenu"
                :collapse="store.getters.isMenuCollapse"
                v-if="getMenu && getMenu.length > 0"
            >
                <SystemMenus v-for="item in getMenu" :key="item.id" :item="item" />
            </el-menu>
        </div>
        <img class="sidebar-deco" src="@/assets/img/brand/xinge-pigeon.svg" alt="" />
    </div>
</template>
<script lang="ts">
import { defineComponent, computed ,ref,watch, reactive, toRefs,onMounted} from "vue";
import { useRoute, useRouter } from "vue-router";
import { getToken } from '@/utils/auth'
import { withoutHiddenMenu } from '@/utils/index'
import store from '@/store'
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
        // 后台一级/二级菜单图标（按菜单 URL 映射，避免依赖后端 icon 字段）
        const systemMenuIconMap: Record<string, string> = {
            '/system/chat': 'ChatDotRound',
            '/system/aiAssistantManage/index': 'Grid',
            '/system/modelManage': 'Cpu',
            '/system/llmModelConfig': 'Connection',
            '/system/user': 'User',
            '/system/role': 'UserFilled',
            '/system/log': 'Tickets',
            '/system': 'Setting',
            '/system/aiDocManage': 'Folder',
            '/system/loginlog': 'Clock',
            '/system/errorLog': 'Warning',
            '/system/xfLog': 'DataLine',
            '/system/menu': 'Menu',
            '/system/dict': 'Collection',
            '/system/watermark': 'Brush',
            '/system/systemDict': 'SetUp',
            '/system/fileManage': 'Files',
            '/system/aiDocManage/templateManage': 'Document',
            '/system/aiDocManage/sentence': 'ChatLineSquare',
            '/system/aiDocManage/article': 'Reading',
            '/system/aiDocManage/categoryManage': 'FolderOpened',
            '/system/aiDocManage/checkType': 'CircleCheck',
        }
        const setMenuIcon = (list: any[]) => {
            list.forEach((m: any) => {
                if (!m.icon && systemMenuIconMap[m.url]) {
                    m.icon = systemMenuIconMap[m.url]
                }
                if (m.children && m.children.length) {
                    setMenuIcon(m.children)
                }
            })
        }
        const getMenu = computed<any>(()=> {
            const isManage = prop.sideType === '/system'
            if (!getToken()) {
                return []
            }
            let menu = JSON.parse(JSON.stringify(store.getters.menus))
            
            // 不同的sidebar
            if (isManage) {
                menu = menu.filter(item => item.url.includes('/system'))
            } 
            // 隐藏菜单不展示
            menu = withoutHiddenMenu(menu)
            setMenuIcon(menu)
            return menu
        })
        // 激活菜单
        const activeMenu = computed<any>(()=> {
            return route.path
        })
        onMounted(() => {
            state.clientH = document.body.clientHeight - 200
        })
        return {
            store,
            activeMenu,
            getMenu,
            ...toRefs(state)
        }
    }
})
</script>
<style lang="scss" scoped>
.sidebar-container {
    width: 220px;
    height: 100%;
    box-shadow: 1px 0 4px 0 rgba(0,0,0,.1);
    position: relative;
    transition: width .3s;

    .sidebar {
        height: calc(100% - 20px);
        overflow-x: hidden;
        overflow-y: auto;
        // margin-left: 10px;
        margin-top: 20px;
    }
    .el-menu{
        border-right: none;
    }
    .sidebar-collapse {
        width: 10px;
        height: 94px;
        background: url(~@/assets/collapse.png) no-repeat;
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

        .collapse i {
            left: 2px;
            transform: rotate(180deg);
        }
    }


}
/* ===== 信鸽智投 · 后台侧栏 ===== */
.sidebar-container {
    width: 236px;
    min-width: 236px;
    height: 100%;
    background: linear-gradient(180deg, #FFFFFF 0%, #F5FDFA 60%, #ECFBF5 100%);
    border-right: 1px solid #D8EEE7;
    box-shadow: none;
    overflow: hidden;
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
        bottom: 30px;
        width: 190px;
        height: 190px;
        border-radius: 50%;
        background: radial-gradient(circle, rgba(201, 162, 39, .12), transparent 70%);
        pointer-events: none;
    }
    .aside-caption {
        position: relative;
        z-index: 2;
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 22px 20px 0;
        font-size: 10px;
        letter-spacing: .18em;
        color: #6B857C;
        .dot {
            width: 6px;
            height: 6px;
            border-radius: 50%;
            background: linear-gradient(135deg, #00A97F, #C9A227);
            box-shadow: 0 0 0 3px rgba(0, 169, 127, .1);
        }
        .en {
            margin-left: auto;
            font-size: 8px;
            letter-spacing: .18em;
            color: #A0BDB4;
        }
    }
    .sidebar {
        height: calc(100% - 56px);
        padding: 0 16px;
        margin-top: 14px;
        position: relative;
        z-index: 2;
    }
    .sidebar-deco {
        position: absolute;
        left: -40px;
        bottom: -50px;
        width: 280px;
        opacity: .5;
        pointer-events: none;
        z-index: 0;
    }
    .el-menu {
        border-right: none;
        background: transparent;
    }
    :deep(.el-menu-item),
    :deep(.el-sub-menu__title) {
        height: 44px;
        padding-left: 12px !important;
        border-radius: 12px;
        margin-top: 5px;
        font-size: 15px;
        color: #3D5F56;
        transition: background .2s, color .2s, transform .2s;
        > .el-icon {
            width: 16px;
            margin-right: 10px;
            font-size: 16px;
            color: #5C8C7E;
            flex-shrink: 0;
        }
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
        }
    }
    :deep(.el-menu-item.is-active) > .el-icon {
        color: #FFFFFF;
    }
    :deep(.el-sub-menu .el-menu-item) {
        padding: 6px 10px 6px 42px !important;
        height: 40px;
        margin-top: 2px;
        border-radius: 10px;
        font-size: 14px;
        color: #5A7B73;
        > .el-icon {
            width: 14px;
            margin-right: 8px;
            font-size: 15px;
            color: #8AA9A0;
        }
        &:hover {
            background: #F2FDF9;
            color: #00795C;
        }
    }
    :deep(.el-menu--inline) {
        position: relative;
        &::before {
            content: "";
            position: absolute;
            left: 30px;
            top: 8px;
            bottom: 8px;
            width: 1px;
            background: #D8EEE7;
        }
    }
    :deep(.el-menu-item.is-active) {
        background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%) !important;
        background-image: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%) !important;
        color: #FFFFFF !important;
        font-weight: 600;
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
</style>