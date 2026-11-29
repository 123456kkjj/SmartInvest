<template>
    <div class="header rowFlexBetween">
        <div class="g-flex">
            <span class="back-circle pointer" @click="goBack">
                <svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="m14 6-6 6 6 6" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </span>
            <!-- 返回文案：仅标书审查结果页显示，其他页面不显示 -->
            <span class="goback-text" v-if="showBackText" @click="goBack">返回上一步</span>
        </div>

        <div class="header-mid"><i></i><span>XINGE&nbsp;·&nbsp;MISSION&nbsp;ROUTE</span><i></i></div>

        <div class="g-flex">
            <!-- <div class="iconBtn" @click="toModelCard" v-if="!isLawEnv">
                <el-icon class="g-m-r-4" size="14"><Menu /></el-icon><span style="color:#636060;">助手超市</span>
            </div> -->
            <div class="iconBtn g-m-r-20" @click="toManage" v-if="isAdmin">
                <img class="icon-setting g-m-r-4" src="@/assets/img/aiDoc/tender/icon_setting.png" alt="" /><span>后台管理</span>
            </div>
            <div class="username g-flex" v-if="!isPersonal">
                <el-dropdown>
                    <div class="user-info">
                        <img class="avatar" src="@/assets/img/layout/head.png" alt="" />
                        <span class="name">{{ username }}</span>
                    </div>
                    <template #dropdown>
                        <el-dropdown-menu>
                            <el-dropdown-item @click="logOut">
                                退出
                            </el-dropdown-item>
                            <el-dropdown-item @click="changePassword">
                                密码修改
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
        </div>
    </div>
</template>

<script>
import { computed, onBeforeMount, reactive, toRefs } from 'vue'
import { removeLoginInfo } from '@/utils/auth'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessageBox } from 'element-plus'
import modal from "@/utils/modal"
import { isNoBrandEnv, isLawEnv, getAiDocLogoUrl, getBrandName, isPersonalMode } from '@/utils/env'

export default {
    props:{
        name:{
            type:String
        }
    },
    setup(prop, { emit }){
        const state = reactive({
            userInfo: {},
        })
        const router = useRouter()
        const route = useRoute()
        const store = useStore()
        // 获取当前登录用户信息
        const username = computed(() => {
            return store.getters?.currentUser?.nickName
        })

        // const isLawEnv = computed(() => {
        //     const isLaw = process.env.VUE_APP_MODE === 'law'
        //     return isLaw
        // })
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
            const show = name !== '通用大模型' && !isLawEnv.value
            return show
        })
        // 返回按钮文案仅标书审查结果页显示
        const showBackText = computed(() => route.name === 'bidReviewResult')

        const toHome = () => {
            router.push('/')
            router.push('/aiDoc/generateOutline')
        }
        const toManage = () => {
            router.push('/system')
        }
        // 个人版的模型配置入口
        const isPersonal = isPersonalMode
        const toModelConfig = () => {
            router.push('/personal/modelConfig')
        }
        const logOut = () => {
            removeLoginInfo(true)
            router.push('/login')
            store.state.user.rightHeaderNav=[] 
        }
        // 是否仍停留在 AI 写作相关页（向导 / 标书智写）：
        // 这两类页面视觉一致，回退到其中一个用户仍会觉得“没退出去”
        const isAiWritingPath = (path) => /^\/aiDoc\/(generateOutline|docEditor)/.test(String(path || ''))
        // 登录页/免登录页不能作为回退目标：登录后历史记录上一页就是 /login，
        // 点“返回”会退回登录页，看起来像被退出系统
        const unsafeBackPaths = ['/', '/login', '/autoLogin', '/404', '/docEditorDebug']
        // 安全返回：历史无上一页（登录重定向/直达进入）、上一页仍是 AI 写作页、
        // 或上一页是登录相关页面时，回退不会真正离开，统一回落到“我的文档”
        const exitTo = (fallback = '/aiDoc/myFiles') => {
            const historyState = router.options.history.state || {}
            if (!historyState.back || isAiWritingPath(historyState.back) || unsafeBackPaths.includes(historyState.back)) {
                router.push(fallback)
                return
            }
            router.back()
            setTimeout(() => {
                if (isAiWritingPath(router.currentRoute.value.fullPath)) {
                    router.push(fallback)
                }
            }, 500)
        }
        const goBack = () => {
            // AI写作向导页：返回前需用户确认，防止误退出丢失写作进度
            if (route.name === 'generateOutline') {
                ElMessageBox.confirm('退出后将丢失当前AI写作进度，确定退出AI写作吗？', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning',
                }).then(() => {
                    exitTo()
                }).catch(() => {})
                return
            }
            // 标书智写：浏览器历史可能无上一页（登录重定向/直达进入时 go(-1) 无效），显式返回 AI写作向导（招标文件解析）
            if (route.name === 'docEditor') {
                router.push('/aiDoc/generateOutline')
                return
            }
            exitTo()
        }
        // 停止TTS
        const stopTTS = () => {
            emit('stopTTS')
        }
        const toModelCard = () => {
            stopTTS()
            router.push('/modelCardList')
        }
        const changePassword = () => {
            let components = () => import('@/views/layout/components/Password.vue')
                modal({
                    component: components
                })
        }
        const isAdmin = computed(() => {
            // 个人版不提供后台管理入口
            if (isPersonal.value) {
                return false
            }
            const hasSystemMenu = store.getters?.menus?.some(item => item.url.includes('/system'))
            if(hasSystemMenu){
                return true
            }else{
                return false
            }

        })
        const isDocEditor = computed(() => {
            const hasDocEditorMenu = store.getters?.currentRoute === '/aiDoc/docEditor'; 
            if(hasDocEditorMenu){
                return true
            }else{
                return false
            }

        })
        onBeforeMount(() => {
        })
        return {
            router,
            store,
            toManage,
            username,
            logOut,
            canShowBack,
            showBackText,
            isAdmin,
            isPersonal,
            toModelConfig,
            isLawEnv,
            isLawCopEnv,
            isOaEnv,
            isHuaduEnv,
            changePassword,
            ...toRefs(state),
            toModelCard,
            isNoBrandEnv,
            getAiDocLogoUrl,
            getBrandName,
            toHome,
            goBack,
            isDocEditor
        }
    }
}
</script>

<style lang="scss" scoped>
.header {
    padding: 0 20px;
    width: 100%;
    height: 48px;
    box-sizing: border-box;
    background: transparent;
    z-index: 1;
    .goback {
        margin-top: 5px;
    }
    .goback-text {
        margin: 5px 0 0 8px;
        font-size: 15px;
        line-height: 20px;
        color: #1D2129;
        cursor: pointer;
        &:hover {
            color: #2B6CF6;
        }
    }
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
    // img {
    //     width: 25px;
    //     height: 25px; 
    //     margin-right: 5px;
    // }
    .iconBtn {
        display: flex;
        align-items: center;
        width: 100px;
        text-align: center;
        cursor: pointer;
        font-size: 15px;
        color: #1D2129;
        .icon-setting {
            width: 14px;
            height: 14px;
        }
        &+.iconBtn {
            margin-left: 20px;
        }
    }
    .username {
        text-align: center;
        cursor: pointer;
        .user-info {
            display: flex;
            align-items: center;
        }
        .avatar {
            width: 28px;
            height: 28px;
            border-radius: 50%;
            background: #EAF1FE;
            padding: 3px;
            box-sizing: border-box;
            margin-right: 8px;
        }
        .name {
            font-size: 15px;
            color: #1D2129;
        }
        img {
            vertical-align: middle;
        }
    }
}
/* ===== 信鸽智投 · 翡翠顶栏 ===== */
.header {
    padding: 0 24px;
    height: 48px;
    background: rgba(255, 255, 255, .62);
    backdrop-filter: blur(14px);
    border-bottom: 1px solid #D8EEE7;
    .goback-text {
        color: #3D5F56;
        &:hover {
            color: #00795C;
        }
    }
    .back {
        color: #5A7B73;
    }
    .modelName {
        color: #0B2A24;
    }
    .iconBtn {
        color: #3D5F56;
        &:hover {
            color: #00795C;
        }
    }
    .username {
        .avatar {
            width: 30px;
            height: 30px;
            padding: 0;
            background: linear-gradient(135deg, #00795C, #00A97F 55%, #19C6C6);
            box-shadow: 0 8px 16px -10px rgba(0, 121, 92, .7);
        }
        .name {
            color: #0B2A24;
        }
    }
}
.header-mid {
    position: absolute;
    left: 50%;
    top: 50%;
    transform: translate(-50%, -50%);
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 9px;
    letter-spacing: .24em;
    color: #8AA9A0;
    pointer-events: none;
    i {
        display: block;
        width: 24px;
        height: 1px;
        background: linear-gradient(90deg, transparent, #C9A227);
        &:last-child {
            background: linear-gradient(90deg, #C9A227, transparent);
        }
    }
}
.back-circle {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 30px;
    height: 30px;
    border-radius: 50%;
    background: #FFFFFF;
    border: 1px solid #D8EEE7;
    color: #5A7B73;
    box-shadow: 0 8px 16px -12px rgba(7, 86, 66, .4);
    transition: color .2s, background .2s, transform .2s;
    svg {
        width: 14px;
        height: 14px;
    }
    &:hover {
        color: #00795C;
        background: #ECFDF7;
        transform: translateX(-1px);
    }
}
</style>