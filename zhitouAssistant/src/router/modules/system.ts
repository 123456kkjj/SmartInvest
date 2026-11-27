const _import = file => () => import('@/views/' + file + '.vue')
import Layout from '@/views/layout/systemLayout.vue';

export default [
  {
    icon: "page",
    title: "系统管理",
    path: "/system",
    component: Layout,
    children: [
      {
        title: "悟道应用管理",
        path: "/system/aiAssistantManage/index",
        name: "aiAssistantManage",
        component: _import("system/aiAssistantManage/index"),
      },
      {
        title: "用户管理",
        path: "/system/user",
        name: "user",
        component: _import("system/user/index"),
      },
      {
        title: "角色管理",
        path: "/system/role",
        name: "role",
        component: _import("system/role/index"),
      },
      {
        title: "字典管理",
        path: "/system/dict",
        name: "dict",
        component: _import("system/dict/index"),
      },
      {
        title: "菜单管理",
        path: "/system/menu",
        name: "menu",
        component: _import("system/menu/index"),
      },
      {
        title: "大模型管理",
        path: "/system/chat",
        name: "chat",
        component: _import("system/chat/index"),
      },
      {
        title: "模型管理",
        path: "/system/modelManage",
        name: "modelManage",
        component: _import("system/modelManage/index"),
      },
      {
        title: "模型配置",
        path: "/system/llmModelConfig",
        name: "llmModelConfig",
        component: _import("system/llmModelConfig/index"),
      },
      {
        title: "提问记录",
        path: "/system/feedback",
        name: "feedback",
        component: _import("system/feedback/index"),
      },
      {
        title: "水印设置",
        path: "/system/watermark",
        name: "watermark",
        component: _import("system/watermarkSetting/index"),
      },
      {
        title: "申请管理",
        path: "/system/auth",
        name: "auth",
        component: _import("system/auth/index"),
      },
      {
        title: "登录日志",
        path: "/system/loginlog",
        name: "loginlog",
        component: _import("system/loginLog/index"),
      },
      {
        title: "意见反馈",
        path: "/system/feedbackrecord",
        name: "feedbackrecord",
        component: _import("system/feedbackRecord/index"),
      },
      {
        title: "错误日志",
        path: "/system/errorLog",
        name: "errorLog",
        component: _import("system/errorLog/index"),
      },
      {
        title: "讯飞调用日志",
        path: "/system/xfLog",
        name: "xfLog",
        component: _import("system/xfLog/index"),
      },
      {
        title: "系统参数配置",
        path: "/system/systemDict",
        name: "systemDict",
        component: _import("system/systemDict/index"),
      },
      {
        title: "文件管理",
        path: "/system/fileManage",
        name: "fileManage",
        component: _import("system/fileManage/index"),
      },
      {
        title: "文档写作管理",
        path: "/system/aiDocManage",
        name: "aiDocManage",
        children: [
          {
            title: "模版管理",
            path: "/system/aiDocManage/templateManage",
            name: "aiDocManageTemplateManage",
            component: _import("system/aiDocManage/templateManage/index"),
          },
          {
            title: "编辑模板",
            path: "/system/aiDocManage/templateEdit",
            name: "aiDocManageTemplateEdit",
            component: _import("system/aiDocManage/templateManage/component/templateEdit"),
          },
          {
            title: "金句库",
            path: "/system/aiDocManage/sentence",
            name: "aiDocManageSentence",
            component: _import("system/aiDocManage/sentence/index"),
          },
          {
            title: "范文库",
            path: "/system/aiDocManage/article",
            name: "aiDocManageArticle",
            component: _import("system/aiDocManage/article/index"),
          },
          {
            title: "编辑范文",
            path: "/system/aiDocManage/articleEdit",
            name: "aiDocManageArticleEdit",
            component: _import("system/aiDocManage/article/component/articleEdit"),
          },
          {
            title: "校对配置",
            path: "/system/aiDocManage/checkType",
            name: "aiDocManageCheckType",
            component: _import("system/aiDocManage/checkType/index"),
          },
        ]
      },
    ],
  },
];