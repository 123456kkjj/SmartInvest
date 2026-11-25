import store from '@/store'
import { computed } from 'vue'
import blueTheme from './blue'
import prupleTheme from './purple'

export const getThemeConfig = computed(() => {
  const theme = store.getters.system_theme
  if (theme === 'blue') {
    return blueTheme
  }
  else if (theme === 'purple') {
    return prupleTheme
  }

  return blueTheme
})

export default getThemeConfig