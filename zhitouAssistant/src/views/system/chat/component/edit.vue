<template>
  <el-dialog
    :model-value="visible"
    :title="type == 'edit' ? '编辑' : '新增'"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="1000px"
  >
    <g-simple-form :form="pageData.formAdd" :inline="true"  label-width="160px"
      v-model:data="pageData.formData"
      :view="false" :loading="btnLoading"
      :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose"
    />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/editPageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed, watch } from "vue";
import { postEdit, postAdd } from "../service/api";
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
    watch(() => pageData.formData, () => {
      updateForm()
    }, { deep: true })
    watch(() => pageData.formData.deepThinkFlag, (newVal) => {
      const targetVal = newVal ? 1 : 0

      const diff = targetVal !== pageData.formData.thinkFlag
      if (diff) {
        pageData.formData.thinkFlag = targetVal
      }
    })
    watch(() => pageData.formData.thinkFlag, (newVal) => {
      const targetVal = Boolean(newVal)

      const diff = targetVal !== pageData.formData.deepThinkFlag
      if (diff) {
        pageData.formData.deepThinkFlag = targetVal
      }
    })

    // 更新form表单填写内容
    const updateForm = () => {
      const useTypeAsk = pageData.formData.useType == 1 // 访问方式：提问
      const useTypeJump = pageData.formData.useType == 2 // 访问方式：跳转
      const modelAIDoc = pageData.formData.modelType == 6 // 公文写作
      const modelExceptCommon = pageData.formData.modelType != 2 && pageData.formData.modelType != 8 // 除通用大模型、通用大模型（思考过程）之外
      const modelCommonDeepThink = pageData.formData.modelType == 8
      const modelGI = pageData.formData.modelType === 7

      const mIndex = pageData.formAdd.findIndex(item => item.prop === 'modelUrl')
      const qIndex = pageData.formAdd.findIndex(item => item.prop === 'questionUrl')
      const kwIndex = pageData.formAdd.findIndex(item => item.prop === 'keywordUrl')
      const eIndex = pageData.formAdd.findIndex(item => item.prop === 'evaluateType')
      const kdIndex = pageData.formAdd.findIndex(item => item.prop === 'keywordDomain')
      const tFlagIndex = pageData.formAdd.findIndex(item => item.prop === 'thinkFlag')
      const tHeadIndex = pageData.formAdd.findIndex(item => item.prop === 'thinkHead')
      const tTailIndex = pageData.formAdd.findIndex(item => item.prop === 'thinkTail')
      const qDataIndex = pageData.formAdd.findIndex(item => item.prop === 'questionDataUrl')
      const tDividerIndex = pageData.formAdd.findIndex(item => item.prop === 'thinkDivider')

      const wsFlagIndex = pageData.formAdd.findIndex(item => item.prop === 'webSearchFlag')
      const wsUrlIndex = pageData.formAdd.findIndex(item => item.prop === 'webSearchUrl')
      const dThinkFlagIndex = pageData.formAdd.findIndex(item => item.prop === 'deepThinkFlag')
      const dThinkUrlIndex = pageData.formAdd.findIndex(item => item.prop === 'deepThinkUrl')
      const fFlagIndex = pageData.formAdd.findIndex(item => item.prop === 'fileTransferFlag')
      const fUrlIndex = pageData.formAdd.findIndex(item => item.prop === 'fileTransferUrl')
      const pgFlagIndex = pageData.formAdd.findIndex(item => item.prop === 'promptGenerateFlag')
      const pgUrlIndex = pageData.formAdd.findIndex(item => item.prop === 'promptGenerateUrl')
      const tcFlagIndex = pageData.formAdd.findIndex(item => item.prop === 'tokenizeCheckFlag')
      const tcLimitIndex = pageData.formAdd.findIndex(item => item.prop === 'tokenizeCheckLimit')
      const tcUrlIndex = pageData.formAdd.findIndex(item => item.prop === 'tokenizeCheckUrl')
      
      const textCheckFlagIndex = pageData.formAdd.findIndex(item => item.prop === 'textCheckFlag')

      if (useTypeAsk) {
        pageData.formAdd[mIndex].type = 'hide'
        pageData.formAdd[qIndex].type = 'input'

        if (modelExceptCommon) {
          pageData.formAdd[kwIndex].type = 'input'
          if (modelAIDoc) {
            pageData.formAdd[kwIndex].label = '大纲接口地址'
          }
          else {
            pageData.formAdd[kwIndex].label = '关键词请求地址'
          }
        }
        else {
          pageData.formAdd[kwIndex].type = 'hide'
        }

        if (modelGI) {
          pageData.formAdd[qDataIndex].type = 'input'
        }
        else {
          pageData.formAdd[qDataIndex].type = 'hide'
        }

        if (modelAIDoc) {
          pageData.formAdd[qIndex].label = '写作接口地址'
        }
        else {
          pageData.formAdd[qIndex].label = '问题接口地址'
        }
      }
      else {
        pageData.formAdd[mIndex].type = 'input'
        pageData.formAdd[qIndex].type = 'hide'
        pageData.formAdd[kwIndex].type = 'hide'
      }

      if (modelAIDoc) {
        pageData.formAdd[eIndex].type = 'hide'
        pageData.formAdd[kdIndex].type = 'hide'
      }
      else {
        pageData.formAdd[eIndex].type = 'select'
  
        if (useTypeAsk && modelExceptCommon) {
          pageData.formAdd[kdIndex].type = 'input'
        }
        else {
          pageData.formAdd[kdIndex].type = 'hide'
        }
      }

      // 深度思考的内容
      if (modelCommonDeepThink) {
        const swtchList = [tFlagIndex, wsFlagIndex, dThinkFlagIndex, fFlagIndex, textCheckFlagIndex ] // pgFlagIndex  tcFlagIndex
        const inputList = [tHeadIndex, tTailIndex, dThinkUrlIndex] // wsUrlIndex  fUrlIndex  pgUrlIndex  tcLimitIndex  tcUrlIndex

        // 选择框
        swtchList.map(item => {
          pageData.formAdd[item].type = 'switch'
        })

        // 输入框
        inputList.map(item => {
          pageData.formAdd[item].type = 'input'
        })

        pageData.formAdd[tDividerIndex].type = 'divider'
      }
      else {
        const swtchList = [tFlagIndex, wsFlagIndex, dThinkFlagIndex, fFlagIndex, textCheckFlagIndex ] // pgFlagIndex  tcFlagIndex
        const inputList = [tHeadIndex, tTailIndex, dThinkUrlIndex] // wsUrlIndex  fUrlIndex  pgUrlIndex  tcLimitIndex  tcUrlIndex
  
        // 选择框
        swtchList.map(item => {
          pageData.formAdd[item].type = 'hide'
        })
  
        // 输入框
        inputList.map(item => {
          pageData.formAdd[item].type = 'hide'
        })
  
        pageData.formAdd[tDividerIndex].type = 'hide'
      }

    }

    const submit = async () => {
      state.btnLoading = true;
      const reqData = JSON.parse(JSON.stringify(pageData.formData))
      const req = reqData.id ? postEdit : postAdd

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
      updateForm()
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
