const layout = () => import('@/views/layout/aiDocLayout.vue')

const defaultRouter = [
    {
        name: 'aiDoc',
        path: '/aiDoc',
        component: layout,
        redirect: '/aiDoc/generateOutline',
        children: [
            {
                name: 'generateOutline',
                path: '/aiDoc/generateOutline',
                component:  () => import('@/views/aiDoc/outline/index.vue'),
            },
            {
                name: 'docEditor',
                path: '/aiDoc/docEditor',
                component:  () => import('@/views/aiDoc/docEditor/index.vue'),
            },
            {
                name: 'onlyofficeTest',
                path: '/aiDoc/onlyofficeTest',
                component:  () => import('@/views/aiDoc/docEditor/onlyofficeTest.vue'),
            },
            {
                name: 'myFiles',
                path: '/aiDoc/myFiles',
                component:  () => import('@/views/aiDoc/myFiles/index.vue'),
            },
            {
                name: 'assets',
                path: '/aiDoc/assets',
                component:  () => import('@/views/aiDoc/assets/index.vue'),
            },
            {
                name: 'sentence',
                path: '/aiDoc/sentence',
                component:  () => import('@/views/aiDoc/sentence/index.vue'),
            },
            {
                name: 'article',
                path: '/aiDoc/article',
                component:  () => import('@/views/aiDoc/article/index.vue'),
            },
            {
                name: 'template',
                path: '/aiDoc/template',
                component:  () => import('@/views/aiDoc/template/index.vue'),
            },
            {
                name: 'knowledge',
                path: '/aiDoc/knowledge',
                component:  () => import('@/views/aiDoc/knowledge/index.vue'),
            },
            {
                name: 'pictures',
                path: '/aiDoc/pictures',
                component:  () => import('@/views/aiDoc/pictures/index.vue'),
            },
            {
                name: 'filePreview',
                path: '/aiDoc/filePreview',
                component:  () => import('@/views/aiDoc/filePreview/index.vue'),
            },
            {
                name: 'fileContrast',
                path: '/aiDoc/fileContrast',
                component:  () => import('@/views/aiDoc/fileContrast/index.vue'),
            },
            {
                name: 'fileContrastDetail',
                path: '/aiDoc/fileContrast/detail',
                component:  () => import('@/views/aiDoc/fileContrast/components/detail.vue'),
            },
            {
                name: 'bidReview',
                path: '/aiDoc/bidReview',
                component:  () => import('@/views/aiDoc/bidReview/index.vue'),
            },
            {
                name: 'bidReviewResult',
                path: '/aiDoc/bidReview/result',
                component:  () => import('@/views/aiDoc/bidReview/result.vue'),
            },
        ]
    },
]
export default defaultRouter