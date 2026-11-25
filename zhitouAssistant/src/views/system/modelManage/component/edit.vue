<template>
  <el-dialog
    :model-value="visible"
    :title="type == 'edit' ? '编辑' : '新增'"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="1000px"
  >
    <g-simple-form :form="pageData.formAdd" :inline="true"  label-width="154px"
      v-model:data="pageData.formData"
      :view="false" :loading="btnLoading"
      :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose"
    />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/pageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import { botEdit, botAdd } from "../service/api";
import { getToken } from "@/utils/auth";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import store from "@/store";
export default defineComponent({
  name: "user",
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
  },
  setup(prop, { emit }) {
    const formRef = ref<FormInstance>();
    const state = reactive({
      visible: true,
      btnLoading: false,
    });
    const submit = async () => {
      state.btnLoading = true;
      const reqData = JSON.parse(JSON.stringify(pageData.formData))
      const req = reqData.id ? botEdit : botAdd

      req(reqData).then(res => {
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
