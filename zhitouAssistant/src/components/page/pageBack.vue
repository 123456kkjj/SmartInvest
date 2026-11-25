<!--
 * 页面返回箭头
 * @author: izengx
 * @param {Boolean} isBackHistory 是否返回历史记录，默认为false；无配置时，可在外部配置handleClick的自定义处理
 * @param {String} title 标题，默认为空
 * @example
    <g-page-back :isBackHistory="true" :title="'返回'"></g-page-back>
 */
-->

<template>
  <div>
    <div class="g-flex pointer" @click="handleBack">
      <el-icon><ArrowLeftBold /></el-icon>
      <slot name="front"></slot>
      <span class="tit rowFlex" :title="title" :style="`font-size: ${fontSize}px;`">
        {{ title }}
        <template v-if="version">
        -【{{ version }}】</template>
        <slot></slot>
      </span>
      <slot name="end"></slot>
    </div>
  </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRef, toRefs, onBeforeMount } from 'vue'
import { useRouter } from 'vue-router'

export default defineComponent({
  name: '',
  props: {
    title: {
      type: String,
      default: ''
    },
    version: {
      type: String,
      default: ''
    },
    isBackHistory: {
      type: Boolean,
      default: false
    },
    fontSize: {
      type: Number || String,
      default: 20,
    },
  },
  components: {
  },
  setup(prop, { emit }) {
    const state = reactive({
    })

    const handleBack = () => {
      if (prop.isBackHistory) {
        window.history.back()
      } else {
        emit('handleClick')
      }
    }
    onMounted(() => {
    })
    return {
      ...toRefs(state),
      handleBack,
    }
  }
})
</script>
<style lang="scss" scoped>
.tit {
  margin-left: 6px;
  font-weight: 500;
  // font-size: 20px;
  color: #262449;
  line-height: 26px;

  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  display: flex;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
}
</style>

