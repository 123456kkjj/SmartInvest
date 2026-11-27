import { createRouter, createWebHashHistory, RouteRecordRaw,Router } from 'vue-router'
// routes modules
import whiteList from './modules/whiteList' // 白名单
import system from './modules/system' // 系统管理
import personal from './modules/personal' // 个人版(不含系统管理)

import { defaultRouter, lawRouter, lawCopRouter, homeRouter } from './modules/wangdao' // 业务路由
import aiDocRouter from './modules/aiDoc' // 业务路由

const isLaw = process.env.VUE_APP_MODE === 'law'
const isLawCop = process.env.VUE_APP_MODE === 'lawCopLogin'
const isOa = process.env.VUE_APP_MODE === 'oa'
const isHuadu = process.env.VUE_APP_MODE === 'huadu'

// 个人版/企业版改为运行时按 GET /app/info 的 mode 判断（见 router/guard.ts）：
// 路由全量注册，个人版在守卫中拦截 /system，实现同一套产物运行时切换。
let r: any = [...system, ...whiteList, ...personal]
if (isLaw) {
  r = [...r, ...lawRouter]
} else if (isLawCop) {
  r = [...r, ...lawCopRouter]
} else if (isOa) {
  r = [...r, ...lawCopRouter]
} else if (isHuadu) {
  r = [...r, ...homeRouter]
} else {
  // 悟道平台（问答/助手超市/GI问答）已下线，仅保留登录路由与标书智投
  r = [...r, ...defaultRouter, ...aiDocRouter]
}
export const fullRouter: any = r
// 企业版登录后重定向到系统管理首页；个人版在守卫中跳过该重定向
export const redirectRouter = ['/system']

// export const asyncRouterMap:any = fullRouter

export const routes: Array<RouteRecordRaw> = fullRouter

const router = createRouter({
  history: createWebHashHistory(process.env.BASE_URL),
  routes
})

export default router
