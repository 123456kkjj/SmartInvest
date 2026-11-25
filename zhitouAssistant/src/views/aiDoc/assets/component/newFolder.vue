<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    :width="600"
  >
    <g-simple-form :form="pageData.newFolderForm" :inline="true"  label-width="100px"
      v-model:data="formData"
      :view="false" :loading="btnLoading"
      :rules-ref="pageData.newFolderRulesRef" :submit="submit" @onCancel="handleClose"
    />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/pageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import { writeMaterialCreateFolder } from "../service/api";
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
      state.btnLoading = true;

      writeMaterialCreateFolder(state.formData).then(res => {
        ElMessage.success("保存成功！")
        prop.getList()
        handleClose()
      }).finally(() => {
        state.btnLoading = false;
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
<style lang="scss" setup>
</style>
