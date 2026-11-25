<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="900px"
  >
    <div class="title g-m-b-20">概览：</div>
    <el-alert :title="getTitle" type="info" show-icon :closable="false" />

    <div class="g-m-t-20" v-if="data.fail > 0">
      <div class="title g-m-t-60 g-m-b-20">失败条目：</div>
      <el-table class="w-full" :data="data.failList">
        <el-table-column prop="rowData.tags" label="标签" />
        <el-table-column prop="reason" label="失败原因" width="180" />
      </el-table>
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
    data: {
      type: Object,
    }
  },
  setup(prop, { emit }) {
    const state = reactive({
      visible: true,
      btnLoading: false,
      downloadLoading: false,
    });
    const getTitle = computed(() => {
      const msg = `导入成功，共导入 ${prop.data.total} 条数据，成功 ${prop.data.success} 条，失败 ${prop.data.fail} 条`
      return msg
    })

    const handleClose = () => {
      state.visible = false
      prop.close(300);
    }
    onMounted(() => {
    });
    return {
      ...toRefs(state),
      handleClose,
      getTitle,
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
.fail-item {
  margin-top: 10px;
  font-size: 15px;
}
.title {
  font-size: 18px;
  font-weight: 500;
}
</style>
