<template>
  <div id="app">
    <router-view></router-view>
  </div>
</template>
<script lang="ts">
import { defineComponent,onBeforeMount,onMounted,watch} from "vue";
import {useRouter} from 'vue-router'
import store from '@/store'
import { throwError } from './api/com';
import '@/assets/css/custom.scss'
import getThemeConfig from '@/theme/index'
import '@/assets/css/tinymce.scss'

export default defineComponent({
  name: 'App',
  setup() {
    const router = useRouter()
    watch(() => router.currentRoute.value.path, (newValue, oldValue) => {
      store.commit('user/setCurrentRoute',newValue)
    }, { immediate: true })
    // 更新系统title
    watch(() => store.getters.system_preference, (newValue, oldValue) => {
      updateBrandName()
      updateIco()
      updateTheme()
    })
    watch(() => getThemeConfig, async () => {
      console.log('主题配置更新:', getThemeConfig.value.theme)
      await loadThemeScss(getThemeConfig.value.theme)
    }, { deep: true })

    window.onerror = function(message, source, lineno, colno, error) {
      console.log('捕获到全局错误:', message, source, lineno, colno, error);
      throwError({errorMsg: JSON.stringify({message, source, lineno, colno, error})})
    }
    window.onunhandledrejection = function(event) {
      console.log('未捕获的 Promise 异常:', event);
      throwError({errorMsg: String(event.reason)})
    }

    const updateTheme = () => {
      const brandObj = store.getters.system_preference?.find(item => item.label === 'system_theme')
      store.commit('dict/updateDict', { name: 'system_theme', value: brandObj?.value || 'blue' })
    }
    const updateBrandName = () => {
      document.title = '信鸽智投'
    }
    const updateIco = () => {
      const link = document.querySelector("link[rel~='icon']") as HTMLLinkElement
      if (link) {
        link.href = '/favicon.svg'
      }
    }
    const loadThemeScss = async (theme: string) => {
      try {
        await import(`@/theme/${theme}.scss`)
        console.log(`已应用主题样式: ${theme}`)
      } catch (e) {
        console.error(`无法加载主题样式: ${theme}`, e)
      }
    }
    const initDict = () => {
      store.dispatch('dict/getDictFree', ['system_preference'])
    }
    const init = () => {
      // 自动获取用户登陆信息（自动登录页除外）
      const isAutoLoginPage = router.options.history.location.includes('/autoLogin')
      if (!isAutoLoginPage) {
        store.dispatch('user/getUserInfo')
      }
    }
    onBeforeMount(() => {
      console.log(`mode: ${process.env.VUE_APP_MODE || 'normal'}`)
      init()
    })
    onMounted(() => {
      // 获取系统配置
      initDict()
    })
    return {
    }
  }
})
</script>
<style>
  #app {
     height: 100%;
    background: rgba(241,245,251,0.8);
  }
</style>