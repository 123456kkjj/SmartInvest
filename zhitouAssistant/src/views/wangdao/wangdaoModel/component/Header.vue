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
            <div class="back" @click="goBack" v-if="canShowBack"><img src="@/assets/img/imgBtn.png"/></div>
            <div class="back" v-else></div>
            <div class="modelName">{{ name }}</div>
            <!-- <div class="iconBtn" @click="router.push('/')">
                <img src="@/assets/img/wangdaomodel/home-icon.png" alt="首页" style="width:20px;height:auto"><span style="color:#636060;">首页</span>
            </div> -->
            
            <!-- <div class="iconBtn" @click="toModelCard" v-if="!isLawEnv">
                <el-icon class="g-m-r-4" size="14"><Menu /></el-icon><span style="color:#636060;">助手超市</span>
            </div> -->
            <div class="iconBtn g-m-r-20" @click="toManage" v-if="isAdmin">
                <el-icon class="g-m-r-4" size="14"><Tools /></el-icon><span style="color:#636060;">后台管理</span>
            </div>
            <div class="username">
                <el-dropdown>
                    <div>
                        <!-- <img class="header-head" src="~@/assets/img/wangdaomodel/user-icon.png" /> -->
                        <el-icon class="g-m-r-4" size="14"><UserFilled /></el-icon>
                        <span style="font-size:16px;">{{ username }}</span>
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
        </template>
    </div>
</template>

<script>
import { computed, onBeforeMount, reactive, toRefs } from 'vue'
import { removeLoginInfo } from '@/utils/auth'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import modal from "@/utils/modal"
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

        const goBack = () => {
            history.go(-1)
        }
        const toManage = () => {
            router.push('/system')
        }
        const logOut = () => {
            removeLoginInfo(true)
            router.push('/login')
            store.state.user.rightHeaderNav=[] 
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
            const hasSystemMenu = store.getters?.menus?.some(item => item.url.includes('/system'))
            if(hasSystemMenu){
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
            goBack,
            logOut,
            canShowBack,
            isAdmin,
            isLawEnv,
            isLawCopEnv,
            isOaEnv,
            isHuaduEnv,
            changePassword,
            ...toRefs(state),
            toModelCard,
        }
    }
}
</script>

<style lang="scss" scoped>
.header {
    display: flex;
    align-items: center;
    padding-right: 20px;
    width: 100%;
    height: 48px;
    box-sizing: border-box;
    background: rgba(255,255,255,0.3);
    box-shadow: 0px 2px 10px 0px rgba(0,0,0,0.06);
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
</style>