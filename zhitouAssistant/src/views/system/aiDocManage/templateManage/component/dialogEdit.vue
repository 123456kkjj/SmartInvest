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
      <!-- <editor :data="data" ref="editorRef"></editor> -->
      <gEditorTinymce v-model="docContent" :docTitle="docTitle" height="100%" isExport />
    </div>

    <div class="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="btnLoading" type="primary" @click="handleSubmit">确认</el-button>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";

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
    },
    fileInfo: {
      type: Object,
    }
  },
  components: {
    // editor,
  },
  setup(prop, { emit }) {
    const state = reactive<any>({
      visible: true,
      btnLoading: false,
      downloadLoading: false,
      docContent: prop.data,
      docTitle: prop.fileInfo?.baseName || '',
    });

    const handleClose = () => {
      state.visible = false
      prop.close(300);
    }
    const handleSubmit = () => {
      state.btnLoading = true

      prop.submit && prop.submit({
        data: state.docContent,
        handleClose,
      }).then(() => {
        state.btnLoading = false
      })
    }
    onMounted(() => {
      // state.docContent = prop.data
      // state.docTitle = prop.fileInfo?.baseName
    });
    return {
      ...toRefs(state),
      handleClose,
      handleSubmit,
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
