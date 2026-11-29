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

// 只有明确退出登录/关闭会话才停止正在执行的智能体任务；
// 在应用内切换到模型配置、模板库等模块时，必须保留当前标书工作区和后台任务。
router.beforeEach((to, from, next) => {
    if (to.path === '/login' || to.path === '/logout') {
        stopAllAgentTasks()
    }
    next()
})

router.beforeEach(async (to, from, next) => {  
    // 开启进度条
    NProgress.start()

    // 个人版首次进入先展示授权页（机器码 / 激活码 / 试用剩余天数），
    // 用户点“进入系统”后才进入业务页；同一窗口内不重复拦截。

    // 授权检查（单机版）：TRIAL 也不允许进入业务页，必须先提交激活码。
    // 只有 ACTIVATED（有效授权）和 DISABLED（开发模式）放行。
    if (to.path !== '/activate') {
        const license = await loadLicenseStatus()
        if (license && !['ACTIVATED', 'DISABLED'].includes(license.state)) {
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
    // 结束进度条。
    // 恢复到“招标文件”列表属于明确退出 AI 写作，清掉旧文件/解析/向导；
    // 去模型设置等内部配置页则保留草稿，避免改个设置就丢失当前工作。
    NProgress.done()
    const fromWriting = from.name === 'generateOutline' || from.name === 'docEditor'
    if (fromWriting && to.path === '/aiDoc/myFiles') {
        clearBidDraftOnExit()
    }
});