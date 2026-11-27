<template>
    <div class="header">
        <template v-if="isLawCopEnv || isOaEnv || isHuaduEnv">
            <div class="modelName">{{ name }}</div>
            <div class="username">
                <div>
                    <img class="header-head vert-m" src="~@/assets/img/wangdaomodel/user-icon.png" />
                    <span class="vert-m" style="font-size:16px;">{{ username }}</span>
                </div>
            </div>
        </template>
        <template v-else>
            <div class="back" @click="goBack" v-if="canShowBack"><img src="@/assets/img/imgBtn.png" /></div>
            <div class="back" v-else></div>
            <div class="modelName">{{ name }}</div>
            <div class="username cursor-pointer">
                <el-dropdown popper-class="popper-box">
                    <div>
                        <el-icon class="g-m-r-4" size="14">
                            <UserFilled />
                        </el-icon>
                        <span style="font-size:16px;">{{ username }}</span>
                    </div>
                    <template #dropdown>
                        <el-dropdown-menu class="dropdown-menu">
                            <el-dropdown-item @click="toManage">
                                <i class="icon-style icon-doc"></i>
                                后台管理
                            </el-dropdown-item>
                            <el-dropdown-item @click="changePassword">
                                <i class="icon-style icon-lock"></i>
                                密码修改
                            </el-dropdown-item>
                            <el-dropdown-item @click="logOut">
                                <i class="icon-style icon-exit"></i>
                                退出登录
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
        </template>
    </div>
</template>

<script>
import { computed, reactive, toRefs } from 'vue'
import { removeLoginInfo } from '@/utils/auth'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from "element-plus";
import modal from "@/utils/modal"
import EventBus from '@/utils/eventBus'
export default {
    props: {
        name: {
            type: String
        }
    },
    setup(prop, { emit }) {
        const state = reactive({
            userInfo: {},
        })
        const router = useRouter()
        const store = useStore()
        // 是否正在对话
        const isHandleTalk = computed(() => {
            return store.getters.vuexIsHandleTalk
        })
        // 获取当前登录用户信息
        const username = computed(() => {
            return store.getters?.currentUser?.nickName
        })
        const isLawEnv = computed(() => {
            const extend = ['law', 'lawCopLogin', 'oa', 'huadu']
            const isLaw = extend.includes(process.env.VUE_APP_MODE)
            return isLaw
        })
        const isLawCopEnv = computed(() => {
            const isLawCop = process.env.VUE_APP_MODE === 'lawCopLogin'
            return isLawCop
        })
        const isOaEnv = computed(() => {
            const isOA = process.env.VUE_APP_MODE === 'oa'
            return isOA
        })
        const isHuaduEnv = computed(() => {
            const isHuadu = process.env.VUE_APP_MODE === 'huadu'
            return isHuadu
        })
        const canShowBack = computed(() => {
            const wudaoHome = '/aiAssistant/index'
            const isInWudaoHome = router.currentRoute.value.path === wudaoHome
            const show = name !== '通用大模型' && !isLawEnv.value && !isInWudaoHome
            return show
        })

        const goBack = () => {
            if (isHandleTalk.value) {
                ElMessage.warning('正在返回答案中')
                return
            }
            emit('goBack')
        }
        const toManage = () => {
            if (isHandleTalk.value){
                EventBus.emit('stopTalking')
            }
            router.push('/system')
        }
        const logOut = () => {
            removeLoginInfo(true)
            router.push('/login')
            store.state.user.rightHeaderNav = []
        }
        const changePassword = () => {
            let components = () => import('@/views/layout/components/Password.vue')
            modal({
                component: components
            })
        }
        const isAdmin = computed(() => {
            const hasSystemMenu = store.getters?.menus?.some(item => item.url.includes('/system'))
            if (hasSystemMenu) {
                return true
            } else {
                return false
            }

        })
        return {
            router,
            store,
            username,
            goBack,
            toManage,
            logOut,
            canShowBack,
            isAdmin,
            isLawEnv,
            isLawCopEnv,
            isOaEnv,
            isHuaduEnv,
            changePassword,
            ...toRefs(state),
        }
    }
}
</script>

<style lang="scss" scoped>
.header {
    display: flex;
    flex-shrink: 0;
    align-items: center;
    padding-right: 20px;
    width: 100%;
    height: 48px;
    box-sizing: border-box;
    background: #edf3fb;
    box-shadow: 0px 2px 10px 0px rgba(0, 0, 0, 0.06);
    z-index: 1;

    .back {
        width: 100px;
        text-align: center;
        cursor: pointer;
        color: #636060;
    }

    .modelName {
        width: calc(100% - 500px);
        text-align: center;
        font-size: 16px;
        color: #424040;
        flex-grow: 1;
    }

    img {
        width: 25px;
        height: 25px;
        margin-right: 5px;
    }

    .iconBtn {
        display: flex;
        align-items: center;
        width: 100px;
        text-align: center;
        cursor: pointer;

        &+.iconBtn {
            margin-left: 20px;
        }
    }

    .username {
        text-align: center;
        cursor: pointer;

        img {
            vertical-align: middle;
        }
    }
}

.popper-box {
    .el-dropdown-menu {
        width: 150px;

        :deep(.el-dropdown-menu__item) {
            padding: 10px;
            margin: 5px;
            border-radius: 5px;

            .icon-style {
                width: 14px;
                height: 14px;
                display: inline-block;
                margin-right: 5px;
            }

            .icon-doc {
                background: url("@/assets/img/aiWudaoAssistant/icon-doc.png") no-repeat;
                background-size: 100% 100%;
            }

            .icon-lock {
                background: url("@/assets/img/aiWudaoAssistant/icon-lock.png") no-repeat;
                background-size: 100% 100%;
            }

            .icon-exit {
                background: url("@/assets/img/aiWudaoAssistant/icon-exit.png") no-repeat;
                background-size: 100% 100%;
            }

            &:hover {
                background-color: rgba(42, 91, 244, 0.1);
                color: #2A5BF4;

                .icon-doc {
                    background: url("@/assets/img/aiWudaoAssistant/light-icon-doc.png") no-repeat;
                    background-size: 100% 100%;
                }

                .icon-lock {
                    background: url("@/assets/img/aiWudaoAssistant/light-icon-lock.png") no-repeat;
                    background-size: 100% 100%;
                }

                .icon-exit {
                    background: url("@/assets/img/aiWudaoAssistant/light-icon-exit.png") no-repeat;
                    background-size: 100% 100%;
                }
            }
        }
    }
}
</style>