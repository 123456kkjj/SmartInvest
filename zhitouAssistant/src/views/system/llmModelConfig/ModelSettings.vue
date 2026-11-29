<template>
  <div class="model-settings-wrap">
    <el-tabs v-model="activeTab" class="model-settings-tabs">
      <el-tab-pane label="通用模型" name="llm">
        <llm-model-config v-if="activeTab === 'llm'" />
      </el-tab-pane>
      <el-tab-pane label="Embedding 模型" name="embedding">
        <embedding-model-config v-if="activeTab === 'embedding'" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import LlmModelConfig from './index.vue'
import EmbeddingModelConfig from './EmbeddingModelConfig.vue'

export default defineComponent({
  name: 'ModelSettings',
  components: { LlmModelConfig, EmbeddingModelConfig },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const activeTab = ref(route.query.tab === 'embedding' ? 'embedding' : 'llm')
    watch(activeTab, (tab) => {
      if (route.query.tab !== tab) {
        router.replace({ path: route.path, query: { ...route.query, tab } }).catch(() => {})
      }
    })
    watch(() => route.query.tab, (tab) => {
      const next = tab === 'embedding' ? 'embedding' : 'llm'
      if (activeTab.value !== next) activeTab.value = next
    })
    return { activeTab }
  },
})
</script>

<style lang="scss" scoped>
.model-settings-wrap {
  height: 100%;
  padding: 0 20px;
  box-sizing: border-box;
  background: #fff;
}
.model-settings-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;

  :deep(.el-tabs__header) {
    order: -1;
    flex-shrink: 0;
    margin-bottom: 0;
  }

  :deep(.el-tabs__content) {
    order: 0;
    flex: 1;
    min-height: 0;
    overflow: auto;
  }
}
</style>
