import store from '@/store'
import { computed, ref } from 'vue'
import request from '@/utils/request'

// 获取preference字典的value值
export const getPreferenceValue = (preferenceLabel) => {
  const system_preference = store.getters.system_preference
  const obj = system_preference?.find(item => item.label === preferenceLabel)
  const val = obj?.value
  return val
}
// 获取preference字典的value值，判断是否url，并返回url
const getPreferenceUrl = (preferenceLabel) => {
  const val = getPreferenceValue(preferenceLabel)
  const isHttpUrl = /^(https?:\/\/|\/)/?.test(val)
  return isHttpUrl ? val : ''
}
// 是否为无品牌环境
export const isNoBrandEnv = computed(() => {
  const val = getPreferenceValue('isNoBrand')
  const isNoBrand = val == 1
  return isNoBrand
})
// 品牌名称
export const getBrandName = computed(() => {
  const val = getPreferenceValue('brandName')
  return val
})
// 品牌Logo
export const getBrandLogoUrl = computed(() => {
  return getPreferenceUrl('brandLogoUrl')
})
// 品牌Logo(白色)
export const getBrandLogoUrlWhite = computed(() => {
  return getPreferenceUrl('brandLogoUrlWhite')
})
// 公文写作Logo
export const getAiDocLogoUrl = computed(() => {
  return getPreferenceUrl('aiDocLogoUrl')
})
// 品牌Logo(无文字)
export const getBrandLogoNoText = computed(() => {
  return getPreferenceUrl('brandLogoNoText')
})
export const isLawEnv = computed(() => {
  const isLaw = process.env.VUE_APP_MODE === 'law' || process.env.VUE_APP_MODE === 'lawCopLogin'
  return isLaw
})
// 应用形态缓存键: personal(个人版) | enterprise(企业版)
export const APP_MODE_KEY = 'APP_MODE'
// 运行时形态（首屏优先读缓存避免闪烁，loadAppInfo 后以服务端下发为准）
const appMode = ref(localStorage.getItem(APP_MODE_KEY) || '')
// 是否为个人版（响应式，供模板与路由守卫使用）
export const isPersonalMode = computed(() => appMode.value === 'personal')
// 当前形态
export const getAppMode = () => appMode.value
// 写入形态
export const setAppMode = (mode: string) => {
  appMode.value = mode || ''
  if (mode) {
    localStorage.setItem(APP_MODE_KEY, mode)
  } else {
    localStorage.removeItem(APP_MODE_KEY)
  }
}
// 从后端拉取应用形态（幂等：同一页面生命周期只请求一次）
let appInfoPromise: Promise<void> | null = null
export const loadAppInfo = (): Promise<void> => {
  if (appInfoPromise) return appInfoPromise
  appInfoPromise = request({ url: '/app/info', method: 'get' })
    .then((res: any) => {
      const mode = res?.data?.mode
      if (mode) setAppMode(mode)
    })
    .catch(() => {
      // 获取失败不阻塞业务，沿用缓存/默认企业版
    })
  return appInfoPromise
}
// 获取AI知识中台路径
export const getWudaoKnowledgeUrl = computed(() => {
  return getPreferenceUrl("wudaoKnowledgeUrl");
});