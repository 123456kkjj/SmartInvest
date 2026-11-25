const _import = (file) => () => import("@/views/" + file + ".vue");

const wendaRouter = [
  {
    path: "/wenda",
    component: _import("wangdao/wangdaoModel/aiWenda/index"),
    name: "GI问答",
  },
  {
    path: "/echarts-bar",
    component: _import("wangdao/wangdaoModel/aiWenda/echarts/Bar"),
    name: "GI问答echarts-bar",
  },
  {
    path: "/ui-wenda",
    component: _import("wangdao/wangdaoModel/aiWenda/uiIndex"),
    name: "GI问答UI",
  },
]
export { wendaRouter };
