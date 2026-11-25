<template>
  <div class="g-page-scroller" @scroll.passive="handleScroll">
    <slot></slot>
    <div v-if="useScrollTop && length == total" class="scroller-footer w-full">
      -- 已到底部，全部数据加载完成 --
    </div>
  </div>
</template>
<script lang="ts">
import { defineComponent, ref } from "vue"
export default defineComponent({
  props: {
    pageNo: {
        type: Number,
        default: 1
    },
    total: {
        type: Number,
        default: 0
    },
    length: {
      type: Number,
      default: 0
    },
  },
  // emits: ['xxx'],
  setup(prop, { emit }) {
    const useScrollTop = ref<any>(0)
    const resetScroll = () => {
      useScrollTop.value = 0
    }
    const handleScroll = (e) => {
      // console.log('===handleScroll===e', e)
      const { scrollHeight, scrollTop, clientHeight } = e.target
      const scrollBottom = scrollHeight - scrollTop - clientHeight
      // console.log({ scrollHeight, scrollTop, clientHeight, scrollBottom })
      if (scrollTop) {
        useScrollTop.value = scrollTop
      }
      if (scrollBottom < 1) {
        console.log('滚动到底部了')
        if (prop.length < prop.total) {
          emit("update:pageNo", prop.pageNo + 1)
          emit("refresh")
        }
      }
    }
    return {
      useScrollTop,
      handleScroll,
      resetScroll,
    }
  }
})
</script>
<style lang="scss">
.g-page-scroller {
  height: 100%;
  overflow-y: auto;
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-start;
  align-content: baseline;
  padding-right: 10px;
  box-sizing: border-box;
  .scroller-footer {
    text-align: center;
    color: #666;
    font-size: 13px;
  }
}
</style>