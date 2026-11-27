import router from './index'
import { ElNotification,ElMessage, ElMessageBox } from 'element-plus';
import NProgress from 'nprogress' // progress bar
import 'nprogress/nprogress.css' // progress bar style
import { getToken,getMenuRole,removeLoginInfo, getFirstMenu,checkTimeOut} from '@/utils/auth' // get token from cookie
import store from '@/store'
import { appLogin, oaLogin } from "@/views/login/api";
import { setToken, setDefaultModel } from "@/utils/auth";
import { getNearRoute, isNeedRedirect } from '@/utils';
import { stopAllAgentTasks } from '@/agent/task'
import { loadAppInfo, isPersonalMode, loadLicenseStatus } from '@/utils/env'
import request from '@/utils/request'
import { clearBidDraftOnExit } from '@/views/aiDoc/outline/components/service/draftStore'

// 应用形态（个人版/企业版）：loadAppInfo 内部幂等，main.ts 启动时已优先拉取
const syncAppMode = async () => {
    await loadAppInfo()
}

// 个人版自动登录只尝试一次，避免失败后死循环
let autoLoginTried = false

// 路由切换（含浏览器返回/前进）：放弃并停止进行中的智能体响应
router.beforeEach((to, from, next) => {
    stopAllAgentTasks()
    next()
})

router.beforeEach(async (to, from, next) => {  
    // 开启进度条
    NProgress.start()

    // 授权检查（单机版）：未激活/已过期时，除激活页外统一跳激活页
    if (to.path !== '/activate') {
        const license = await loadLicenseStatus()
        if (license && (license.state === 'EXPIRED' || license.state === 'INVALID')) {
            NProgress.done()
            next('/activate')
            return
        }
    }

    // 当url用token登陆，则直接登陆（旧单点登陆逻辑，后续请在autoLogin处理）
    const token = to.query.token
    const isFromOa = to.query.from === 'oa'
    const isCopLogin = process.env.VUE_APP_MODE === 'lawCopLogin'
    const isOaLogin = process.env.VUE_APP_MODE === 'oa'
    if(isCopLogin && token){
        await appLogin({token: token,modelCode:to.query.modelCode}).then(async (res) => {
            setToken(res.data.token);
            await setDefaultModel(to, from, next, 'LegalRiskHelper')
        }).catch(()=>next('/404'))
    }
    else if (isOaLogin && isFromOa) {
        await oaLogin({from: 'oa'}).then(async (res) => {
            setToken(res.data.token);
            await setDefaultModel(to, from, next)
        }).catch(()=>next('/404'))
    }

    // 检查token是否过期
    checkTimeOut()
    // 是否存在token
    const hasToken = getToken()
    if (hasToken) {
        await syncAppMode()
        // 个人版不提供后台管理：禁止直接访问 /system 路由（一套产物运行时切换）
        if (isPersonalMode.value && to.path.startsWith('/system')) {
            next('/404')
            return
        }
        // 需要重定向的路由（企业版登录后进入系统管理首页）
        if (!isPersonalMode.value && isNeedRedirect(to.path)) {
            const p = getNearRoute(to.path)
            next(p)
            return
        }

        next()
    } else {
        // 个人版：无 token 时尝试后台自动登录（打开即用）
        await syncAppMode()
        if (isPersonalMode.value && !autoLoginTried) {
            autoLoginTried = true
            try {
                const res: any = await request({ url: '/app/auto-login', method: 'post' })
                const newToken = res?.data?.Authorization || res?.data?.token
                if (newToken) {
                    setToken(newToken)
                    localStorage.setItem('clientId', String(Math.random() * 10000000).slice(0, 6))
                    try {
                        // 与正常登录一致：加载用户信息、菜单、权限
                        await store.dispatch('user/getUserInfo')
                    } catch (e) {
                        // 加载失败不阻塞进入，避免死循环
                    }
                    const target = (to.path === '/login' || to.path === '/') ? '/aiDoc/myFiles' : to.path
                    next({ path: target, query: to.query, replace: true })
                    return
                }
            } catch (e) {
                // 未激活 / 内置账号不存在等：继续走登录或激活页
            }
        }
        const loginFree = ['/', '/login','/404', '/autoLogin', '/docEditorDebug'] // 免登录路径
        const isFreePath = loginFree.includes(to.path)
        if (isFreePath) {
            next()
        } else {
            next('/login')
        }
    }
});

router.afterEach((to, from) => {
    // 结束进度条
    NProgress.done()
    // 离开“招标文件解析/写作向导”到其他页面（返回我的文档、浏览器返回、退出等）视为放弃本次任务，
    // 清空本地草稿与会话缓存，避免下次进入还挂着上次的文件；
    // 进入标书智写编辑器属于正常流程，不清；刷新页面不走路由钩子，仍可恢复进度
    if (from.name === 'generateOutline' && to.name !== 'docEditor') {
        clearBidDraftOnExit()
    }
});