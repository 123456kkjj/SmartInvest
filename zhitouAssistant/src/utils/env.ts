import store from '@/store'
import { computed } from 'vue'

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
// 获取AI知识中台路径
export const getWudaoKnowledgeUrl = computed(() => {
  return getPreferenceUrl("wudaoKnowledgeUrl");
});