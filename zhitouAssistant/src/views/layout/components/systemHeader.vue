<template>
    <div class="header rowFlex">
        <div class="header-left">
            <div class="header-logo rowFlex">
                <template v-if="!isNoBrandEnv">
                    <div class="brand-lockup pointer" @click="toHome">
                        <img class="brand-mark" src="@/assets/img/brand/xinge-mark.svg" alt="信鸽智投" />
                        <div class="brand-word">
                            <span class="cn">信鸽智投</span>
                            <span class="en">XINGE&nbsp;·&nbsp;ADMIN&nbsp;CONSOLE</span>
                        </div>
                    </div>
                    <span class="admin-badge">后台管理</span>
                </template>
                <div class="nav-tab rowFlex">
                    <div class="tab-block" v-for="(item, index) in tabArray" :key="index" @click="gotoLink(item.value)">
                        <div class="g-flex">
                            <el-icon color="#FFF" class="g-m-r-6"><ArrowLeftBold /></el-icon>
                            <span>{{ item.title }}</span>
                        </div>
                        <div class="highlight"></div>
                    </div>
                </div>
            </div>
        </div>
        <div class="header-right rowFlex">
            <el-popover placement="bottom" :width="300" trigger="hover" popper-append-to-body="false" popper-class="alarm-popover" :visible="monitorTotal ? undefined : false" :show-after="300">
            <template #reference>
                <el-badge :value="monitorTotal ? monitorTotal : undefined" style="margin-right: 30px" class="rowFlex">
                    <el-icon :size="24" color="#fff" style="cursor: pointer"><Bell /></el-icon>
                </el-badge>
            </template>
            <div class="monitor-title monitor-common">
                我的信息
            </div>
            <div class="monitor-block rowFlex monitor-common" v-for="(item, index) in monitorList" :key="index">
                <div class="block-left">
                    警
                </div>
                <div class="block-right columnFlex">
                    <span>{{ item.alarmMsg }}</span>
                    <span>{{ item.alarmTime }}</span>
                </div>
            </div>
            </el-popover>
            <img class="header-head" src="~@/assets/img/layout/head.png" />
            <el-dropdown>
                <div style="height:20px" >
                    <span class="header-name">{{ username }}</span>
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
</template>
<script lang="ts">
import store from '@/store'
import { defineComponent, computed, ref, toRefs, reactive, onMounted } from "vue"
import { removeLoginInfo } from '@/utils/auth'
import { getUserMonitor } from '@/api/com'
import { useRouter } from "vue-router"
import { Bell } from '@element-plus/icons-vue';
import modal from "@/utils/modal"
import { isNoBrandEnv, isLawEnv, getBrandLogoUrlWhite, getBrandName } from '@/utils/env'
export default defineComponent({
    name: "HeaderIndex",
    props: {
        tabArray: {
            type: Array,
            default: () => {
                return [
                    {
                        title: '返回',
                        value: isLawEnv.value ? '/modelTalk' : '/aiDoc'
                    },
                ]
            }
        }
    },
    components: {
        Bell
    },
    setup() {
        const state = reactive({
            monitorTotal: undefined,
            monitorList: [],
        })
        const router = useRouter()
        // 获取当前登录用户信息
        const username = computed<any>(() => {
            return store.getters?.currentUser?.nickName
        })
        const logOut = () => {
            removeLoginInfo(true)
            router.push('/login')
            store.state.user.rightHeaderNav=[] 
        }
        const changePassword = () => {
            let components = () => import('./Password.vue')
                modal({
                    component: components
                })
        }
        const getMonitorList = () => {
            getUserMonitor(5).then((res: any) => {
                state.monitorTotal = res.data.total
                state.monitorList = res.data.monitors
            })
        }
        const gotoLink = (path) => {
            // router.push(path)
            history.go(-1)
        }
        const toHome = () => {
            // router.push({
            //     path: '/'
            // })
            router.push({
                path: '/aiDoc/generateOutline'
            })
        }
        onMounted(() => {
            // getMonitorList()
        })
        return {
            store,
            logOut,
            gotoLink,
            changePassword,
            username,
            isNoBrandEnv,
            ...toRefs(state),
            getBrandLogoUrlWhite,
            getBrandName,
            toHome,
        }
    }
})
</script>
<style lang="scss" scoped>
.header {
    height: 60px;
    background: linear-gradient(90deg, #4176FF 0%, #5679F8 59%, #335AF3 100%);
    box-shadow: 0px 1px 1px 0px rgba(0,0,0,0.04);
    border-radius: 0px 0px 0px 0px;
    opacity: 1;

    .header-left {
        float: left;
        height: 100%;
        display: flex;
        align-items: center;
        width: calc(100% - 200px);
        background:url("@/assets/img/banner.png") ;
        border-image: linear-gradient(90deg, rgba(156, 213, 255, 1), rgba(156, 213, 255, 0)) 0 0;
    }

    .header-logo {
        padding-left:32px;
        img{
            min-width: 180px;
            height: 32px;
        }
        span{
            font-size: 16px;
            font-weight: 500;
            color: #FFFFFF;
            line-height: 22px;
            padding-left: 23px;
            box-sizing: border-box;
        }
        .tab-block{
            height: 60px;
            margin-right: 32px;
            margin-left: 20px;
            cursor: pointer;
            span{
                padding: 0;
                line-height: 60px;
            }
            .highlight{
                height: 4px;
                width: 32px;
                margin: 0 auto;
                border-radius: 2px;
                margin-top: -8px;
            }
        }
        .tab-block:hover{
            .highlight{
                background: #FFFFFF;
                animation: hidetip .5s;
                animation-fill-mode: forwards;
            }
        }
        @keyframes hidetip {
            from {
                opacity: 0;
            }
            to {
                opacity: 1;
            }
        }
    }

    .header-right {
        width: 200px;
        justify-content: flex-end;
        height: 100%;
        display: flex;
        align-items: center;
        padding-right: 20px;

        .header-message {
            width: 24px;
            height: 24px;
            margin-right: 20px;
        }

        .header-head {
            width: 24px;
            height: 24px;
            margin-right: 8px;

        }


        .header-name {
            font-size: 15px;
            font-family: PingFang SC-Medium, PingFang SC;
            font-weight: 500;
            color: #FFFFFF;
            cursor: pointer;
            line-height: 20px;
        }

        .header-dropdown-icon {
            cursor: pointer;
            position: relative;
            top:2px
        }
    }

    .dropdown-item {
        padding: 0;

        span {
            display: block;
            padding: 0 20px;
        }
    }
}
.tit {
    min-width: 180px;
}
/* ===== 信鸽智投 · 后台顶栏 ===== */
.header {
    background: linear-gradient(100deg, #00795C 0%, #00A97F 52%, #19C6C6 100%);
    box-shadow: 0 8px 24px -18px rgba(0, 121, 92, .55);
    position: relative;
    z-index: 10;
    .header-left {
        background: url('@/assets/img/brand/xinge-pigeon.svg') no-repeat right -20px center / 260px auto;
        border-image: none;
    }
    .header-logo {
        padding-left: 24px;
        .brand-lockup {
            display: flex;
            align-items: center;
            gap: 10px;
            flex-shrink: 0;
        }
        .brand-mark {
            width: 34px;
            height: 34px;
            min-width: 34px;
            filter: drop-shadow(0 6px 12px rgba(0, 60, 45, .25));
        }
        .brand-word {
            display: flex;
            flex-direction: column;
            gap: 3px;
            .cn {
                font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
                font-size: 18px;
                line-height: 1;
                letter-spacing: .12em;
                color: #FFFFFF;
                font-weight: 700;
                padding: 0;
            }
            .en {
                font-size: 7px;
                line-height: 1;
                letter-spacing: .18em;
                color: rgba(255, 255, 255, .72);
                padding: 0;
            }
        }
        .admin-badge {
            margin-left: 14px;
            padding: 3px 9px;
            border-radius: 100px;
            border: 1px solid rgba(255, 255, 255, .35);
            background: rgba(255, 255, 255, .12);
            font-size: 10px;
            letter-spacing: .12em;
            color: #FFFFFF;
        }
        .tab-block {
            height: 60px;
            margin-right: 32px;
            margin-left: 20px;
            span {
                color: #FFFFFF;
            }
            .highlight {
                background: #FFC53D;
                box-shadow: 0 0 0 3px rgba(255, 197, 61, .12);
            }
        }
        .tab-block:hover .highlight {
            background: #FFC53D;
        }
    }
    .header-right {
        .header-head {
            border-radius: 50%;
            border: 1px solid rgba(255, 255, 255, .55);
            background: rgba(255, 255, 255, .15);
            padding: 2px;
            box-sizing: border-box;
        }
        .header-name {
            color: #FFFFFF;
        }
        .el-icon {
            color: #FFFFFF;
        }
    }
}
</style>