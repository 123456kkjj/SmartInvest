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
      <!-- PDF/图片直接预览原始文件，避免“文档转 HTML”导致版式错乱 -->
      <iframe v-if="isPdf" class="origin-preview" :src="previewSrc"></iframe>
      <img v-else-if="isImage" class="origin-img" :src="previewSrc" alt="template" />
      <element v-else v-html="templateContent"></element>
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
      fileInfo: null as any,
      pdfLoading: false,
    });
    // 后端历史数据里 previewUrl 可能是 http://127.0.0.1:8082/...。
    // 安装版/端口变化或服务重启时会让 iframe 直接显示“拒绝连接”，统一转成当前站点相对路径。
    const previewSrc = computed(() => {
      const raw = state.fileInfo?.previewUrl || state.fileInfo?.fileUrl || ''
      if (!raw) return ''
      try {
        const url = new URL(raw, window.location.origin)
        if (/^https?:$/.test(url.protocol) && ['127.0.0.1', 'localhost'].includes(url.hostname)) {
          return `${url.pathname}${url.search}${url.hash}`
        }
        return raw
      } catch (e) {
        return raw
      }
    })
    const fileExtension = computed(() => String(state.fileInfo?.extension || '').toLowerCase())
    const isPdf = computed(() => fileExtension.value === 'pdf')
    const isImage = computed(() => ['png', 'jpg', 'jpeg', 'bmp', 'webp', 'gif'].includes(fileExtension.value))
    const getTemplateDetail = async (id) => {
      return await templateDetail(id).then((res: any) => {
        if (res.code === 200) {
          return {
            templateContent: res?.data?.templateContent,
            templateName: res?.data?.templateName,
            fileInfo: res?.data?.fileInfo,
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
      state.fileInfo = (data as any).fileInfo || null;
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
      previewSrc,
      isPdf,
      isImage,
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
<style lang="scss" scoped>
.origin-preview {
  width: 100%;
  height: 72vh;
  border: 0;
  background: #F7F9FB;
}
.origin-img {
  max-width: 100%;
  display: block;
  margin: 0 auto;
}
</style>
