<template>
  <div class="container">
    <div class="login-bg" aria-hidden="true">
      <img class="bg-map" src="@/assets/img/brand/xinge-map.svg" alt="" />
      <img class="bg-bird" src="@/assets/img/brand/xinge-pigeon.svg" alt="" />
    </div>

    <div class="banner" v-if="!isNoBrandEnv">
      <div class="brand-lockup">
        <img class="brand-mark" src="@/assets/img/brand/xinge-mark.svg" alt="信鸽智投" />
        <div class="brand-word">
          <span class="cn">信鸽智投</span>
          <span class="en">XINGE&nbsp;INTELLIGENT&nbsp;BID</span>
        </div>
      </div>
      <div class="banner-tag">CARRIER&nbsp;OF&nbsp;EVERY&nbsp;BID</div>
    </div>

    <div class="login-box">
      <div class="login-brand">
        <div class="eyebrow">MISSION&nbsp;·&nbsp;让每一份标书，使命必达</div>
        <div class="hero-title">把重要的标书<br><em>交给信鸽</em></div>
        <p class="hero-sub">收标 · 识标 · 拟标 · 送标<br>从招标文件到完整标书，一次有回执的送达。</p>
        <div class="route-line">
          <span class="route-dot done">收标</span>
          <span class="route-track"></span>
          <span class="route-dot done">识标</span>
          <span class="route-track"></span>
          <span class="route-dot active">拟标</span>
          <span class="route-track"></span>
          <span class="route-dot">送标</span>
        </div>
        <div class="brand-seal">信鸽专递&nbsp;·&nbsp;使命必达</div>
      </div>

      <div class="content">
        <div class="content-top">
          <img class="content-mark" src="@/assets/img/brand/xinge-mark.svg" alt="" />
          <span>XINGE&nbsp;·&nbsp;MISSION&nbsp;ROUTE</span>
        </div>
        <div class="title">欢迎体验<span class="brand-name">信鸽智投</span></div>
        <div class="subtitle">登录后继续你的送标航程</div>
        <el-form
          label-position="top"
          :model="form"
          class="form"
          :rules="rules"
          ref="formRef"
        >
          <el-form-item label="账号" prop="username">
            <el-input placeholder="请输入账号" v-model="form.username" @keyup.enter="customSubmit" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input placeholder="请输入密码" type="password" v-model="form.password" @keyup.enter="customSubmit" show-password/>
          </el-form-item>
          <el-form-item label="验证码" prop="captcha" v-if="form.type === '0'">
            <el-input placeholder="请输入验证码" v-model="form.captcha" :maxLength="8" @keyup.enter="customSubmit" style="width: calc(100% - 96px)" />
            <div class="login-code">
              <img :src="code" title="点击刷新验证码" @click="getCodeData()"/>
            </div>
          </el-form-item>
        </el-form>
        <el-button type="primary" class="w-full g-m-t-6 login-submit" :loading="submitLoading" @click="customSubmit">登录</el-button>
        <div class="login-foot">信鸽智投&nbsp;·&nbsp;让每一份标书使命必达</div>
      </div>
    </div>

    <footer>
      Copyright © {{ new Date().getFullYear() }} XINGE INTELLIGENT BID. All Rights Reserved
    </footer>
  </div>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, onMounted, ref, watch } from "vue";
import { ElForm, ElMessage } from "element-plus";
import { aesEncrypt} from "@/utils/index"
import { accountLogin, getCode, loginSlide, sysConfigItems } from "./api";
import { useRouter } from "vue-router";
import { setToken, toTalkConversion } from "@/utils/auth";
import store from '@/store'
import { getWatermark } from '@/views/system/watermarkSetting/service/api'
import { getModelList } from '@/views/wangdao/wangdaoModel/service/api'
import { isNoBrandEnv, isLawEnv, getBrandLogoUrl, getBrandName } from '@/utils/env'
import modal from '@/utils/modal';
import getThemeConfig from '@/theme/index'

export default defineComponent({
  props: {
  },
  setup(prop) {
    const state = reactive({
      form: {
        username: "",
        password: "",
        key: 0,
        captcha: "",
        type: '0', // 0-验证码 1-滑动码	
      },
      code: null,
      imgAble: true,
      submitLoading: false,
      rules: {
        username: [{required: true,message: "请输入用户名",},],
        password: [{required: true,message: "请输入密码",},],
        captcha: [{required: true,message: "请输入验证码",},],
      },
      page: {
        brandEnName: '',
      }
    });
    const formRef = ref<typeof ElForm>();
    const router = useRouter();

    watch(() => store.getters.system_preference, (newValue, oldValue) => {
      const brandObj = store.getters.system_preference?.find(item => item.label === 'brandEnName')
      state.page.brandEnName = brandObj?.value || ''
    }, { immediate: true })
    
    const getLawModel = async () => {
      const data = await getModelList().then(res => {
        const d = res.data.filter(item => item.keywordDomain === 'law')
        return d[0]
      })
      return data
    }

    const showVerify = () => {
      modal({
        component: () => import('@/components/gVerify.vue'),
        verifySucc: () => {
          // 滑动验证通过：用当前 key 生成校验串提交登录
          const newKey = String(state.form.key)
          handleSubmit({
            captcha: aesEncrypt(state.form.key, newKey),
          })
        }
      })
    }
    const customSubmit = () => {
      // 滑动验证
      if (state.form.type === '1') {
        showVerify()
      }
      // 图形验证码
      else if (state.form.type === '0') {
        handleSubmit()
      }
    }
    const handleSubmit = (params?) => {
      formRef.value?.validate((valid) => {

      if (valid) {
        state.submitLoading = true
        const form = {
          ...JSON.parse(JSON.stringify(state.form)),
          password: aesEncrypt(state.form.key, state.form.password),

          ...params,
        }


        accountLogin(form).then(async (res) => {
          setToken(res.data.Authorization);
          localStorage.setItem('username', state.form.username)
          localStorage.setItem('clientId', String(Math.random() * 10000000).slice(0, 6))
          store.dispatch('user/getUserInfo').then(async () => {
            
            if (isLawEnv.value) {
              const lawModelData = await getLawModel()
              const query = {
                modelData: lawModelData
              }
              localStorage.setItem('chatQuery', JSON.stringify(query))
              router.push('/modelTalk')
            } else {
              router.push('/aiDoc/generateOutline') //直接进入3步骤
              // toTalkConversion() //悟道对话的逻辑
            }
            state.submitLoading = false;
            getWatermark().then((res) => {
                store.commit('user/saveWatermark', res.data)
            })

          })
        }).catch((err) => {
          getCodeData()
          state.submitLoading = false;
        });
      }
      
      })
    };
    const getCodeData = ()=>{
      // 获取图形验证码

      // 获取16位整数的随机码
      state.form.key = Math.ceil(Math.random() * Math.pow(10, 16))
      const length = String(state.form.key).length
      // 随机数有可能取不到16位 后面补0
      if(length < 16){
        state.form.key *= Math.pow(10, 16 - length)
      }
      getCode(state.form.key).then((res)=>{
        state.form.captcha = ''
        // 兼容拦截器返回 AxiosResponse 或 Blob 两种情况
        const raw = res?.data instanceof Blob ? res.data : res
        const blob = raw instanceof Blob ? raw : new Blob([raw])
        const code = blob.type ? blob : new Blob([blob], { type: 'image/png' })
        state.code = window.URL.createObjectURL(code);  // 将他转化为路径
      })

      // 获取滑动验证码
      const data = {
        key: state.form.key,
      }
      loginSlide(data)
    }

    const initData = () => {
      const data = {
        paramCode: 'login_verify_type',
      }
      sysConfigItems(data).then(res => {
        state.form.type = res.data?.[0].paramValue || '0'
      })
    }
    onMounted(() => {
      initData()
      getCodeData()      
    });
    return {
      formRef,
      getCodeData,
      handleSubmit,
      ...toRefs(state),
      isNoBrandEnv,
      getBrandLogoUrl,
      getBrandName,
      customSubmit,
      getThemeConfig,
    };
  },
});
</script>
<style lang="scss" scoped>
.container {
  min-height: 100vh;
  background: #EAEFFF;
}
.banner {
  position: relative;
  padding: 12px 0;
  height: 56px;
  box-sizing: border-box;
  background: #F0F3FF;
  justify-content: space-between;
  color: rgba(0,0,0,0.85);
  font-size: 16px;
  line-height: 22px;
  z-index: 2;
  cursor: pointer;
  border-bottom: 1px solid #D4D7DE;
  img {
    height: 32px;
  }
}
.animation-box {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw !important;
  height: 100vh !important;
  overflow: hidden;
  text-align: center;
  z-index: 1;
  .video {
    position: relative;
    left: -200px;
    top: 50%;
    transform: translateY(-50%);
    height: 60%;
    min-height: 700px;
    object-fit: cover;
    transition: all ease-in-out 0.4s;
    opacity: 1;
    &.hide {
      opacity: 0;
    }
  }
}
.video-bg {
  background: #EAEFFF;
}
.video-shadow {
  mix-blend-mode: darken;
}
.login-box {
  position: relative;
  min-width: 1200px;
  width: 70vw;
  margin: 0 auto;
  height: calc(100vh - 140px);
  display: flex;
  align-items: center;
  z-index: 2;
  .content {
    position:absolute;
    top: 50%;
    right: 0;
    transform: translateY(-50%);
    padding: 32px 16px;
    width: 280px;
    border-radius: 4px;
    background-color: #fff;

    box-shadow: 0px 2px 20px 0px rgba(147,156,185,0.16);
    .title {
      margin-bottom: 24px;
      color: rgba(0,0,0,0.85);
      font-weight: 500;
      font-size: 24px;
      line-height: 24px;
      font-family: "Source Han Sans SC", "Noto Sans CJK SC", "Microsoft YaHei", Arial, sans-serif;
      font-style: italic;
      letter-spacing: 2px; /* 设置字体间距为 4px，可根据需要调整 */
    }
  }
}
:deep .el-form-item {
  margin-bottom: 24px;
  .el-form-item__content {
    margin-right: 0;
    width: 100%;
  }
}
:deep .el-input__wrapper {
  padding: 0;
  box-shadow: unset;
  border-bottom: 1px solid rgba(216, 216, 216, 1);
  .el-input__inner  {
  }
}
// 浏览器自动填充（记住账号密码后回填）的默认淡蓝背景，与白色卡片+下划线输入风格不符。
// Chrome autofill 样式优先级极高、普通 background 覆盖无效，标准做法是用 inset box-shadow
// 把填充背景盖成白色；-webkit-text-fill-color 保持文字颜色；大延迟 transition 兜底防背景闪回
:deep .el-input__inner {
  &:-webkit-autofill,
  &:-webkit-autofill:hover,
  &:-webkit-autofill:focus {
    -webkit-box-shadow: 0 0 0 1000px #fff inset;
    -webkit-text-fill-color: rgba(0, 0, 0, 0.88);
    caret-color: rgba(0, 0, 0, 0.88);
    transition: background-color 5000s ease-in-out 0s;
  }
}
:deep .form {
  .el-form-item__label {
    font-size: 15px;
    color: rgba(0,0,0,0.65);
    line-height: 20px;
  }
}
footer {
  position: relative;
  margin-top: 60px;
  width: 100%;
  color: rgba(0,0,0,0.25);
  font-size: 15px;
  text-align: center;
  line-height: 20px;
  z-index: 2;
}
.login-code {
  background: #fff;
  color: #000;
  font-size: 24px;
  width: 90px;
  height: 34px;
  line-height: 34px;
  position: absolute;
  right: -10px;
  bottom: 0px;
  cursor: pointer;
}
.tit {
  min-width: 180px;
	font-weight: 500;
}
.brand-name {
  background: linear-gradient(to right, #624AFF, #40B0FF);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  /* 兼容 Firefox */
  background-clip: text;
  color: transparent;
}
/* ===== 信鸽智投 · 登录页 ===== */
.container {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  background:
    radial-gradient(900px 540px at 6% -8%, #D3FFF2 0%, rgba(211, 255, 242, 0) 60%),
    radial-gradient(760px 520px at 100% -4%, #FFE9DA 0%, rgba(255, 233, 218, 0) 55%),
    radial-gradient(720px 560px at 66% 112%, #E2FFF8 0%, rgba(226, 255, 248, 0) 62%),
    #F6FCF9;
}
.login-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
  .bg-map {
    position: absolute;
    right: -120px;
    top: 40px;
    width: 1200px;
    opacity: .85;
  }
  .bg-bird {
    position: absolute;
    right: -120px;
    bottom: -180px;
    width: 760px;
    opacity: .55;
  }
}
.banner {
  position: relative;
  z-index: 3;
  height: 72px;
  padding: 0 42px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: transparent;
  border-bottom: 1px solid rgba(216, 238, 231, .65);
  .brand-lockup {
    display: flex;
    align-items: center;
    gap: 11px;
  }
  .brand-mark {
    width: 40px;
    height: 40px;
    filter: drop-shadow(0 10px 16px rgba(0, 121, 92, .2));
  }
  .brand-word {
    display: flex;
    flex-direction: column;
    gap: 4px;
    .cn {
      font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
      font-size: 20px;
      line-height: 1;
      letter-spacing: .12em;
      color: #0B2A24;
      font-weight: 700;
    }
    .en {
      font-size: 7px;
      line-height: 1;
      letter-spacing: .2em;
      color: #00A97F;
    }
  }
  .banner-tag {
    font-size: 9px;
    letter-spacing: .26em;
    color: #8AA9A0;
  }
}
.login-box {
  position: relative;
  z-index: 2;
  width: min(1180px, 92vw);
  min-width: 0;
  height: auto;
  flex: 1;
  margin: 0 auto;
  padding: 30px 0 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 64px;
}
.login-brand {
  flex: 1;
  min-width: 0;
  max-width: 570px;
  position: relative;
  padding-left: 8px;
  .eyebrow {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 10px;
    letter-spacing: .24em;
    color: #00795C;
    font-weight: 600;
    &::before {
      content: "";
      width: 30px;
      height: 2px;
      border-radius: 2px;
      background: linear-gradient(90deg, #00795C, #00A97F 55%, #C9A227);
    }
  }
  .hero-title {
    margin: 20px 0 0;
    font-family: "PingFang SC", "HarmonyOS Sans SC", "Microsoft YaHei", sans-serif;
    font-size: clamp(40px, 4.4vw, 58px);
    line-height: 1.24;
    font-weight: 800;
    letter-spacing: -.02em;
    color: #0B2A24;
    em {
      font-style: normal;
      background: linear-gradient(100deg, #00795C 0%, #00A97F 52%, #19C6C6 100%);
      -webkit-background-clip: text;
      background-clip: text;
      color: transparent;
      position: relative;
    }
    em::after {
      content: "";
      position: absolute;
      left: 0;
      right: 0;
      bottom: 2px;
      height: 6px;
      border-radius: 4px;
      background: linear-gradient(90deg, #E2552B, #FFC53D 55%, #C9A227);
      opacity: .8;
      z-index: -1;
    }
  }
  .hero-sub {
    margin: 22px 0 0;
    font-size: 15px;
    line-height: 2;
    color: #5A7B73;
    letter-spacing: .02em;
  }
  .route-line {
    margin-top: 34px;
    display: flex;
    align-items: center;
    gap: 8px;
    max-width: 520px;
  }
  .route-dot {
    flex-shrink: 0;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    height: 28px;
    padding: 0 12px;
    border-radius: 100px;
    background: rgba(255, 255, 255, .72);
    border: 1px solid #D8EEE7;
    font-size: 10px;
    letter-spacing: .14em;
    color: #8AA9A0;
    &.done {
      background: #D9F8EE;
      border-color: #B9ECDC;
      color: #00795C;
    }
    &.active {
      background: linear-gradient(120deg, #00795C, #00A97F 52%, #19C6C6);
      border-color: transparent;
      color: #FFFFFF;
      box-shadow: 0 0 0 4px rgba(0, 169, 127, .12), 0 10px 18px -12px rgba(0, 121, 92, .55);
    }
  }
  .route-track {
    flex: 1;
    height: 1px;
    min-width: 18px;
    background-image: linear-gradient(90deg, #C8EFDF 0 5px, transparent 5px 10px);
    background-size: 10px 1px;
  }
  .brand-seal {
    position: absolute;
    right: 10px;
    bottom: -34px;
    width: 150px;
    height: 150px;
    border-radius: 50%;
    border: 1.5px solid rgba(201, 162, 39, .5);
    color: #00795C;
    display: grid;
    place-items: center;
    transform: rotate(-10deg);
    font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
    font-size: 10px;
    letter-spacing: .14em;
    text-align: center;
    background: rgba(255, 255, 255, .45);
    box-shadow: inset 0 0 0 4px rgba(255, 255, 255, .65), inset 0 0 0 5px rgba(201, 162, 39, .16);
    pointer-events: none;
  }
}
.content {
  position: relative;
  width: 382px;
  flex-shrink: 0;
  padding: 30px 30px 24px;
  border-radius: 24px;
  background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
  border: 1px solid rgba(216, 238, 231, .95);
  box-shadow: 0 36px 70px -44px rgba(7, 86, 66, .45), inset 0 1px 0 rgba(255, 255, 255, .95);
  backdrop-filter: blur(14px);
  overflow: hidden;
  &::before {
    content: "";
    position: absolute;
    left: 0;
    right: 0;
    top: 0;
    height: 4px;
    background: linear-gradient(90deg, #00795C 0%, #00A97F 20%, #4BE3BF 42%, #E8C36A 64%, #C9A227 82%, #E2552B 100%);
  }
  &::after {
    content: "";
    position: absolute;
    right: -38px;
    bottom: -42px;
    width: 236px;
    height: 236px;
    background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64' fill='none' stroke='%2300A97F' stroke-width='1.3' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M16 7h.01' stroke='%23E2552B' stroke-width='2.4'/%3E%3Cpath d='M3.4 18H12a8 8 0 0 0 8-8V7a4 4 0 0 0-7.28-2.3L2 20'/%3E%3Cpath d='m20 7 2 .5-2 .5'/%3E%3Cpath d='M10 18v3M14 17.75V21'/%3E%3Cpath d='M7 18a6 6 0 0 0 3.84-10.61'/%3E%3C/svg%3E") no-repeat center / contain;
    opacity: .07;
    pointer-events: none;
  }
  .content-top {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 22px;
    font-size: 8px;
    letter-spacing: .22em;
    color: #8AA9A0;
    .content-mark {
      width: 22px;
      height: 22px;
    }
  }
  .title {
    margin-bottom: 8px;
    font-family: "PingFang SC", "HarmonyOS Sans SC", "Microsoft YaHei", sans-serif;
    font-size: 26px;
    font-weight: 800;
    letter-spacing: -.01em;
    color: #0B2A24;
    font-style: normal;
    line-height: 1.35;
  }
  .brand-name {
    margin-left: 6px;
    background: linear-gradient(100deg, #00795C 0%, #00A97F 52%, #19C6C6 100%);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
    -webkit-text-fill-color: transparent;
  }
  .subtitle {
    margin-bottom: 22px;
    font-size: 11px;
    letter-spacing: .06em;
    color: #8AA9A0;
  }
  .login-foot {
    margin-top: 18px;
    text-align: center;
    font-size: 9px;
    letter-spacing: .12em;
    color: #A0BDB4;
  }
}
:deep .el-form-item {
  margin-bottom: 18px;
  .el-form-item__content {
    margin-right: 0;
    width: 100%;
  }
  .el-form-item__label {
    padding-bottom: 6px;
    font-size: 11px;
    letter-spacing: .08em;
    color: #5A7B73;
    line-height: 20px;
  }
}
:deep .el-input__wrapper {
  padding: 0 12px;
  height: 42px;
  box-shadow: 0 0 0 1px #D8EEE7 inset;
  border-bottom: none;
  border-radius: 10px;
  background: #FBFEFC;
  .el-input__inner {
    font-size: 14px;
    color: #0B2A24;
  }
}
:deep .el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px #00A97F inset, 0 0 0 3px rgba(0, 169, 127, .1);
  background: #FFFFFF;
}
:deep .el-input__inner {
  &:-webkit-autofill,
  &:-webkit-autofill:hover,
  &:-webkit-autofill:focus {
    -webkit-box-shadow: 0 0 0 1000px #FBFEFC inset;
    -webkit-text-fill-color: #0B2A24;
    caret-color: #0B2A24;
    transition: background-color 5000s ease-in-out 0s;
  }
}
.login-code {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 92px;
  height: 42px;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid #D8EEE7;
  background: #FFFFFF;
  line-height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  img {
    width: 88px !important;
    height: 38px !important;
    object-fit: contain;
    display: block;
    cursor: pointer;
  }
}
.login-submit {
  height: 46px;
  border-radius: 12px;
  font-size: 15px;
  letter-spacing: .12em;
  margin-top: 4px;
}
footer {
  position: relative;
  z-index: 2;
  margin: 0 0 18px;
  color: #A0BDB4;
  font-size: 11px;
  letter-spacing: .06em;
  text-align: center;
}
@media (max-width: 1100px) {
  .login-brand {
    display: none;
  }
  .login-box {
    justify-content: center;
    width: 100%;
  }
  .content {
    margin: 0 auto;
  }
}

/* 覆盖旧版 .login-box .content 的绝对定位与窄卡片 */
.login-box .content {
  position: relative;
  top: auto;
  right: auto;
  transform: none;
  width: 382px;
  box-sizing: border-box;
  padding: 30px 30px 24px;
  border-radius: 24px;
  background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
  border: 1px solid rgba(216, 238, 231, .95);
  box-shadow: 0 36px 70px -44px rgba(7, 86, 66, .45), inset 0 1px 0 rgba(255, 255, 255, .95);
}
.login-brand .brand-seal {
  right: 24px;
  bottom: -178px;
  width: 126px;
  height: 126px;
  opacity: .7;
}
.login-box .content .title {
  margin-bottom: 8px;
  font-family: "PingFang SC", "HarmonyOS Sans SC", "Microsoft YaHei", sans-serif;
  font-size: 26px;
  font-weight: 800;
  font-style: normal;
  letter-spacing: -.01em;
  color: #0B2A24;
  line-height: 1.35;
}
</style>