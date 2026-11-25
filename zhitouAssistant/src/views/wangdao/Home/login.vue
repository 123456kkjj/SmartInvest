<template>
  <el-dialog
    :model-value="visible"
    :title="'登录'"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="800px"
  >
    <div class="login-right columnFlex">
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="用户" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            @keydown.enter="handleSubmit"
          >
            <template #prefix>
              <span class="iconfont icon-yonghu"></span>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password" style="position: relative">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            @keydown.enter="handleSubmit"
          >
            <template #prefix>
              <span class="iconfont iconmima"></span>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item style="background: none">
          <el-button
            class="submit"
            @click="handleSubmit"
            :loading="submitLoading"
            type="primary"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import {
  defineComponent,
  reactive,
  toRefs,
  nextTick,
  onMounted,
  ref,
  onUnmounted,
} from "vue";
import { ElForm, ElMessage } from "element-plus";
import { accountLogin, getCode } from "./api";
import { useRouter } from "vue-router";
import { setToken, getFirstMenu, getToken, toTalkConversion } from "@/utils/auth";
import { getModelList } from '@/views/wangdao/wangdaoModel/service/api'
import { isLawEnv } from '@/utils/env';
export default defineComponent({
  props: {
    data: {
      type: Object,
    },
    close: {
      type: Function,
    },
  },
  setup(prop) {
    const state = reactive({
      visible: true,
      form: {
        username: "",
        password: "",
      },
      submitLoading: false,
      rules: {
        username: [{required: true,message: "请输入用户名",},],
        password: [{required: true,message: "请输入密码",},],
      },
    });
    const formRef = ref<typeof ElForm>();
    const submitLoading = ref<boolean>(false);
    const handleClose = () => {
      prop.close();
    };
    const router = useRouter();

    const getLawModel = async () => {
      const data = await getModelList().then(res => {
        const d = res.data.filter(item => item.keywordDomain === 'law')
        return d[0]
      })
      return data
    }
    const handleSubmit = () => {
      const valid: boolean | undefined = formRef.value?.validate();
      if (valid) {
        submitLoading.value = true;
        accountLogin(state.form).then(async (res) => {
           setToken(res.data.Authorization);
           handleClose()
            if (isLawEnv.value) {
              const lawModelData = await getLawModel()
              const query = {
              modelData: lawModelData
              }
              localStorage.setItem('chatQuery', JSON.stringify(query))
              router.push('/modelTalk')
            } else {
              toTalkConversion()
            }
            submitLoading.value = false;
          }).catch((err) => {
            ElMessage.error(err.response.data.msg)
            submitLoading.value = false;
          });
      }
    };

    onMounted(() => {});
    return {
        formRef,
      handleClose,
      handleSubmit,
      ...toRefs(state),
    };
  },
});
</script>
<style lang="scss" scoped>
.info {
  width: 100%;
  align-items: flex-start;
  height: 320px;
}
.left-info {
  width: 30%;
}
.right-info {
  width: 70%;
  height: 300px;
  text-align: center;
  img {
    width: 100%;
    height: 100%;
  }
}
canvas {
  width: 0;
  height: 0;
}
</style>