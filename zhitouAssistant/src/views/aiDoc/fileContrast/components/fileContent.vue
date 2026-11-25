<template>
  <div class="file-content">
    <div>{{ fileName }}</div>
    <g-md-render class="markdown file-md" :data="getMd" v-if="getMd" ref="markdownRef"></g-md-render>
  </div>
</template>

<script lang="ts">
import { scrollToCenter } from '@/utils'
import { reactive, defineComponent, computed, toRefs, onMounted, watch, ref, nextTick } from 'vue'
export default defineComponent({
  name: '',
  props: {
    fileName: {
      type: String
    },
    contentList: {
      type: Array
    },
    highlightId: {
      type: String
    },
  },
  setup(prop, { emit }) {
    const markdownRef = ref()
    const state = reactive({

    })

    watch(() => prop.highlightId, () => {
      nextTick(() => {
        updateHighlight()
      })
    })

    const updateHighlight = () => {
      removeHighlight()
      addHighlight()

      // 滚动到高亮
      nextTick(() => {
        scrollToHighLight()
      })
    }

    const addHighlight = () => {
      markdownRef.value?.$el?.querySelectorAll(`[data-highlight-id="${prop.highlightId}"]`)?.forEach((item: any) => {
        item.classList.add('md-highlight')
      })
    }

    const removeHighlight = () => {
      markdownRef.value?.$el?.querySelectorAll(`.md-highlight`)?.forEach((item: any) => {
        item.classList.remove('md-highlight')
      })
    }
    
    const getMd = computed(() => {
      // 把每个对象，拼接成md字符串
      return prop.contentList.map((item: any) => {
        return `<span data-highlight-id="${item.id}">${item.text}</span>`
      }).join('')
    })

     // 滚动到高亮
     const scrollToHighLight = () => {
      const firstHightLightEle = markdownRef.value?.$el?.getElementsByClassName('md-highlight')?.[0]
      console.log(markdownRef, firstHightLightEle)
      if (firstHightLightEle) {
        scrollToCenter( markdownRef.value?.$el, firstHightLightEle)
      }
    }
    
    onMounted(() => {
      setTimeout(() => {
        updateHighlight()
      }, 10)
    })
    return {
      ...toRefs(state),
      getMd,
      markdownRef,
    }
  }
})
</script>
<style lang="scss" scoped>
.file-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}
.file-md {
  flex: 1;
  overflow: hidden;
  overflow-y: auto;
}
</style>
