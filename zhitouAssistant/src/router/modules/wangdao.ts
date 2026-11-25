const _import = file => () => import('@/views/' + file + '.vue')

const homeRouter = [
    {
        path: '/toTalkConversion',
        component:  _import('wangdao/wangdaoModel/toTalkConversion/index'),
        name: 'toTalkConversion'
    },
]
// 默认模式（标书智投）：根路径进入标书工作台，悟道首页不再作为落地页
const defaultRouter = [
    {
        path: '/',
        redirect: '/aiDoc',
        name: 'root'
    },
    ...homeRouter,
    {
        path: '/login',
        component:  _import('login/index'),
        name: '登陆'
    },
]
// 法务/花都等模式仍以悟道首页为落地页
const otherModeHomeRouter = [
    {
        path: '/',
        redirect: '/toTalkConversion',
        name: 'root'
    },
    ...homeRouter,
]
const lawRouter = [
    ...otherModeHomeRouter,
    {
        path: '/modelTalk',
        component:  _import('wangdao/wangdaoModel/modelTalk/modelTalk'),
        name: '通用大模型'
    },
    {
        path: '/login',
        component:  _import('login/index'),
        name: '登陆'
    },
]
const lawCopRouter = [
    ...otherModeHomeRouter,
    {
        path: '/modelTalk',
        component:  _import('wangdao/wangdaoModel/modelTalk/modelTalk'),
        name: '通用大模型'
    },
]
export {
    defaultRouter,
    lawRouter,
    lawCopRouter,
    homeRouter,
}