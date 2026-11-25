<template>
  <page class="container">
    <list :showTitle="false" v-loading="!getPageReady">
      <gPageBack class="g-m-t-12" :title="getTitle" fontSize="16" @handleClick="toPage('/system/aiDocManage/templateManage')"></gPageBack>

      <div class="form-box">
        <g-simple-form class="form" :form="pageData.form" :inline="true"  label-width="100px"
          v-model:data="formData" ref="formRef"
          :view="false" :submitLoading="btnLoading"
          :rules-ref="pageData.rulesRef" :submitBtn="false" v-if="getPageReady"
        />
  
        <el-form class="custom-form" v-model="formData" :inline="true" label-width="100px">
          <el-form-item label="模板格式">
            <paraConfig v-model:data="formData.templateParseContent" v-if="formData.templateParseContent?.length > 0"></paraConfig>
            <el-alert title="新增后保存，方可配置（大约需几分钟）" type="info" :closable="false" v-else />
          </el-form-item>
        </el-form>
      </div>

      <div class="footer">
        <el-button type="primary" :loading="btnLoading" @click="submit">保存</el-button>
        <el-button @click="toListPage">取消</el-button>
      </div>
    </list>
  </page>
</template>
<script lang="ts">
import pageData from "../service/templatePageService";
import { defineComponent, reactive, toRefs, ref, onMounted, computed, watch } from "vue";
import { templateEdit, templateAdd, templateClassificationTree, templateDetail } from "../service/api";
import { getToken } from "@/utils/auth";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import { toPage } from "@/utils/index";
import store from "@/store";
import { useRoute, useRouter } from 'vue-router';
import paraConfig from './paraConfig.vue'
import modal from '@/utils/modal';

export default defineComponent({
  name: "",
  props: {
  },
  components: {
    paraConfig,
  },
  setup(prop, { emit }) {
    const route = useRoute()
    const router = useRouter()
    const formRef = ref<FormInstance>();
    const state = reactive({
      btnLoading: false,
      formData: {
        templateName: undefined,
        subClassificationId: undefined,
        fileList: [], // 文件信息列表
        templateParseContent: [],
        // templateParseContent: [
        //   { type: '文章标题', 'font-size': 'female', },
        //   { type: '一级标题', 'font-size': 'female', },
        //   { type: '二级标题', 'font-size': 'female', },
        //   { type: '三级标题', 'font-size': 'female', },
        //   { type: '四级标题', 'font-size': 'female', },
        //   { type: '五级标题', 'font-size': 'female', },
        //   { type: '正文', 'font-size': 'female', },
        // ]
      },
      page: {
        classificationReady: false,
        templateReady: false,
      },
    })
    watch(() => state.formData.fileList, () => {
      //judgeSubmit()
      updateFileContent()
    }, { deep: true })
    const getTitle = computed(() => {
      return route.query.type === 'edit' ? '编辑模板' : '新增模板'
    })
    const getPageReady = computed(() => {
      return state.page.classificationReady && state.page.templateReady
    })

    const submit = async ({ isAutoToListPage = true }) => {
      formRef.value?.validate((valid) => {
        if (valid) {
          state.btnLoading = true;
          const req = route.query.type === 'edit' ? templateEdit : templateAdd
          const sid = route.query.sid
    
          const data = {
            templateName: state.formData.templateName,
            subClassificationId: state.formData.subClassificationId,
            fileId: state.formData.fileList?.map(item => item?.id)?.[0], // 当前只取一个
            templateParseContent: JSON.stringify(state.formData.templateParseContent),
            templateContent: state.formData.fileList?.filter(item => item?.id)?.[0]?.templateContent, // 当前只取一个
          }
    
          req(sid, data).then(res => {
            if (res && res.code === 200) {
              if (isAutoToListPage) {
                ElMessage.success("保存成功！");
                toListPage()
              }
            } else {
              ElMessage.error(res?.msg);
            }
          }).finally(() => {
            state.btnLoading = false;
          })
        }
      });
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
        pageData.form[fIndex].options = data;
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
          templateName: res.data.templateName,
          subClassificationId: res.data.subClassificationId,
          fileList: [{
            ...res.data?.fileInfo,
            targetUrl: res.data?.fileInfo?.fileUrl,
            status: 'success',
            name: res.data?.fileInfo?.originalName,
            templateId: res.data?.id,
            templateContent: res.data?.templateContent,
          }],
          templateParseContent: templateParseContent,
        }

        state.formData = data
      }).finally(() => {
        state.page.templateReady = true
      })
    }
    const toListPage = () => {
      router.push({
        path: '/system/aiDocManage/templateManage'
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

    const updateFileContent = () => {
      state.formData.fileList?.forEach(item => {
        // 只针对上传成功的
        if (item.status === 'success') {

          // 如果已经有内容了，就不再处理
          if (item.templateContent) {
            return item
          }

          // 无内容，则写入内容
          item.templateContent = item.data?.templateContent
          return item
        }
      })
    }
    const handleFileClickCallback = async (targetFile) => {
      // 通过文件id，使用列表中文件的最新内容
      const fIndex = state.formData.fileList?.findIndex(item => item.id === targetFile.id)
      const file = state.formData.fileList[fIndex]

      const lastIndex = file.name.lastIndexOf('.')
      const docTitle = file.name.slice(0, lastIndex)

      // 调出编辑弹窗
      modal({
        title: `编辑：${file.name}`,
        data: file.templateContent,
        docTitle,
        className: 'my-drawer-template',
        component: () =>import("../component/drawerEdit.vue"),

        // 弹窗保存回调
        submit: async ({ data, handleClose }) => {
          state.formData.fileList[fIndex].templateContent = data
          handleClose()
        }
      })
    }

    const initFileChangeCb = () => {
      const fileListIndex = pageData.form?.findIndex(item => item.prop === 'fileList')
      pageData.form[fileListIndex].handleFileClickCallback = handleFileClickCallback
    }
    
    onMounted(() => {
      getClassificationData()
      initFormData()
      initFileChangeCb()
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
    };
  },
});
</script>
<style lang="scss" scoped>
.form-box {
  margin: 40px auto 0;
  max-width: 1200px;
  overflow: hidden;
}
.form {
  :deep .editor—wrapper {
    height: 600px;
  }
}
.footer {
  text-align: center;
}
.custom-form {
  :deep .el-form-item {
    width: 100%;
  }
}
</style>
