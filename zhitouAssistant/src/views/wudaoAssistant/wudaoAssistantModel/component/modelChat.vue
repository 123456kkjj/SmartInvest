<template>
  <div class="modalChat">
    <Header :name="getModelName" @goBack="goBack"></Header>
    <div class="chat-content">
      <slot></slot>
    </div>
  </div>
</template>
<script lang="ts">
import { defineComponent, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import Header from '@/views/wudaoAssistant/wudaoAssistantModel/component/Header.vue'

export default defineComponent({
  components: {
    Header
  },
  emits: ['goBack'],
  setup(props, { emit }) {
    const route = useRoute()
    const getModelName = ref('问答助手')

    // 路径变更时，重新刷新页面
    watch(() => route.fullPath, (value) => {
      if (route.fullPath == '/aiAssistant/index') {
        getModelName.value = ''
      }
    }, { immediate: true })

    function goBack() {
      emit('goBack')
    }

    return {
      getModelName,
      goBack
    }
  }
})
</script>
<style scoped lang="scss">
.modalChat{
  display: flex;
  flex-direction: column;
  height: 100%;
  .chat-content{
    flex: 1;
    overflow: hidden;
  }
}
</style>