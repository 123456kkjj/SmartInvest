<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="1000px"
  >
    <g-simple-form :form="pageData.formAdd" :inline="true"  label-width="154px"
      v-model:data="formData"
      :view="false" :loading="btnLoading"
      :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose"
    />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/editPageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import { wdConfigEdit, wdConfigAdd, wdConfigDetail } from "../service/api";
import { getToken } from "@/utils/auth";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import store from "@/store";
export default defineComponent({
  name: "",
  props: {
    close: {
      type: Function,
    },
    getList: {
      type: Function,
    },
    data: {
      type: Object,
    },
    title: {
      type: String
    }
  },
  setup(prop, { emit }) {
    const formRef = ref<FormInstance>();
    const state = reactive({
      visible: true,
      btnLoading: false,
      formData: {
        id: undefined,
      }
    });
    const submit = async () => {
      state.btnLoading = true;
      const req = state.formData.id ? wdConfigEdit : wdConfigAdd

      req(state.formData).then(res => {
        ElMessage.success("保存成功！");
        prop.getList();
        handleClose()
      }).finally(() => {
        state.btnLoading = false;
      })
    }

    const initData = () => {
      const id = prop.data.id
      wdConfigDetail(id).then(res => {
        state.formData = {
          ...res.data
        }
      })
    }
    const handleClose = () => {
      state.visible = false
      prop.close(300);
    };
    onMounted(() => {
      initData()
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
