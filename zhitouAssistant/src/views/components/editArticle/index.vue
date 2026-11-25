<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="900px"
  >
    <editor :baseInfo="baseInfo"></editor>

    <div class="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleClose">确认</el-button>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import editor from '@/views/aiDoc/docEditor/components/editor.vue'

export default defineComponent({
  name: "",
  props: {
    title: {
      type: String,
    },
    close: {
      type: Function,
    },
    getList: {
      type: Function,
    },
    data: {
      type: Object,
    }
  },
  components: {
    editor,
  },
  setup(prop, { emit }) {
    const state = reactive({
      visible: true,
      btnLoading: false,
      downloadLoading: false,

      baseInfo: {
        title: '', // 文章标题
        docId: '', // 文章唯一ID
        writeId: '', // 写作id，每次可以不一样，理解为对话id
        status: 'end', // 文章状态, start, progress, end
        renderScene: 'history', // 渲染方式，第一次生成create、获取历史history
      },
    });

    const handleClose = () => {
      state.visible = false
      prop.close(300);
    }
    onMounted(() => {
    });
    return {
      ...toRefs(state),
      handleClose,
    };
  },
});
</script>
<style lang="scss" scoped>
.footer {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
