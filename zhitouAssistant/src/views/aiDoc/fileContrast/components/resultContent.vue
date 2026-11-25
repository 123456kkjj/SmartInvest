<template>
  <div class="result-box">
    <div>删除：{{ getDelData }}</div>
    <div>新增：{{ getAddData }}</div>
  </div>
</template>

<script lang="ts">
import { reactive, defineComponent, computed, toRefs, onMounted } from 'vue'
export default defineComponent({
  name: '',
  props: {
    data: {
      type: Array
    }
  },
  setup(prop, { emit }) {
    const state = reactive({
    })
    
    const getDelData = computed(() => {
      return prop.data.filter((item: any) => item.category === -1)
    })

    const getAddData = computed(() => {
      return prop.data.filter((item: any) => item.category === 1)
    })
    return {
      ...toRefs(state),
      getAddData,
      getDelData,
    }
  }
})
</script>
<style lang="scss" scoped>
.result-box {
  width: 100%;
  max-width: 300px;
  height: 100%;
  overflow: hidden;
  overflow-y: auto;
}
</style>
