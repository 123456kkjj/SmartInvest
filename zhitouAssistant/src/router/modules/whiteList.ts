export default [
    {
        path: '/:pathMatch(.*)*',
        name: '404',
        component: () => import('@/views/layout/components/404.vue'),
        hidden: true,
        meta: {
            title: '404',
        }
    },
    {
        name: 'activate',
        path: '/activate',
        component: () => import('@/views/license/Activate.vue'),
        meta: {
            title: '软件激活',
        }
    },
    {
        name: 'autoLogin',
        path: '/autoLogin',
        component: () => import('@/views/autoLogin/index.vue'),
        meta: {
            title: '登陆',
        }
    },
    // 调试入口：免登录直达标书智写（内容加工）页面，仅本地预览用
    {
        name: 'docEditorDebug',
        path: '/docEditorDebug',
        component: () => import('@/views/aiDoc/docEditor/index.vue'),
        hidden: true,
        meta: {
            title: '标书智写-预览',
        }
    },
]
