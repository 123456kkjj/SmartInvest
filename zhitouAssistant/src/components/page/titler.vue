
<template>
  <div class="page-top-title g-flex g-flex-row-between">
    <div class="title-left g-flex">
      <div class="title-cont">{{ useTitle }}</div>
      <div v-if="$slots['title-other']" class="title-other">
        <slot name="title-other"></slot>
      </div>
    </div>
    <div v-if="$slots['title-right']" class="title-right">
      <slot name="title-right"></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { defineProps, defineComponent, onMounted, ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
const props = defineProps({
  text: String,
})

const route = useRoute()
const router = useRouter()
const useTitle = computed(() => {
  return props.text || (router.currentRoute.value.meta && router.currentRoute.value.meta.title) || ''
})
// console.log('===titler===', route, router)
</script>

<style lang="scss" scoped>
.page-top-title {
  margin-bottom: 20px;
  .title-cont {
    font-weight: 500;
    font-size: 16px;
    line-height: 16px;
    color: #3D3D3D;
    position: relative;
    padding-left: 12px;

    &::after {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      width: 4px;
      height: 100%;
      background: #2A5BF4;
    }
  }
}
</style>