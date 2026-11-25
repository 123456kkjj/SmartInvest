<template>
  <div class="recommend-question">
    <template v-if="chatItem.recommendQuestions && chatItem.recommendQuestions.length">
      <p class="title">猜你想问</p>
      <ul>
        <li v-for="(question, index) in chatItem.recommendQuestions" :key="index">
          <span class="recommend-item" @click="handleCallback('question', question)">{{ question }}</span>
        </li>
      </ul>
    </template>
  </div>

</template>

<script lang="ts">
import { MoreFilled } from '@element-plus/icons-vue'
import { ref, defineProps, computed, watch, defineComponent } from 'vue'
import modal from '@/utils/modal';
export default defineComponent({
  props: {
    chatItem: { type: Object, default: () => { } },
    questionCallback: { type: Function },
  },
  setup(prop) {
    const handleCallback = (type, data) => {
      prop.questionCallback(data)
    }
    return {
      handleCallback,
    }
  },
})
</script>
<style lang="scss" scoped>
.recommend-question {
  margin-top: 20px;
  color: #333333;
  .title {
    font-size: 16px;
  }

  .recommend-item {
    font-size: 15px;
    display: inline-block;
    margin: 0 0 10px 10px;
    padding: 10px 15px;
    background: #fff;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
    &:hover{
      background-color: #e9eefe;
    }
  }
}
</style>