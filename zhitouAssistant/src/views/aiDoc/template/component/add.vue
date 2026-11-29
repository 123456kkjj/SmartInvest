<!--
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-24 13:45:20
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-08-21 15:56:06
 * @FilePath: \zhitouAssistant\src\views\aiDoc\template\component\add.vue
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
-->
<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    :width="600"
  >
     <g-simple-form class="form" :form="pageData.form" :inline="true"  label-width="100px"
        v-model:data="formData"
        :view="false" 
        :submitLoading="btnLoading"
        :rules-ref="pageData.rulesRef" :submit="submit" @onCancel="handleClose" v-if="getPageReady"
      />
  </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/pageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed, watch } from "vue";
import { templateEdit, templateAdd, templateClassificationTree, templateDetail, getTemplateContentByFileId } from "../service/api";
import { getToken } from "@/utils/auth";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import { toPage } from "@/utils/index";
import store from "@/store";
import { useRoute, useRouter } from 'vue-router';
export default defineComponent({
  name: "add",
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
    const route = useRoute()
    const router = useRouter()
    const formRef = ref<FormInstance>();
    const state = reactive({
      btnLoading: false,
      formData: {
        subClassificationId: undefined,
        previewPicUrl: undefined,
        fileList: [], // 文件信息列表
        templateName: undefined,
        templateParseContent: undefined,

      },
      page: {
        classificationReady: false,
        templateReady: false,
      },
       visible: true,
    })
    watch(() => state.formData.fileList, () => {
      //judgeSubmit()
    }, { deep: true })
    const getTitle = computed(() => {
      return route.query.type === 'edit' ? '编辑模板' : '新增模板'
    })
    const getPageReady = computed(() => {
      return state.page.classificationReady && state.page.templateReady
    })

    const submit = async ({ isAutoToListPage = true }) => {
      state.btnLoading = true;
      const req = route.query.type === 'edit' ? templateEdit : templateAdd
      const sid = route.query.sid
      const firstFile: any = state.formData.fileList?.[0]
      // saveByFile 已把解析后的 HTML 缓存到后端，这里取回并提交
      let templateContent = firstFile?.templateContent
        || firstFile?.data?.templateContent
        || (state.formData as any).templateContent
      if (!templateContent && firstFile?.id) {
        try {
          const contentRes: any = await getTemplateContentByFileId(firstFile.id)
          templateContent = contentRes?.data
        } catch (e) {
          console.warn('获取模板解析内容失败', e)
        }
      }

      const data = {
        // subClassificationId: [87],// state.formData.subClassificationId, //二级分类id 默认不显示
        previewPicUrl: state.formData.previewPicUrl, //预览图片文件url
        fileId: state.formData.fileList?.map(item => item?.id)?.[0], // 模板文件id当前只取一个
        templateName: state.formData.templateName,
        templateContent,
        templateParseContent: JSON.stringify(state.formData.templateParseContent),
      }

      req(sid, data).then(res => {
        if (res && res.code === 200) {
          if (isAutoToListPage) {
            ElMessage.success("保存成功！");
            prop.getList()
            state.btnLoading = false
            prop.close()
            // handleClose()
            // toListPage()
          }
        } else {
          ElMessage.error(res?.msg);
          state.btnLoading = false
        }
      }).finally(() => {
        state.btnLoading = false;
      })
    }

    const getClassificationData = async () => {
      templateClassificationTree().then(res => {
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
        // pageData.form[fIndex].options = data;
        (pageData.form[fIndex] as { options?: any }).options = data;
      }).finally(() => {
        state.page.classificationReady = true
      })
    }
    const initFormData = () => {
      const sid = route.query.sid
      if (!sid) {
        state.page.templateReady = true
        return
      }

      state.page.templateReady = false
      templateDetail(sid).then(res => {
        const templateParseContent = JSON.parse(res.data.templateParseContent || '[]')?.map(item => {
          for (const key in item) {
            // 删除不存在值的内容
            if (item[key] === undefined || item[key] === null || item[key] === '' || item[key] === 'null') {
              delete item[key];
            }
          }
          return item
        })

        const data = {
          subClassificationId: res.data.subClassificationId,
          previewPicUrl: res.data.previewPicUrl,
          fileList: res.data.detail?.map(item => {
            return {
              ...item?.fileInfo,
              targetUrl: item?.fileInfo?.fileUrl,
              status: 'success',
              name: item?.fileInfo?.originalName,
              templateId: item?.id,
              templateContent: item?.templateContent,
            }
          }),
          templateName: res.data.templateName,
          templateParseContent: templateParseContent,
        }

        state.formData = data
      }).finally(() => {
        state.page.templateReady = true
      })
    }
    const toListPage = () => {
      router.push({
        path: '/aiDoc/template'//'/system/aiDocManage/templateManage'
      })
    }
    // 判断是否需要自动保存
    const judgeSubmit = () => {
      const notId = state.formData.fileList?.filter(item => item.status === 'success')?.filter(item => !item.templateId)?.length > 0
      if (!notId) {
        return
      }

      submit({ isAutoToListPage: false }).then(() => {
        initFormData()
      })
    }
    const handleClose = () => {
      state.visible = false
      prop.close(300);
    };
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
      getPageReady,
      handleClose
    };
  },
});
</script>
<style lang="scss" scoped>
// .form {
//   margin: 40px auto 0;
//   max-width: 1000px;
//   :deep .editor—wrapper {
//     height: 600px;
//   }
// }
</style>
