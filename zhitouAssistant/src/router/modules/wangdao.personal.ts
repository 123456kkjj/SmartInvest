/**
 * 个人版构建：替代 wangdao 路由模块。
 * 只保留根跳转与登录页；不使用动态 import('@/views/' + file)，
 * 避免 webpack 生成全量 views 上下文把企业页面一起打包。
 */
const Login = () => import('@/views/login/index.vue')

export const defaultRouter = [
    {
        path: '/',
        redirect: '/aiDoc',
        name: 'root'
    },
    {
        path: '/login',
        component: Login,
        name: '登陆'
    },
]

export const homeRouter = []
export const lawRouter = []
export const lawCopRouter = []
