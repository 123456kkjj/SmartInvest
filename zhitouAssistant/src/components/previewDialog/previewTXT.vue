<template>
  <el-dialog
    :model-value="visible"
    title="预览"
    width="60%"
    center
    class="modelTalk"
    id="dialogBox"
    :close-on-click-modal="false"
    :before-close="onClose"
  >
    <div class="dialogContent">{{ text }}</div>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs } from "vue";
export default defineComponent({
  props: {
    close: {
      type: Function,
    },
    url: {
      type: String,
      default: "",
    },
    text: {
      type: String,
      default: "",
    },
  },
  setup(prop, context) {
    const state = reactive({
      visible: true,
      text: "",
    });
    const onClose = () => {
      prop.close();
    };
    onMounted(() => {
      fetch(prop.url)
        .then((response) => response.text())
        .then((data) => {
          state.text = data;
        })
        .catch((error) => console.error("Error:", error));
    });
    return {
      onClose,
      ...toRefs(state),
    };
  },
});
</script>

<style lang="scss" scoped>
.modelTalk.el-dialog {
  .el-dialog__body {
    position: relative;
  }
}

.dialogContent {
  line-height: 24px;
}

.modelTalk {
  :deep(.el-dialog__body) {
    height: 60vh;
  }
}
</style>
