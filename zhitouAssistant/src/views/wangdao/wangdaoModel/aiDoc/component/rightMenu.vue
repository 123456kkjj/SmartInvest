<template>
    <div class="container" contenteditable="false">
        <div class="tit">
            <img class="icon" src="@/assets/img/aiDoc/bot.png" alt="">
            <span>AI助手</span>
        </div>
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
                // { title: '问数', icon: 'icon_askQuestion' },
                { title: '续写', icon: 'icon_continue' },
                { title: '缩短篇幅', icon: 'icon_shorten' },
                { title: '扩写篇幅', icon: 'icon_expand' },
                {
                    title: '润色',
                    icon: 'icon_polish',
                    children: [
                        { title: '口语化' },
                        { title: '更活泼' },
                        { title: '更正式' },
                        { title: '党政风' },
                    ]
                },
                { title: '提问', icon: 'icon_askQuestion' },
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
    width: 216px;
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
    li {
        position: relative;
        padding: 0 14px;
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