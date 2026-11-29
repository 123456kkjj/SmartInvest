const layout = () => import('@/views/layout/aiDocLayout.vue')

/**
 * 个人版路由
 * <p>个人版不注册系统管理路由，仅保留业务功能与模型配置入口。</p>
 */
export default [
  {
    name: 'personalModelConfig',
    path: '/personal/modelConfig',
    component: layout,
    redirect: '/personal/modelConfig/index',
    children: [
      {
        name: 'personalLlmModelConfig',
        path: '/personal/modelConfig/index',
        component: () => import('@/views/system/llmModelConfig/ModelSettings.vue'),
      }
    ]
  }
]
