<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="1000px"
  >
    <div class="editor">
      <editor :data="data" ref="editorRef"></editor>
    </div>

    <div class="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="btnLoading" type="primary" @click="handleSubmit">确认</el-button>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import editor from './index.vue'

export default defineComponent({
  name: "",
  props: {
    title: {
      type: String,
    },
    submit: {
      type: Function,
    },
    close: {
      type: Function,
    },
    getList: {
      type: Function,
    },
    data: {
      type: String,
    }
  },
  components: {
    editor,
  },
  setup(prop, { emit }) {
    const editorRef = ref()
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
    const handleSubmit = () => {
      state.btnLoading = true
      const data = editorRef.value.getSaveInfo()

      prop.submit && prop.submit({
        data: data,
        handleClose,
      }).then(() => {
        state.btnLoading = false
      })
    }
    onMounted(() => {
    });
    return {
      ...toRefs(state),
      handleClose,
      handleSubmit,
      editorRef,
    };
  },
});
</script>
<style lang="scss" scoped>
.editor {
  height: 800px;
}
.footer {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
