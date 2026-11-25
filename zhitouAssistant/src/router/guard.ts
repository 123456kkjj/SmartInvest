import router from './index'
import { ElNotification,ElMessage, ElMessageBox } from 'element-plus';
import NProgress from 'nprogress' // progress bar
import 'nprogress/nprogress.css' // progress bar style
import { getToken,getMenuRole,removeLoginInfo, getFirstMenu,checkTimeOut} from '@/utils/auth' // get token from cookie
import store from '@/store'
import { appLogin, oaLogin } from "@/views/login/api";
import { setToken, setDefaultModel } from "@/utils/auth";
import { getNearRoute, isNeedRedirect } from '@/utils';
import { stopAllAgentTasks } from '@/utils/agentTask'

// 路由切换（含浏览器返回/前进）：放弃并停止进行中的智能体响应
router.beforeEach((to, from, next) => {
    stopAllAgentTasks()
    next()
})

router.beforeEach(async (to, from, next) => {  
    // 开启进度条
    NProgress.start()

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
        // 需要重定向的路由
        if (isNeedRedirect(to.path)) {
            const p = getNearRoute(to.path)
            next(p)
            return
        }

        next()
    } else {
        const loginFree = ['/', '/login','/404', '/autoLogin', '/docEditorDebug'] // 免登录路径
        const isFreePath = loginFree.includes(to.path)
        if (isFreePath) {
            next()
        } else {
            next('/login')
        }
    }
});

router.afterEach((to) => {
    // 结束进度条
    NProgress.done()
});