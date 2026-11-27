const _import = file => () => import('@/views/' + file + '.vue')

export default [
    {
        path: '/:pathMatch(.*)*',
        name: '404',
        component: _import('layout/components/404'),
        hidden: true,
        meta: {
            title: '404',
        }
    },
    {
        name: 'activate',
        path: '/activate',
        component: _import('license/Activate'),
        meta: {
            title: '软件激活',
        }
    },
    {
        name: 'autoLogin',
        path: '/autoLogin',
        component:  _import('autoLogin/index'),
        meta: {
            title: '登陆',
        }
    },
    // 调试入口：免登录直达标书智写（内容加工）页面，仅本地预览用
    {
        name: 'docEditorDebug',
        path: '/docEditorDebug',
        component: _import('aiDoc/docEditor/index'),
        hidden: true,
        meta: {
            title: '标书智写-预览',
        }
    },
]