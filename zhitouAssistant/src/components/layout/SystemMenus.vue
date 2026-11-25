<template>
    <el-sub-menu class="menu-item" :index="item.url" :key="item.id" v-if="item.children && item.children.length > 0">
        <template #title>
            <el-icon v-if="item.icon && !item.icon.includes('menu-') "><component :is="item.icon"></component></el-icon>
            <img class="icon" v-if="item.icon && item.icon.includes('menu-') " :src="getIcon(item.icon)">
            <img class="icon-active" v-if="item.icon && item.icon.includes('menu-')" :src="getIcon(item.icon + '-active')">
            <span :class="item.icon ? '' : 'g-p-l-30'">{{ item.name }}</span>
        </template>
        <SystemMenus v-for="cItem in item.children" :key="cItem" :item="cItem" />
    </el-sub-menu>
    <el-menu-item class="menu-item" :index="item.url" :key="item + item.id" @click="handleOpen(item.url)" v-else>
        <el-icon v-if="item.icon && !item.icon.includes('menu-') "><component :is="item.icon"></component></el-icon>
        <img class="icon" v-if="item.icon && item.icon.includes('menu-') " :src="getIcon(item.icon)">
        <img class="icon-active" v-if="item.icon && item.icon.includes('menu-')" :src="getIcon(item.icon + '-active')">
        <span :class="item.icon ? '' : 'g-p-l-30'">{{ item.name }}</span>
    </el-menu-item>

</template>
<script lang="ts">
import { defineComponent, computed ,ref,watch, reactive, toRefs,onMounted} from "vue";
import { useRoute, useRouter } from "vue-router";
import store from '@/store'
export default defineComponent({
name: "",
props: {
    menus: {
        type: Array,
        default: () => []
    },
    item: {
        type: Object,
        default: () => {}
    },
},
setup(prop, { emit }) {
    const state = reactive({
    })
    const route = useRoute()
    const router = useRouter()
    const handleOpen = (path: string) => {
        router.push(path)
    }
    const getIcon = (iconName: string) => {
        const name = iconName.split('menu-')[1]
        try {
            return require(`@/assets/img/systemIcon/${name}.png`)
        }
        catch (e) {
            // 部分图标选中态使用 _selected 后缀
            if (name.endsWith('-active')) {
                try {
                    return require(`@/assets/img/systemIcon/${name.replace(/-active$/, '_selected')}.png`)
                }
                catch (e2) {
                    return ''
                }
            }
            return ''
        }
    }

    onMounted(() => {

    })
    return {
        ...toRefs(state),
        handleOpen,
        getIcon,
    }
}
})
</script>
<style lang="scss" scoped>
.sidebar-container {
width: 220px;
height: calc(100% - 16px);
// box-shadow: 1px 0 4px 0 rgba(0,0,0,.1);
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
    // background: url(~@/assets/img/basic/collapse.png) no-repeat;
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
.icon, .icon-active{
    width: 14px;
    height: 14px;
    margin-right: 10px;
}
}
</style>