<template>
  <div class="assistant-index">
    <answer-assistant :isHomePage="true" :inputAreaSubmitCb="inputAreaClick">
      <template #contentChat>
        <div class="hearder-box" ref="appRef">
          <p class="font-title">
            智投
            <span class="color-style">AI助手</span>
          </p>
          <div class="heard-title">
            <img class="img-box" src="@/assets/img/aiWudaoAssistant/robot.png" alt="">
            <p class="title-text">Hello! 我是智投<span class="color-text">AI助手</span>,有什么问题都可以随时问我~</p>
          </div>
          <div class="flex-card">
            <div class="card" v-for="(menu, menuIndex) in functionMenu" :key="menuIndex">
              <p class="card-title">{{ menu.moduleName }}</p>
              <ul>
                <li v-for="(item, index) in menu.functionList" :key="index"
                  :class="{ 'usable-style': item.usable, 'cursor-pointer': true }" :title="item.title"
                  @click="jumpTo(item.type)">
                  <div class="left">
                    <img class="icon-box" :src="require(`../../../assets/img/aiWudaoAssistant/${item.icon}`)" alt="图标">
                  </div>
                  <div class="right-text">
                    <p class="card-sub-title">{{ item.title }}</p>
                    <span class="tip">{{ item.tipText }}</span>
                  </div>
                </li>
              </ul>
            </div>
          </div>

        </div>
      </template>
    </answer-assistant>

  </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, computed, nextTick, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from "vuex"
import { toDefaultAiAssistant, updateDefaultInputText } from '@/utils/auth'
import { ElMessageBox, ElMessage } from "element-plus"
import answerAssistant from "@/views/wudaoAssistant/wudaoAssistantModel/answerAssistant/index.vue"
import EventBus from '@/utils/eventBus';
import { getWudaoKnowledgeUrl } from '@/utils/env'
import { questionChat } from './service/api'
import useAutoScale from './service/useAutoScale'

export default defineComponent({
  components: {
    // 注册组件（虽然模板中未直接使用，但保留导入）
    answerAssistant
  },
  setup() {
    const { appRef } = useAutoScale()
    const router = useRouter();
    const route = useRoute();
    const store = useStore();

    const functionMenu = reactive([
      {
        moduleName: '通用应用',
        functionList: [
          { icon: 'icon1-1.png', title: '以文生图', tipText: '一键生成统计图表', path: '', type: '', usable: false },
          { icon: 'icon1-2.png', title: 'PPT助手', tipText: '智能排版，海量PPT模板', path: '', type: '', usable: false },
          { icon: 'icon1-3.png', title: '视频制作', tipText: 'AI视频剪辑，一键成片', path: '', type: '', usable: false },
        ]
      }, {
        moduleName: '专属应用',
        functionList: [
          { icon: 'icon2-1.png', title: '智投写作助手', tipText: '各种公文报告自动生成', path: '/aiDoc', type: 'aiDoc', usable: true },
          { icon: 'icon2-2.png', title: '运营管理助手', tipText: '路网运营数据分析助手', path: '', type: '', usable: false },
          { icon: 'icon2-3.png', title: '养护助手', tipText: '道路养护分析助手', path: '', type: '', usable: false },
        ]
      }, {
        moduleName: '研发通道',
        functionList: [
          { icon: 'icon3-1.png', title: 'AI知识中台', tipText: '企业知识图谱智能构建', path: '', type: 'knowledge', usable: true },
          { icon: 'icon3-2.png', title: 'SQL助手', tipText: '快速构建查询，优化数据库操作', path: '', type: '', usable: false },
          { icon: 'icon3-3.png', title: 'AI代码助手', tipText: '辅助开发人员进行AI开发', path: '', type: '', usable: false },
        ]
      },
    ]);

    const userId = computed(() => {
      return store.getters?.currentUser?.id
    });

    let timer: number | null = null;

    const jumpTo = (type: string) => {
      switch (type) {
        case 'aiDoc':
          router.push({ path: '/aiDoc' });
          break;
        case 'knowledge':
          window.open(getWudaoKnowledgeUrl.value);
          break;
      }
    };

    const debounce = (fn: Function, wait = 500) => {
      if (timer) {
        clearTimeout(timer);
      }
      timer = window.setTimeout(fn, wait);
    };

    const createdNewChat = async () => {
      if (route.fullPath == '/aiAssistant/index') {
        localStorage.setItem('chatQueryAssistant', JSON.stringify({}));
        EventBus.emit('addChat', true);
      }
      router.push({ name: 'answerAssistant' });
    };

    const inputAreaClick = (text: string, modelType: number) => {
      if (modelType === 1) {
        updateDefaultInputText(text);
        nextTick(() => {
          toDefaultAiAssistant();
        });
      } else if (modelType === 2) {
        const params = { addNewChat: true, question: text, modelType: 2 };
        localStorage.setItem('chatQueryAssistant', JSON.stringify(params));
        nextTick(() => {
          router.push({ name: 'answerAssistant' });
        });
      }
    };

    // 返回模板中需要使用的变量和方法
    return {
      appRef,
      functionMenu,
      userId,
      jumpTo,
      debounce,
      createdNewChat,
      inputAreaClick
    };
  }
})
</script>
<style scoped lang="scss">
/* 媒体查询调整缩放比例 */
// @media screen and (max-width: 1440px) {
//   .box-sty {
//     width: 140%;
//     height: 100%;

//     /* 同时考虑宽高比例的缩放 */
//     transform:
//       translate(-15%, -15%) scale(calc(1/1.4));
//   }
// }
.assistant-index {
  height: 100%;

  .hearder-box {
    flex: 1;
    transform: scale(var(--scale-factor, 1));
    transform-origin: 0 0;
    width: var(--content-width, 1524px);
    height: var(--content-height, 600px);
    // position: absolute;
    left: 0;
    top: 0;
    .font-title {
      font-family: "Source Han Sans SC", "Noto Sans CJK SC", "Microsoft YaHei", Arial, sans-serif;
      font-style: italic;
      font-weight: 700;
      font-size: 24px;
      color: #161630;

      .color-style {
        font-family: "Source Han Sans SC", "Noto Sans CJK SC", "Microsoft YaHei", Arial, sans-serif;
        font-style: italic;
        font-weight: 700;
        font-size: 24px;
        text-transform: none;
        background: linear-gradient(0deg, #2AB4F4 0%, #2A5BF4 100%);
        -webkit-background-clip: text;
        /* 兼容 WebKit 浏览器 */
        background-clip: text;
        color: transparent;
        /* 让文字颜色透明，显示背景色 */
      }
    }

    .heard-title {
      position: relative;
      margin-top: 20px;
      margin-left: 2%;

      .img-box {
        height: 180px;
      }

      .title-text {
        position: absolute;
        top: 95px;
        left: 200px;
        font-family: "Source Han Sans SC", "Noto Sans CJK SC", "Microsoft YaHei", Arial, sans-serif;
        font-weight: 700;
        font-size: 30px;
        color: #161630;
        font-style: italic;
        letter-spacing: 2px;

        .color-text {
          color: #2a5bf4;
        }
      }
    }

    .flex-card {
      display: flex;
      // margin-top: 190px;

      .disable-style {
        filter: grayscale(100%);
        /* 完全灰度 */
        opacity: 0.6;
        /* 可选：降低透明度增强置灰效果 */
      }

      .card {
        margin-right: 26px;
        box-sizing: border-box;
        padding: 16px;
        font-family: Source Han Sans, Source Han Sans;
        font-weight: 500;
        font-size: 16px;
        color: #161630;
        width: 32%;
        border-radius: 8px;
        background: linear-gradient(161deg, #DEEAFF 5%, #DCEDFF 100%);
        &:last-child {
          margin-right: 0;
        }

        .card-title {
          margin-bottom: 28px;
        }

        ul {
          li {
            display: flex;
            margin-bottom: 12px;
            // height: 71px;
            padding: 10px;
            background: #FFFFFF;
            border-radius: 4px;
            border: 1px solid rgba(211, 216, 232, 0.6042);

            .left {
              display: flex;
              justify-content: center;
              align-items: center;
              width: 50px;
              height: 50px;
              background: #f4f4f4;
              border-radius: 6px;
              margin-right: 10px;

              .icon-box {
                width: 24px;
              }
            }

            .right-text {
              .card-sub-title {
                font-family: Source Han Sans, Source Han Sans;
                font-weight: 500;
                font-size: 16px;
                color: #8d8d9a;
                margin-bottom: 10px;
              }

              .tip {
                font-size: 15px;
                color: #8A8C8E;
              }
            }
          }
        }

        .usable-style {
          color: #161630;

          .left {
            background: #e5ebfe;
          }

          .right-text {
            .card-sub-title {
              font-family: Source Han Sans, Source Han Sans;
              font-weight: 500;
              font-size: 16px;
              color: #161630;
              margin-bottom: 10px;
            }
          }

        }

        .row {
          margin-bottom: 10px;
          display: flex;
          align-items: center;

          .icon {
            display: inline-block;
            width: 22px;
            height: 24px;
            background: url('@/assets/img/aiWudaoAssistant/edit.png') no-repeat;
            margin-right: 10px;
          }

          .card-title {
            font-family: Source Han Sans, Source Han Sans;
            font-weight: 700;
            font-size: 16px;
          }
        }

        .text {
          display: inline-block;
          width: 195px;
          line-height: 20px;
          font-family: Source Han Sans, Source Han Sans;
          font-weight: 400;
          font-size: 13px;
        }
      }
    }
  }
}
</style>