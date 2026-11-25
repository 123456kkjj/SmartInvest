<template>
    <div class="general-model-box">
        <div class="general-model-left">
            <div class="g-text-center">
              <div class="wudao-brand">信鸽助手</div>  
                <!-- <img class="wangdao-logo" :src="getBrandLogoUrl" v-if="getBrandLogoUrl" /> -->
                <!-- <img class="wangdao-logo" src="@/assets/img/aiWudaoAssistant/logo.png" v-else /> -->
            </div>
            <div class="menu-box">
                <span class="new-btn cursor-pointer" @click="changeMenuItem('1')">
                    <el-icon class="g-m-r-4" size="16" color="#ffffff">
                        <CirclePlus />
                    </el-icon>
                    新建对话
                </span>
            </div>
            <div class="history-dialogue">
                <!-- <div class="history-header rowFlex">
                    历史对话
                </div> -->
                <div class="history-list">
                    <div class="dialogue-item"
                        :class="{ 'active-dialogue-item': activeHistoryId === item.conversationId }"
                        v-for="(item, index) in historyList" :key="item.id"
                        @click="checkHistoryDetail(item.conversationId, index, item)" :title="item.name">
                        <!-- <img class="g-m-r-4 icon-style" src="@/assets/img/aiWudaoAssistant/purpleInfo.png" alt=""> -->
                        <div class="dialogue-item-cont">{{ item.name }}</div>
                        <p class="rowTimeFlex">
                            <span>{{ item.createTime }}</span>
                            <el-icon
                                :class="{ 'delete-icon': true, 'active-delete-icon': activeHistoryId === item.conversationId }"
                                style="cursor: pointer;" @click.stop="handleDelete(item, index)">
                                <Delete />
                            </el-icon>
                        </p>
                    </div>
                </div>
            </div>
        </div>
        <div class="general-model-right">
            <div class="right-content" id="rightContent">
                <router-view :key="route.name"></router-view>
            </div>
        </div>
    </div>
</template>

<script>
import { defineComponent, onMounted, computed, ref, watch, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { CirclePlus, Delete } from '@element-plus/icons-vue'
import { wudaoDeleteChat, wudaoChatList, wdConfigDefault } from '@/views/wudaoAssistant/wudaoAssistantModel/service/api'
import { ElMessageBox, ElMessage } from "element-plus"
import { getBrandLogoUrl } from '@/utils/env'
import { toDefaultAiAssistant } from '@/utils/auth'
import EventBus from '@/utils/eventBus';
import store from '@/store'

export default defineComponent({
    components: {
        CirclePlus,
        Delete
    },
    props: {
        isChating: {
            type: Boolean,
        }
    },
    setup(props) {
        let timer
        const router = useRouter()
        const route = useRoute()
        const activeHistoryId = ref('')
        const currentMenuIndex = ref('1')
        const historyList = ref([])

        const userId = computed(() => {
            return localStorage.getItem("userId")
        })

        const isHandleTalk = computed(() => {
            return store.getters.vuexIsHandleTalk
        })

        watch(() => route.query, (newQuery, oldQuery) => {
            if (route.fullPath === '/aiAssistant/index') {
                activeHistoryId.value = ''
                currentMenuIndex.value = ''
            }
        }, { deep: true })

        // 选择菜单
        const changeMenuItem = (index) => {
            currentMenuIndex.value = index
            switch (index) {
                case '1': debounce(jumpToNewChat(), 500); break;
                // case '2': debounce(jumpToAssistant(), 500); break;
                // case '3':
                //   router.push({ path: '/aiDoc' });
                //   break;
            }
        }

        // 跳转问答助手
        const jumpToAssistant = async () => {
            try {
                localStorage.setItem('chatQueryAssistant', JSON.stringify({}))
                await router.push({ name: 'answerAssistant' })
                EventBus.emit('addChat', true)
            } catch (error) {
                console.error('路由跳转失败:', error)
            }
        }

        // 新建对话
        const jumpToNewChat = () => {
            if (isHandleTalk.value) {
                ElMessage.warning('正在返回答案中')
                return
            }
            activeHistoryId.value = ''
            let currentModelType = store.getters.chatModelType
            if (currentModelType === 1) {
                toDefaultAiAssistant()
            } else {
                jumpToAssistant()
            }
        }
        // 获取历史对话列表
        const getHistoryList = () => {
          wdConfigDefault().then(res=>{
            localStorage.setItem('defaultConfigInfo', JSON.stringify(res.data))
            wudaoChatList({
                limit: 100,
                configId: res.data.id
            }).then(res => {
                if (res.code === 200) {
                    historyList.value = res.data || []
                }
            })
          })
        }

        // 防抖函数
        const debounce = (fn, wait = 500) => {
            if (timer) {
                clearTimeout(timer)
            }
            timer = setTimeout(fn, wait)
        }

        // 跳转历史对话详情
        const checkHistoryDetail = (id, index, item) => {
            if (isHandleTalk.value) {
                ElMessage.warning('正在返回答案中')
                return
            }
            activeHistoryId.value = item.conversationId
            const query = {
                chatNo: id,
                userId: userId.value
            }
            localStorage.setItem('chatQueryAssistant', JSON.stringify(query))
            store.commit('assistant/setChatModelType', 2)
            router.push({ path: '/aiAssistant/answerAssistant', query: { ...query } })
        }

        // 删除历史对话
        const handleDelete = (item, index) => {
            if (isHandleTalk.value) {
                ElMessage.warning('正在返回答案中')
                return
            }
            ElMessageBox.confirm('确定删除历史对话吗', "提示").then(() => {
                let params = {
                    conversationId: item.conversationId,
                    configId: JSON.parse(localStorage.getItem('defaultConfigInfo')).id
                }
                wudaoDeleteChat(params).then((res) => {
                    if (res.code === 200) {
                        historyList.value = historyList.value.filter(i => i.conversationId !== item.conversationId)
                        ElMessage.success('删除成功')
                        if (activeHistoryId.value == item.conversationId) {
                            jumpToAssistant()
                        }
                    }
                })
            })
        }

        onMounted(() => {
            getHistoryList()
            EventBus.on('getHistory', () => {
                getHistoryList()
            })
        })

        onUnmounted(() => {
            EventBus.off('getHistory')
        })

        return {
            route,
            activeHistoryId,
            userId,
            currentMenuIndex,
            historyList,
            isHandleTalk,
            getBrandLogoUrl,
            changeMenuItem,
            jumpToAssistant,
            jumpToNewChat,
            checkHistoryDetail,
            handleDelete
        }
    }
})
</script>

<style lang="scss" scoped>
.demo-tabs {
    flex: 1;
}

:deep .el-tabs__nav-scroll {
    margin: 0 auto !important;
    display: flex;
    justify-content: center;
}

.law-tabs {
    width: 130px;
    flex: none;

    :deep .el-tabs__nav-scroll {
        display: block;
    }

    :deep(.el-tabs__item) {
        padding: 0 8px;
    }
}

:deep(.el-tabs__content) {
    display: none;
}

.general-model-box {
    width: 100%;
    height: 100%;
    display: flex;
    overflow: hidden;
    background: #dbe5f5;
    background-size: cover;

    :deep .el-tabs__item {
        font-family: PingFangSC-Regular, PingFang SC;
        font-weight: 400;
        color: #333333;
    }

    :deep .el-tabs__nav .is-active {
        color: #fff !important;
    }

    :deep .el-tabs__active-bar {
        height: 3px;
        background-color: #fff;
    }

    .general-model-left {
        display: flex;
        flex-direction: column;
        width: 300px;
        background-image: url('@/assets/img/aiWudaoAssistant/menuBgc.png');
        // background: linear-gradient(149deg, #EAF2FF 42%, #E6E7FE 100%);
        background-size: 100% 100%;

        .icon-style {
            width: 16px;
        }

        .menu-box {
            margin: 10px 20px;

            .new-btn {
                color: #fff;
                display: flex;
                justify-content: center;
                background-color: #2A5BF4;
                padding: 14px;
                border-radius: 5px;
            }

            .el-menu {
                background-color: transparent;
                border: 0;
                margin-bottom: 16px;

                .el-menu-item {
                    border-radius: 5px;
                    margin-bottom: 6px;
                    height: 38px;

                    &:hover {
                        background: #d6d9ff;
                        color: #333333;
                    }

                    &:last-child {
                        margin-bottom: 0;
                    }
                }

                .active-menu-item {
                    background: #d6d9ff;
                }

                .disable-style {
                    filter: grayscale(100%);
                    /* 完全灰度 */
                    opacity: 0.6;
                    /* 可选：降低透明度增强置灰效果 */
                }
            }
        }

        .history-dialogue {
            margin: 0;
            flex: 1;
            overflow: hidden;
            display: flex;
            flex-direction: column;
        }

        .header {
            width: 174px;
            height: 30px;
            background: red;
        }

        .wangdao-logo {
            width: 220px;
            margin: 24px 0;
        }

        .dialogue-btn {
            width: 100px;
            height: 36px;
            background: rgba(255, 255, 255, 0.5);
            box-shadow: 0px 2px 4px 0px rgba(0, 0, 0, 0.1);
            border-radius: 2px;
            border: 1px solid #FFFFFF;
            backdrop-filter: blur(6px);
            text-align: center;
            justify-content: center;
            cursor: pointer;

            &+.dialogue-btn {
                margin-left: 20px;
            }
        }

        .switch-btn {
            width: 78px;
            font-size: 15px;
            color: #0068FB;
            cursor: pointer;

            .toggle {
                width: 20px;
                height: 20px;
                margin-right: 2px;
            }
        }

        .history-list {
            flex: 1;
            width: 100%;
            margin-top: 10px;
            overflow-y: scroll;
            overflow: auto;

            &::-webkit-scrollbar {
                width: 0;
            }
        }

        .history-header {
            width: calc(100% - 34px);
            height: 17px;
            font-family: Source Han Sans, Source Han Sans;
            font-weight: 700;
            font-size: 15px;
            color: #333333;
            line-height: 17px;
            margin-bottom: 22px;
        }

        .dialogue-item {
            margin-bottom: 1px;
            border-radius: 2px;
            padding: 12px 16px;
            height: auto;
            cursor: pointer;
            background: transparent;
            box-sizing: border-box;
            color: #161630;
            border-bottom: 1px solid #fff;

            &:first-child {
                border-top: 1px solid #fff;
            }

            .dialogue-item-cont {
                min-height: 14px;
                cursor: pointer;
                overflow: hidden; //超出隐藏
                text-overflow: ellipsis; //设置超出部分以省略号展示
                white-space: nowrap;
                -webkit-box-orient: vertical; //伸缩盒弹性盒子的排列方式
                margin: 0 0 10px 0;
                font-family: PingFangSC, PingFang SC;
                font-weight: 400;
                font-size: 15px;
            }

            .rowTimeFlex {
                display: flex;
                justify-content: space-between;
                font-family: PingFangSC, PingFang SC;
                font-weight: 400;
                font-size: 13px;
                color: #8A8C8E;
                height: 14px;
            }

            .delete-icon {
                font-size: 15px;
                display: none;

            }

            .active-delete-icon {
                color: #8a8c8e;
            }

            &:hover {
                color: #2A5BF4;
                background: rgba(255, 255, 255, 0.5);

                .delete-icon {
                    display: block;
                    color: #8a8c8e;
                }
            }
        }

        .active-dialogue-item {
            color: #2A5BF4;
            background: rgba(255, 255, 255, 0.5);
        }
    }

    .general-model-right {
        width: calc(100% - 300px);
        // min-width: 1050px;
        height: 100%;
        justify-content: center;
        align-items: center;

        .right-content {
            width: 100%;
            height: 100%;
            overflow: hidden;
        }


    }

}

.tit {
    margin-top: 30px;
    margin-bottom: 30px;
    min-width: 180px;
    font-weight: 500;
}
/* ===== 信鸽智投 · 助手框架 ===== */
.general-model-box {
    background:
        radial-gradient(900px 520px at 6% -8%, #D3FFF2 0%, rgba(211, 255, 242, 0) 60%),
        radial-gradient(760px 500px at 100% -4%, #FFE9DA 0%, rgba(255, 233, 218, 0) 55%),
        #F5FCF9;
    .general-model-left {
        background: linear-gradient(180deg, #FFFFFF 0%, #F5FDFA 60%, #ECFBF5 100%);
        background-image: none;
        border-right: 1px solid #D8EEE7;
        position: relative;
        .wudao-brand {
            line-height: 80px;
            padding-left: 4px;
            font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
            font-size: 20px;
            letter-spacing: .12em;
            color: #0B2A24;
            font-weight: 700;
        }
        .new-btn {
            background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%);
            border-radius: 12px;
            box-shadow: 0 16px 28px -18px rgba(0, 121, 92, .55);
        }
        .el-menu-item {
            border-radius: 12px;
            color: #3D5F56;
            &:hover {
                background: #ECFDF7;
                color: #00795C;
            }
        }
        .active-menu-item {
            background: #ECFDF7 !important;
            color: #00795C !important;
        }
    }
    .general-model-right {
        background: transparent;
    }
}
</style>