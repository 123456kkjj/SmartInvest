<template>
  <el-drawer
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :close-on-click-modal="false"
    size="1000px"
    :class="[className]"
  >
    <div class="editor">
      <gEditorTinymce v-if="loaded" v-model="docContent" :docTitle="docTitle" height="100%" isExport />
    </div>
    <template #footer>
      <div class="footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button :loading="btnLoading" type="primary" @click="handleSubmit">确认</el-button>
      </div>
    </template>
  </el-drawer>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";

export default defineComponent({
  name: "",
  props: {
    title: {
      type: String,
    },
    className: {
      type: String,
    },
    submit: {
      type: Function,
    },
    close: {
      type: Function,
    },
    data: {
      type: String,
    },
    docTitle: {
      type: String,
    },
    // fileInfo: {
    //   type: Object,
    // }
  },
  components: {
    // editor,
  },
  setup(prop, { emit }) {
    const loaded = ref<boolean>(false)
    const state = reactive<any>({
      visible: true,
      btnLoading: false,
      downloadLoading: false,
      docContent: prop.data,
      docTitle: prop.docTitle || '文章',
    })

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
      setTimeout(() => {
        loaded.value = true
      }, 100)
    })
    return {
      ...toRefs(state),
      handleClose,
      handleSubmit,
      loaded,
    };
  },
});
</script>
<style lang="scss">
.my-drawer-template {
  .el-drawer__body {
    padding-top: 0;
  }
}
</style>
<style lang="scss" scoped>
.editor {
  height: 100%;
}
.footer {
  // margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
