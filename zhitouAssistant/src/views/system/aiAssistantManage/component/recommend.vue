<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="800px"
  >
    <g-simple-form :form="getForm" :inline="true"  label-width="160px"
      v-model:data="formData"
      :view="false" :loading="btnLoading"
      :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose"
    />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/recommendPageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed, onBeforeMount } from "vue";
import { saveRecommendQuestionConfig, getRecommendQuestionConfig } from "../service/api";
import { getToken } from "@/utils/auth";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
interface FormItem {
  label: string
  prop: string
  placeholder: string
  type: string
  width: string
  [key: string]: any
}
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
        recommendQuestionFlag: undefined,
        recommendQuestionType: undefined,
      }
    })
    const getForm = computed(() => {
      let data: FormItem[] = [ ...pageData.formBase, ]

      const isOpen = state.formData.recommendQuestionFlag
      const isLocalConfig = state.formData.recommendQuestionType === 2
      const isRemoteUrl = state.formData.recommendQuestionType === 3

      // 开启
      if (isOpen) {
        data = [
          ...data,
          ...pageData.formConfig
        ]

        // 本地配置
        if (isLocalConfig) {
          data = [
            ...data,
            ...pageData.formManual
          ]
        }
        // 远程路径配置
        else if (isRemoteUrl) {
          data = [
            ...data,
            ...pageData.formService
          ]
        }
      }

      return data
    })
    const submit = async () => {
      state.btnLoading = true;

      saveRecommendQuestionConfig(state.formData).then(res => {
        ElMessage.success("保存成功！");
        prop.getList();
        handleClose()
      }).finally(() => {
        state.btnLoading = false;
      })
    }

    const initData = () => {
      const id = prop.data.id
      getRecommendQuestionConfig(id).then(res => {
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
      formRef,
      getForm,
    };
  },
});
</script>
<style lang="scss" setup>
</style>
