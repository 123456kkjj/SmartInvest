const layout = () => import('@/views/layout/wudaoLayout.vue')

const defaultRouter = [
  {
    name: "aiAssistant",
    path: "/aiAssistant",
    component: layout,
    redirect: "/aiAssistant/index",
    children: [
      {
        name: "AssistantIndex",
        path: "/aiAssistant/index",
        component: () =>
          import(
            "@/views/wudaoAssistant/wudaoAssistantModel/index.vue"
          ),
      },
      {
        name: "answerAssistant",
        path: "/aiAssistant/answerAssistant",
        component: () =>
          import(
            "@/views/wudaoAssistant/wudaoAssistantModel/answerAssistant/index.vue"
          ),
      },
    ],
  },
];
export default defaultRouter