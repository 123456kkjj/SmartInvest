import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import './router/guard'
// 引入 ElementUI
import ElementPlus from 'element-plus'
import store from './store'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import '@/assets/css/global.scss'
import '@/assets/css/reset.scss'
// 引入需全局注册组件
import comp from './components/index'
import { install as installInsertDom } from './utils/insertDom'
import '@/theme/blue.scss'
import '@/assets/css/xinge.scss'

import divDrag from '@/utils/divDrag'
import Directives from "@/utils/directives"
import divLeftDrag from "@/utils/divLeftDrag"
import { loadAppInfo, loadLicenseStatus } from '@/utils/env'
// highlightjs
import hljs from 'highlight.js';
import 'animate.css';

import * as ElementPlusIconsVue from '@element-plus/icons-vue'
const app = createApp(App)
import {install as modal} from "@/utils/modal"
import vue3videoPlay from 'vue3-video-play' // 引入组件
import 'vue3-video-play/dist/style.css' // 引入css

// GI问答-图表组件
import echarts from '@/components/echarts/utils/echarts';
import BaseChart from '@/components/echarts/Index.vue';
app.provide('echarts', echarts);
app.component('BaseChart', BaseChart);

app.config.globalProperties.$icons = []
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
  app.config.globalProperties.$icons.push(key)
}
// 注册全局组件
for ( const k in comp ) {
    app.component( k, comp[k] )
}
  
// 全局样式
app.use(ElementPlus, { locale: zhCn});
installInsertDom(app) // 这一步要保证在 use(ElementPlus) 之后
app.use(store)
app.use(router)
app.use(modal)
app.use(divDrag)
app.use(Directives)
app.use(divLeftDrag)
app.use(vue3videoPlay)
// 启动前先拉取应用形态（个人版/企业版），保证首屏与路由按服务端配置渲染；
// 请求失败不阻塞启动，沿用本地缓存或默认企业版
Promise.allSettled([loadAppInfo(), loadLicenseStatus()]).finally(() => {
  app.mount('#app')
})
