<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :close-on-click-modal="false"
    :width="600"
    class="g-folder-dialog"
  >
    <div class="folder-panel">
      <el-form ref="formRef" :model="formData" :rules="pageData.newFolderRulesRef" label-width="90px">
        <el-form-item label="文件夹名:" prop="folderName">
          <el-input v-model="formData.folderName" placeholder="请输入" maxlength="50" clearable />
        </el-form-item>
      </el-form>
    </div>
    <template #footer>
      <div class="folder-footer">
        <el-button type="primary" :loading="btnLoading" @click="submit">保存</el-button>
        <el-button @click="handleClose">取消</el-button>
      </div>
    </template>
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/pageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import { knowledgeCreateFolder } from "../service/api";
import { getToken } from "@/utils/auth";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import store from "@/store";
export default defineComponent({
  name: "",
  props: {
    data: {
      type: Object,
    },
    title: {
      type: String,
    },
    close: {
      type: Function,
    },
    getList: {
      type: Function,
    },
  },
  setup(prop, { emit }) {
    const formRef = ref<FormInstance>();
    const state = reactive({
      visible: true,
      btnLoading: false,
      formData: {},
    });
    const submit = async () => {
      formRef.value.validate((valid) => {
        if (!valid) return
        state.btnLoading = true;
        // 新建文件夹只允许在根目录
        knowledgeCreateFolder({ ...state.formData, parentId: -1 }).then(res => {
          ElMessage.success("保存成功！")
          prop.getList()
          handleClose()
        }).finally(() => {
          state.btnLoading = false;
        })
      })
    }

    const handleClose = () => {
      state.visible = false
      prop.close(300);
    };
    onMounted(() => {
      state.formData = prop.data
    });
    return {
      ...toRefs(state),
      submit,
      pageData,
      handleClose,
      store,
      formRef,
    };
  },
});
</script>
<style lang="scss" scoped>
.folder-panel {
  background: #FFF;
  border-radius: 8px;
  padding: 40px 24px 24px;
}
.folder-footer {
  display: flex;
  justify-content: center;
}
</style>
<!-- el-dialog 会 teleport 到 body，外壳样式需用全局选择器 -->
<style lang="scss">
.el-dialog.g-folder-dialog {
  border-radius: 12px;
  overflow: hidden;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, .55), rgba(255, 255, 255, .72)),
    url('~@/assets/img/brand/xinge-pigeon.svg') no-repeat right -10px bottom -14px / 170px auto,
    linear-gradient(180deg, #F1FBF7 0%, #FBFEFC 100%);

  .el-dialog__header {
    padding: 16px 20px 12px;
    margin-right: 0;
  }

  .el-dialog__title {
    font-size: 16px;
    font-weight: 600;
    color: #1D2129;
  }

  .el-dialog__body {
    padding: 0 16px 16px;
  }

  .el-dialog__footer {
    padding: 4px 16px 20px;
  }

  // 底部常规按钮背景透明
  .el-button--default {
    background: transparent;
  }
}
</style>
