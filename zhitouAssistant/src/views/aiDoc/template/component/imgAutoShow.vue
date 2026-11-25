<template>
  <div v-if="url" ref="imgShowRef" class="img-auto-show" :style="{ height: useHeight }">
    <img :src="url" style="height: 100%; width: 100%;" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick, onMounted, onBeforeUnmount, defineProps, defineEmits, watch } from 'vue';
const props = defineProps({
  url: {
    type: String,
    default: '',
  },
})
const imgShowRef = ref(null)
const useHeight = ref('auto')

const adjustWidth = () => {
  if (imgShowRef.value) {
    // state.width = imgShowRef.value.clientWeight
    const rect = imgShowRef.value.getBoundingClientRect()
    useHeight.value = Math.floor(rect.width) + 'px'
    // console.log(rect)
  }
}
onMounted(() => {
  nextTick(() => {
    // setTimeout(() => {
      // console.log('...imgShowRef.value...', imgShowRef.value)
      window.addEventListener('resize', adjustWidth)
      if (imgShowRef.value) {
        const rect = imgShowRef.value.getBoundingClientRect()
        useHeight.value = Math.floor(rect.width) + 'px'
        // console.log(rect)
      }
    // }, 100)
  })
})

onBeforeUnmount(()=>{
  // pageData.tableData.list = []
  window.removeEventListener('resize', adjustWidth)
})

</script>

<style lang="scss" scoped>
.img-auto-show {
  width: 100%;
  height: auto;
  overflow: hidden;
  img {
    width: 100%;
    height: 100%;
  }
}
</style>