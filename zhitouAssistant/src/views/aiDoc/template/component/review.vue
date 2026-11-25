<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    :width="1000"
  >
    <div>
      <p style="text-align: center; font-size: 18px; font-weight: 500;">{{templateName}}</p>
      <element v-html="templateContent"></element>
      </div>
    <template #footer>
      <el-button type="primary" :loading="pdfLoading" @click="handleExportPdf">导出PDF</el-button>
      <el-button @click="handleClose">关闭</el-button>
    </template>
  </el-dialog>
</template>
<script lang="ts">
import {
  defineComponent,
  reactive,
  toRefs,
  ref,
  onMounted,
  computed,
  watch,
} from "vue";
import store from "@/store";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { templateDetail } from "../service/api";
import { convertFileToPdf } from "@/views/aiDoc/outline/components/service/pdfConvert";
import { downloadFileStream } from "@/utils";
export default defineComponent({
  name: "review",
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
    templateId: {
      type: Number,
    },
  },
  setup(prop, { emit }) {
    const route = useRoute();
    const router = useRouter();
    const state = reactive({
      visible: true,
      templateContent: "",
      templateName:'',
      pdfLoading: false,
    });
    const getTemplateDetail = async (id) => {
      return await templateDetail(id).then((res: any) => {
        if (res.code === 200) {
          return {
            templateContent: res?.data?.templateContent,
            templateName: res?.data?.templateName,
          }
        }

        return {
          templateContent: '',
          templateName: '',
        };
      });
    };
    const init = async () => {
      const data = await getTemplateDetail(prop.templateId);
      state.templateContent = data.templateContent|| [];
      state.templateName = data.templateName|| '';
    }

    const handleClose = () => {
      state.visible = false;
      prop.close(300);
    };
    // HTML 字符串包成 .html 文件，复用已有 /manage/sys/pdf/convert 接口转 PDF
    const handleExportPdf = async () => {
      if (!state.templateContent) {
        ElMessage.warning('暂无可转换的内容');
        return;
      }
      state.pdfLoading = true;
      try {
        const html = `<!DOCTYPE html><html><head><meta charset="UTF-8"></head><body>${state.templateContent}</body></html>`;
        const htmlFile = new File([html], `${state.templateName || '商务素材'}.html`, { type: 'text/html' });
        const pdfFile = await convertFileToPdf(htmlFile);
        downloadFileStream(pdfFile.name, pdfFile);
      } catch (e) {
        ElMessage.error('转PDF失败，请重试');
      } finally {
        state.pdfLoading = false;
      }
    };
    onMounted(() => {
      init();
    });
    return {
      ...toRefs(state),
      // pageData,
      // toPage,
      handleClose,
      handleExportPdf,
      init,
      getTemplateDetail,
    };
  }
});
</script>
<style lang="scss" scoped></style>
