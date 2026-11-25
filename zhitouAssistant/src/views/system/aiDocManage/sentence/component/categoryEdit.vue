<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="600px"
  >
    <g-simple-form :form="pageData.formAdd" :inline="true"  label-width="100px"
      v-model:data="formData"
      :view="false" :submitLoading="btnLoading"
      :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose"
    />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/categoryPageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import { sentenceClassificationEdit, sentenceClassificationAdd } from "../service/api";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import store from "@/store";
export default defineComponent({
  name: "",
  props: {
    type: {
      type: String,
    },
    close: {
      type: Function,
    },
    getList: {
      type: Function,
    },
    title: {
      type: String,
    },
    data: {
      type: Object,
      default: () => ({}),
    }
  },
  setup(prop, { emit }) {
    const formRef = ref<FormInstance>();
    const state = reactive({
      visible: true,
      btnLoading: false,
      formData: {
        classificationType: 1,  // 1: 金句, 2: 范文
        ...prop.data,
      },
    });
    const submit = async () => {
      state.btnLoading = true;
      const id = (state as any).formData.subClassificationId
      const req = id ? sentenceClassificationEdit : sentenceClassificationAdd

      req(state.formData).then(res => {
        if (res && res.code === 200) {
          ElMessage.success("保存成功！");
          prop.getList();
          handleClose()
        } else {
          ElMessage.error(res?.msg);
        }
      }).finally(() => {
        state.btnLoading = false;
      })
    }

    const handleClose = () => {
      state.visible = false
      prop.close(300);
    };
    onMounted(() => {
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
