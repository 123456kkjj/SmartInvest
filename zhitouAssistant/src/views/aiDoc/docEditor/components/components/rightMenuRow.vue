<template>
    <div class="container" id="rightMenu" contenteditable="false">
        <!-- <div class="tit">
            <img class="icon" src="@/assets/img/aiDoc/bot.png" alt="">
            <span>AI助手</span>
        </div> -->
        <ul class="list">
            <li v-for="item in getMenu" :key="item.title" @click="menuClick(item.title)">
                <img v-if="item.icon" class="icon g-m-r-10" :src="require('@/assets/img/aiDoc/'+ item.icon+ '.png')" alt="">
                <span class="text">{{ item.title }}</span>
                <img v-if="item.children" class="icon" src="@/assets/img/aiDoc/icon_more.png" alt="">

                <ul v-if="item.children" class="children">
                    <li v-for="child in item.children" :key="child.title" @click.stop="menuClick(child.title)">
                        <img v-if="child.icon" class="icon g-m-r-10" :src="require('@/assets/img/aiDoc/'+ child.icon+ '.png')" alt="">
                        <span class="text">{{ child.title }}</span>
                    </li>
                </ul>
            </li>
        </ul>
    </div>
</template>

<script>
import { toRefs, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts';

export default {
    components:{
    },
    setup(prop,{emit}){
        const router = useRouter()
        const state = reactive({
            menu: [
                { title: '复制', icon: 'icon_copy' },
                { title: '润色', icon: 'icon_mod' },
                { title: '改写', icon: 'icon_rew' },
                { title: '续写', icon: 'icon_con' },
                // { title: '校对', icon: 'icon_chk' },
                // { title: '灵感', icon: 'icon_ins' },
                { title: '智能填写', icon: 'icon_continue' },
                // { title: 'AI助手', icon: 'icon_continue' },
            ],
        })
        const getMenu = computed(() => {
            return state.menu
        })

        const menuClick = (title) => {
            emit('choose', title)
        }

        onMounted(() => {
        })

        return {
            menuClick,
            ...toRefs(state),
            getMenu,
        }
    }
}
</script>

<style lang="scss" scoped>
.container {
    width: max-content;
    background: #FFF;
    box-shadow: 0px 4px 17px 0px rgba(71,88,113,0.3);
    border-radius: 8px;
    user-select:none;
}
.tit {
    padding: 10px 8px;
    display: flex;
    align-items: center;
    border-bottom: 1px solid #EDEDED;
    .icon {
        margin-right: 8px;
        width: 24px;
        height: 24px;
    }
}
.list {
    display: flex;
    li {
        position: relative;
        padding: 0 14px;
        width: max-content;
        height: 38px;
        display: flex;
        align-items: center;
        font-size: 15px;
        cursor: pointer;
        &:hover {
            .children {
                opacity: 1;
            }
            background: rgba(0, 0, 0, 0.02);
        }
    }
    .icon {
        width: 14px;
        height: 14px;   
    }
    .text {
        flex: 1;
    }
    .children {
        position: absolute;
        left: calc(100% + 4px);
        top: 0;
        width: 152px;
        opacity: 0;
        transition: all 0.3s ease-in-out;
        background: #FFF;
        box-shadow: 0px 4px 17px 0px rgba(71,88,113,0.3);
        border-radius: 8px;
        .item {
            padding: 0 14px;
        }
    }
}
</style>