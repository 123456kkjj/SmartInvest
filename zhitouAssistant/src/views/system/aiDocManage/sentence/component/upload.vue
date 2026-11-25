<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="600px"
  >
    <g-btn-upload class="mutil-upload" action="/api/manage/sys/sentence/import" drag :showFileList="false" acceptType=".xls, .xlsx" @callback="uploadFileCB">
        <template #main>
            <el-button type="primary">批量导入</el-button>
        </template>
    </g-btn-upload>
    <div class="g-flex g-m-t-10">
      <el-link class="" :underline="false" type="primary" @click="downloadTemplate">点击下载模板</el-link>
    </div>

    <div class="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleClose">确认</el-button>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onMounted, computed } from "vue";
import { sentenceClassificationEdit, sentenceClassificationAdd, downTemplate } from "../service/api";
import { ElMessage, ElForm, FormInstance, UploadProps } from "element-plus";
import { downloadFile, ElMessageSuccess } from '@/utils';
import modal from '@/utils/modal';
export default defineComponent({
  name: "",
  props: {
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
    const state = reactive({
      visible: true,
      btnLoading: false,
      downloadLoading: false,
    });

    const handleClose = () => {
      state.visible = false
      prop.close(300);
    }
    const uploadFileCB = (res) => {
      // 提示信息
      modal({
        title: '提示',
        data: res.data,
        component: () =>import("./uploadMessage.vue"),
      })

      // 关闭弹窗，更新列表
      prop.getList()
      handleClose()
    }
    const downloadTemplate = () => {
      state.downloadLoading = true
      downTemplate().then((res) => {
          downloadFile(res)
          state.downloadLoading = false
      }).catch(() => {
          ElMessage.error('下载失败')
          state.downloadLoading = false
      })
    }
    onMounted(() => {
    });
    return {
      ...toRefs(state),
      handleClose,
      uploadFileCB,
      downloadTemplate,
    };
  },
});
</script>
<style lang="scss" scoped>
.footer {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
