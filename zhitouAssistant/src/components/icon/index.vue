<template>
  <el-icon>
    <component :is="is"></component>
  </el-icon>
</template>
<script>
import * as ElementPlusIcons from '@element-plus/icons-vue'
export default {
  props: {
    type: String,
  },
  setup(props) {
    let is
    const customIcons = {}
    if (customIcons[props.type]) {
      is = customIcons[props.type]
    } else {
      is = ElementPlusIcons[props.type]
    }
    return {
      is
    }
  }
}
</script>