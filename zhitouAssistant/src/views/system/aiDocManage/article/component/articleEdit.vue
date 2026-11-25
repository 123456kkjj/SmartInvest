<template>

  <page>
    <list :showTitle="false">
      <gPageBack class="g-m-t-12" :title="getTitle" fontSize="16" @handleClick="toPage('/system/aiDocManage/article')"></gPageBack>
      <g-simple-form class="form" :form="pageData.form" :inline="true"  label-width="100px"
        v-model:data="formData"
        :view="false" :submitLoading="btnLoading"
        :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="toListPage" v-if="!isInit"
      />
    </list>
  </page>
</template>
<script lang="ts">
import pageData from "../service/articlePageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed, watch } from "vue";
import { articleEdit, articleAdd, articleClassificationTree, articleDetail } from "../service/api";
import { getToken } from "@/utils/auth";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import { toPage } from "@/utils/index";
import store from "@/store";
import { useRoute, useRouter } from 'vue-router';
export default defineComponent({
  name: "",
  props: {
  },
  setup(prop, { emit }) {
    const route = useRoute()
    const router = useRouter()
    const formRef = ref<FormInstance>();
    const state = reactive<any>({
      visible: true,
      btnLoading: false,
      isInit: true,
      formData: {
        id: undefined,
      },
    })
    const getTitle = computed(() => {
      return route.query.id ? '编辑范文' : '新增范文'
    })

    const submit = async () => {
      state.btnLoading = true;
      const req = state.formData.id ? articleEdit : articleAdd

      req(state.formData).then(res => {
        if (res && res.code === 200) {
          ElMessage.success("保存成功！");
          toListPage()
        } else {
          ElMessage.error(res?.msg);
        }
      }).finally(() => {
        state.btnLoading = false;
      })
    }

    const getClassificationData = async () => {
      articleClassificationTree().then(res => {
        // 整理数据
        const data = res.data?.filter(item => item.children && item.children?.length > 0)?.map(item => {
          const children = item.children?.map(item2 => {

            // 二级数据
            const d = {
              ...item2,
              label: item2.name,
              value: item2.id,
            }
            return d
          })

          // 一级数据
          const d = {
            ...item,
            label: item.name,
            value: item.id,
            children,
          }
          return d
        })


        // 赋值
        const fIndex = pageData.form.findIndex(item => item.prop === 'subClassificationId');
        pageData.form[fIndex].options = data;
      }).finally(() => {
        state.isInit = false
      })
    }
    const initFormData = () => {
      const id = route.query.id
      if (!id) {
        return
      }

      articleDetail(id).then(res => {
        const data = {
          writeContent: res.data.writeContent,
          writeTitle: res.data.writeTitle,
          id: res.data.id,
          subClassificationId: res.data.subClassificationId,
        }

        state.formData = data
      })
    }
    const toListPage = () => {
      router.push({
        path: '/system/aiDocManage/article'
      })
    }

    const setUseDocTitle = (title) => {
      const editorIndex = pageData.form.findIndex(item => item.prop === 'writeContent');
      pageData.form[editorIndex].docTitle = title || '文章'
    }

    watch(() => state.formData, () => {
      // console.log('...state.formData...', state.formData)
      setUseDocTitle(state.formData.writeTitle)
    }, {
      deep: true
    })
    
    onMounted(() => {
      getClassificationData()
      initFormData()
    });
    return {
      ...toRefs(state),
      submit,
      pageData,
      store,
      formRef,
      toPage,
      getTitle,
      toListPage,
    };
  },
});
</script>
<style lang="scss" scoped>
.form {
  margin: 40px auto 0;
  max-width: 1200px;
  :deep .editor—wrapper {
    height: 600px;
  }
}
</style>
