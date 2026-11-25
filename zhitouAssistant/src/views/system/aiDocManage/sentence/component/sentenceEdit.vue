<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="600px"
  >
    <g-simple-form :form="getForm" :inline="true"  label-width="100px"
      v-model:data="formData"
      :view="false" :loading="btnLoading"
      :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose" v-if="!isInit"
    />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/sentencePageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed, watch } from "vue";
import { sentenceEdit, sentenceAdd, sentenceClassificationTree } from "../service/api";
import { getToken } from "@/utils/auth";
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
      isInit: true,
      formData: {
        ...prop.data,
      },
      page: {
        level1Data: [], // 第一层级的所有数据
        level2Data: [], // 第二层级的所有数据
      }
    })
    watch(() => state.formData.subClassificationIds, () => {
      subClassificationChange()
    })

    const getForm = computed(() => {
      // 判断选中的子级中的父层级，名称是否包含xx
      const ids = state.formData.subClassificationIds
      const l1Ids = state.page.level2Data.filter(item => ids?.includes(item.id))?.map(item => item?.parentId)
      const l1Names = state.page.level1Data.filter(item => l1Ids?.includes(item.id))?.map(item => item?.name)
      const isExist = l1Names?.includes("领导金句")

      if (isExist) {
        return pageData.leaderForm
      }
      else {
        return pageData.form
      }
    })
    const subClassificationChange = () => {
      // 限制选择前3个
      const ids = state.formData.subClassificationIds
      if (ids && ids.length > 3) {
        state.formData.subClassificationIds.splice(3)
        ElMessage.warning("最多只能选择3个标签");
      }
    }
    const submit = async () => {
      state.btnLoading = true;
      const req = state.formData.id ? sentenceEdit : sentenceAdd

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

    const getClassificationData = () => {
      sentenceClassificationTree().then(res => {
        // 整理数据
        const data = res.data?.filter(item => item.children && item.children?.length > 0)?.map(item => {
          const children = item.children?.map(item2 => {

            // 二级数据
            const d = {
              ...item2,
              label: item2.name,
              value: item2.id,
            }
            state.page.level2Data.push(d)
            return d
          })

          // 一级数据
          const d = {
            ...item,
            label: item.name,
            value: item.id,
            children,
          }
          state.page.level1Data.push(d)
          return d
        })


        // 赋值
        const fIndex = pageData.form.findIndex(item => item.prop === 'subClassificationIds');
        const lIndex = pageData.leaderForm.findIndex(item => item.prop === 'subClassificationIds');
        pageData.form[fIndex].options = data;
        pageData.leaderForm[lIndex].options = data;
      }).finally(() => {
        state.isInit = false
      })
    }
    const handleClose = () => {
      state.visible = false
      prop.close(300);
    };
    onMounted(() => {
      getClassificationData()
    });
    return {
      ...toRefs(state),
      submit,
      pageData,
      handleClose,
      store,
      formRef,
      getForm,
    };
  },
});
</script>
<style lang="scss" setup>
</style>
