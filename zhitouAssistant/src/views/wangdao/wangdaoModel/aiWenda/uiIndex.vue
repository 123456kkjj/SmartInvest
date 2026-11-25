<template>
  <div class="gi-wrapper">
    <div class="top fx fx-js-ac">
      <div class="left fx fx-ac">
        <div class="img-font border-box fx fx-ac">
          <span class="szg-img" />
          <span class="font">GI智能问答</span>
        </div>
        <el-button
          class="new-dialogue fx fx-ac"
          @click="addChat"
          :disabled="waitBtnDisabled"
        >
          <img src="./images/add-icon.png" class="img-plus" />
          新建对话
        </el-button>
      </div>
      <div class="right fx fx-ac">
        <el-button @click="back">返回</el-button>
        <el-button
          class="history-btn fx fx-ac"
          @click="handleClickHistory"
        >
          <img src="./images/history-icon.png" class="img-plus" />
          历史记录
        </el-button>
      </div>
    </div>
    <div class="main">
      <div class="main-content">
        <div class="main-left border-box">
          <div class="que-ans" id="mainContent">
            <!-- 机器人欢迎语+猜你想问 -->
            <img src="./images/robot.png" class="robot-img" />
            <div class="bot-guess-wrapper" v-if="!isHistory">
              <div class="left-bot fx">
                <img src="./images/answer.png" class="img-bot" />
                <div class="welcome welcome-bg border-box">
                  {{ currentModelData.welcome }}
                </div>
              </div>
              <div class="guess border-box">
                <div class="guess-top fx fx-js-ac">
                  <span class="black">为你推荐</span>
                  <span class="blue refresh">
                    <img src="./images/refresh.png" class="refresh-img" />
                    换一换
                  </span>
                </div>
                <div class="list fx">
                  <p
                    v-for="(item, index) in currentModelData.faqList"
                    :key="index"
                    @click="goChat(item)"
                    class="item"
                  >
                    {{ item }}
                  </p>
                </div>
              </div>
            </div>
            <div
              class="content-item"
              v-for="(item, index) in chatData"
              :key="index"
            >
              <!-- 用户提问 -->
              <div class="user-question-box bot-wrapper float-left bot" :class="{ 'first-user': index === 0 }" v-if="item.type === 'user' && !item.answer.hide">
                <div class="left-bot fx">
                  <img src="./images/user-icon.png" class="img-bot" />
                  <div class="user-question">{{ item.answer.message }}</div>
                </div>
              </div>
              <!-- 机器人回答 -->
              <div
                class="bot-wrapper float-left bot"
                v-if="item.type === 'bot'"
              >
                <div class="left-bot fx">
                  <img src="./images/answer.png" class="img-bot" />
                  <div class="answer-box border-box">
                    <AiAssistant
                      :chatItem="item.answer"
                      :callback="checkPdf"
                      :feedbackCallback="feedback"
                      :submitCallback="submit"
                      :evaluateType="currentModelData.evaluateType"
                      @startType="startType"
                    ></AiAssistant>
                  </div>
                </div>
                <!-- 是或不是 -->
                <!-- <div class="left-bot fx">
                <img src="./images/bot.png" class="img-bot" />
                <div class="welcome white-bg yes-no">
                  <p>请问您想问的是不是：规模以上企业的含义和说明？</p>
                  <p class="provide">以上内容均由望道大模型支持生成</p>
                </div>
                <div class="yes-no fx">
                  <span class="yes fx fx-jc-ac">是</span>
                  <span class="no fx fx-jc-ac">不是</span>
                </div>
              </div> -->
                <!-- 答案生成检索中 -->
                <div class="loading-box" v-if="(!item.answer.isEnd || item.answer.isEnd !== 1)">
                  <div class="loading-text">
                    <img src="./images/loading-icon.png" class="loading-icon" />
                    <span>{{ provideText(check) }}检索中…</span>
                  </div>
                  <div class="loading-stop" @click="stopAnswer()">停止生成</div>
                </div>
                <!-- 复制+重新生成-->
                <div
                  class="copy-create"
                  v-if="
                    item.answer.isEnd === 1 &&
                    JSON.stringify(item.answer.select_questions) === '[]'
                  "
                >
                  <div>
                    <div class="provide" v-if="!item.answer.historyItem">
                      <img src="./images/provide-icon.png" class="provide-icon" />
                      <span class="provide-text">{{ provideText(item.answer.questionType) }}提供回答内容</span>
                    </div>
                  </div>
                  <div class="feedback-box">
                    <div
                      class="feedback-btn"
                      @click="replayMsg"
                      v-if="
                        index === chatData.length - 1 &&
                        item.answer.task_type === 'policy' &&
                        item.answer.isHistoryBtn === 0
                      "
                    >重新生成</div>
                    <div class="feedback-btn" @click="copyAll(index)">复制答案</div>
                    <div class="feedback-btn">分享</div>
                  </div>
                </div>
                <!-- 继续提问 -->
                <div
                  class="continue-ask"
                  v-if="
                    item.answer.recommend_questions &&
                    item.answer.recommend_questions.length > 0 &&
                    JSON.stringify(item.answer.select_questions) === '[]' &&
                    index === chatData.length - 1 &&
                    item.answer.isHistoryBtn === 0 && !startText
                  "
                >
                  <div class="text">继续问：</div>
                  <div class="continue-item fx-1">
                    <span
                      class="item"
                      v-for="(it, index) in item.answer.recommend_questions"
                      :key="'1' + index"
                      style="line-height: 25px"
                      @click="submit(it)"
                      >{{ it }}</span
                    >
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div
          class="main-right border-box"
          v-show="showHistory"
          :class="showHistory ? 'enter-drawer' : 'exit-drawer'"
        >
          <historyPop
            class="fx-1 history-pop"
            ref="historyRef"
            :currentChatNo="currentChatNo"
            :currentModelDataId="currentModelData.id"
            @getHistoryDetailChatNo="getHistoryDetailChatNo"
            @handleCloseHistory="handleCloseHistory"
            @clearChatData="clearChatData"
          ></historyPop>
        </div>
      </div>
      <!-- 提问输入框底部 -->
      <div class="ask-footer fx">
        <div class="ask-wrapper">
          <div class="popover" v-if="associativeList.length > 0">
            <div class="popover-content">
              <div
                class="associative"
                v-for="(item, index) in associativeList"
                :key="index"
                @click="submit(item)"
              >
                {{ item }}
              </div>
            </div>
          </div>
          <div class="ask-check fx float-right">
            <el-button
              plain
              class="fx fx-jc-ac origin"
              :class="{ checked: check === 'data' }"
              @click="handleType('data')"
            >问数据</el-button>
            <el-button
              round
              class="fx fx-jc-ac origin second"
              :class="{ checked: check === 'knowledge' }"
              @click="handleType('knowledge')"
              v-if="!page.isHuaduEnv"
            >问知识</el-button>
            <el-button
              round
              class="fx fx-jc-ac origin second"
              :class="{ checked: check === 'enterprise' }"
              @click="handleType('enterprise')"
              v-if="!page.isHuaduEnv"
            >问企业</el-button>
          </div>
          <div class="el-input-style">
            <el-input
              type="textarea"
              :rows="4"
              v-model="inputText"
              placeholder="在此处请输入您想了解的内容"
              @keydown.enter="handleKeyDown"
              @blur="blurEvent"
              @input="debounce(questionAssociative, 500)"
            >
            </el-input>
            <el-popover
              placement="top"
              trigger="hover"
              content="功能建设中"
              popper-class="gi-popover"
            >
              <template #reference>
                <div class="microphone fx fx-jc-ac">
                  <span class="icon"></span>
                </div>
              </template>
            </el-popover>
            <div class="send-btn fx">
              <el-button
                type="primary"
                round
                class="fx fx-jc-ac"
                :disabled="btnDisabled"
                @click="submit(inputText)"
              >发送</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { disConnectSSE, questionChat, associateWord } from "../service/api";
import historyPop from "./component/historyPop.vue";
import { historyDetailChatNo } from "./api/index";
import {
  toRefs,
  ref,
  reactive,
  onMounted,
  onBeforeMount,
  watch,
  nextTick,
  onBeforeUnmount,
  computed,
} from "vue";
import { useRouter } from "vue-router";
import { getToken } from "@/utils/auth";
import AiAssistant from "./component/aiAssistant.vue";
import { ElMessage } from "element-plus";
import modal from "@/utils/modal";

export default {
  components: {
    AiAssistant,
    historyPop,
  },
  setup() {
    const router = useRouter();
    const goToback = () => {
      router.push("/modelindex");
    };
    // 获取当前登录用户信息
    const username = computed(() => {
      return localStorage.getItem("username");
    });
    const historyRef = ref(null);

    const state = reactive({
      currentModelData: {},
      streamType: 0,
      reConnectCount: 10,
      currentChatNo: "",
      chatData: [],
      inputText: "",
      waittingIndex: 1,
      btnDisabled: true,
      waitBtnDisabled: false,
      repeatTime: 0,
      waittingText: [
        "正在为您生成对话",
        "正在为您生成对话.",
        "正在为您生成对话..",
        "正在为您生成对话...",
      ],
      associativeList: [],
      rawAnswer: "",
      outputSymbol: "|",
      check: "data",
      flag: false,
      startText: false,
      page: {
        isHuaduEnv: process.env.VUE_APP_MODE === 'huadu',
      }
    });

    const blurEvent = () => {
      setTimeout(() => {
        state.associativeList = [];
      }, 500);
    };

    const replayMsg = () => {
      const msg =
        state.chatData[state.chatData.length - 2].answer.message || "";
      if (msg) {
        state.chatData.splice(-2);
        submit(msg);
      }
    };

    const copyAll = async (index) => {
      const itemElement = document.querySelectorAll(".content-item");
      const content = itemElement[index].querySelector('.repsone-content').querySelector('div');
      const range = document.createRange();
      range.selectNode(content);
      const selection = window.getSelection();
      selection.removeAllRanges();
      selection.addRange(range);

      try {
        document.execCommand("copy");
        alert("内容已复制到剪贴板");
      } catch (err) {
        console.error("复制失败: ", err);
      }

      selection.removeAllRanges();
    };

    const handleType = (button) => {
      if (state.waitBtnDisabled) {
        ElMessage.warning("正在返回答案中");
        return;
      }
      state.check = button;
    };

    const checkPdf = (fileurl) => {
      const isTxt = fileurl.match(/\.txt$/i) !== null;
      let components = null;
      if (isTxt) {
        components = () => import("@/components/previewDialog/previewTXT.vue");
      } else {
        components = () =>
          import("@/components/previewDialog/previewPDFAndWord.vue");
      }
      modal({
        url: fileurl,
        component: components,
      });
    };

    const feedback = () => {};

    const goChat = (val) => {
      if (state.waitBtnDisabled) {
        ElMessage.warning("正在返回答案中");
        return;
      }
      state.inputText = val;
      submit(val);
    };

    const addChat = (control = false) => {
      isHistory.value = false;
      historyRef.value?.clearChatNo();
      if (!state.currentChatNo && state.chatData.length == 0) {
        ElMessage.success("您已在新建对话中");
        return;
      }
      if (state.waitBtnDisabled) {
        ElMessage.warning("正在返回答案中");
        return;
      }
      const chatQuery = JSON.parse(localStorage.getItem("chatQuery") || "{}");
      const modelType = chatQuery.modelData.modelType;
      //对于未进行对话的新建对话 不会再次创建对话
      /*
      if ((modelType == 4 || modelType == 1) && state.chatData.length == 3) {
        ElMessage.success("您已在新建对话中");
        return;
      } else if (modelType != 4 && state.chatData.length == 1) {
        ElMessage.success("您已在新建对话中");
        return;
      }
      */
      state.chatData = [];
      state.currentChatNo = "";

      // startBtn();
    };

    const handleKeyDown = (e) => {
      if (e.ctrlKey && e.keyCode == 13) {
        state.inputText += "\n";
      } else {
        e.preventDefault();
        if (!state.inputText && !state.waitBtnDisabled) {
          ElMessage.warning("输入内容不能为空");
        } else if (state.waitBtnDisabled) {
          ElMessage.warning("正在返回答案中");
        } else {
          submit(state.inputText);
        }
      }
    };

    // 提问问题
    const submit = (val, control = "true", type = "question") => {
      clearTiper();
      if (!val) {
        ElMessage.warning("输入内容不能为空");
        return;
      }
      if (state.waitBtnDisabled) {
        ElMessage.warning("正在返回答案中");
        return;
      }
      state.inputText = "";
      state.waitBtnDisabled = true;
      //大家都在问的提问方式
      const btnAnswer = val == "start" && type == "button_id";




      // 问企业写死假返回
      if (state.check === "enterprise") {
        state.chatData.push({
          type: "user",
          answer: { message: val, hide: btnAnswer ? true : false, historyItem: false }
        });
        state.chatData.push({
          type: "bot",
          answer: { 
            id: state.dataId,
            message: val,
            hide: btnAnswer ? true : false,
            historyItem: false,
            questionType: state.check,
          },
        });
        setTimeout(() => {
          state.chatData[state.chatData.length - 1].answer["isEnd"] = 1;
          scrollToBottom();
          state.waitBtnDisabled = false;
        }, 1000);
        return
      }

      //点击联想问题的时候直接清空问题
      state.associativeList = [];
      if (control) {
        state.chatData.push({
          type: "user",
          answer: { message: val, hide: btnAnswer ? true : false, historyItem: false }
        });
      }
      state.repeatTime++;
      const form = {
        modelId: state.currentModelData.id,
        chatNo: state.currentChatNo,
        question: val,
        type: type,
        noSave: btnAnswer ? true : false,
        hiddenId: null,
        clientId: btnAnswer ? undefined : state.clientId,
        domainList: [],
        reqType: state.check === "data" ? 1 : 2,
      };
      //不是“大家都在问“的请求方式
      const notBtnAnswer = !btnAnswer;
      questionChat(form)
        .then((res) => {
          historyRef.value?.getHistoryPageQuery("today");
          if (window.EventSource && state.sse && notBtnAnswer) {
            state.currentChatNo = res.data.chatNo;
            state.dataId = res.data.dataId;
            return;
          }
          if (res.code == 200) {
            clearTiper();
            if (!form.noSave) {
              //noSave为true不返回流水号
              state.currentChatNo = res.data.chatNo;
            }
            //快速切换对话时；上一个对话还在pending时做过滤处理
            if (
              form.noSave ||
              (state.currentChatNo && state.currentChatNo == res.data.chatNo)
            ) {
              // modelType 1 AI助手 2 通用大模型 3 银行金融助手 4 AI国资助手
              if (state.currentModelData.modelType == 1) {
                res.data.answer["id"] = res.data.dataId;
                state.chatData.push({ type: "bot", answer: res.data.answer });
              } else if (state.currentModelData.modelType == 2) {
                state.chatData.push({
                  type: "bot",
                  answer: { message: res.data.answer.message },
                });
              } else if (state.currentModelData.modelType == 3) {
                state.chatData.push({
                  type: "bot",
                  answer: {
                    message: { ...res.data.answer, id: res.data.dataId },
                  },
                });
              } else if (state.currentModelData.modelType == 4) {
                state.chatData.push({
                  type: "bot",
                  answer: { message: res.data.answer },
                });
              }
            }
            state.repeatTime = 0;
          } else {
            clearTiper();
            state.waitBtnDisabled = false;
            if (state.repeatTime >= 3) {
              state.chatData.push({
                type: "bot",
                answer: { message: "当前在线体验流量受限，请稍后再试" },
              });
              state.repeatTime = 0;
              return;
            }
            submit(val, false);
          }
        })
        .catch(() => {
          clearTiper();
          state.waitBtnDisabled = false;
        });
      //”大家都在问“不需要加载等待提示
      if (notBtnAnswer) {
        setTiper();
      }
    };

    const scrollToBottom = () => {
      nextTick(() => {
        let element = document.getElementById("mainContent");
        element.scrollTop = element.scrollHeight;
      });
    };
    const scrollToBottomWithAnimation = () => {
      nextTick(() => {
        let element = document.getElementById("mainContent");
        element.scrollTo({
          top: element.scrollHeight,
          behavior: "smooth",
        });
      });
    };
    
    const startType = (startText) => {
      state.startText = startText
    }

    watch(
      () => state.chatData.length,
      (newVal, oldVal) => {
        if (!state.flag) {
          scrollToBottom();
        }
      },
      { deep: true }
    );

    watch(
      () => state.inputText,
      (val) => {
        state.btnDisabled = val && !state.waitBtnDisabled ? false : true;
      }
    );

    const questionAssociative = () => {
      if (!state.inputText)
        //请求为空直接过滤
        return;
      let associativeQuery = {
        modelId: state.currentModelData.id,
        keyword: state.inputText,
        domainList: [],
        type: 0,
        reqType: state.check === "data" ? 1 : 2
      };
      associateWord(associativeQuery).then((res) => {
        if (res.data) {
          //有可能返回为空
          state.associativeList = res.data.relative_questions;
        } else {
          state.associativeList = [];
        }
      });
    };
    //防止输入时频繁访问接口
    const debounce = (fn, wait = 500) => {
      if (!state.inputText) {
        state.associativeList = [];
      }
      clearTimeout(state.timer);
      state.timer = setTimeout(fn, wait);
    };

    onBeforeMount(() => {
      const chatQuery = JSON.parse(localStorage.getItem("chatQuery")) || {};
      state.currentModelData = chatQuery.modelData;
      /*
      state.chatData = [];
      getData().then(() => {
        startBtn();
      });
      */
    });
    onBeforeUnmount(() => {
      closeSSE();
    });
    //关闭SSE连接
    const closeSSE = () => {
      if (state.sse) {
        console.log("closeSSE", state.sse.close);
        state.sse.close();
        state.waitBtnDisabled = false;
        disConnectSSE(state.clientId);
      }
    };
    const createSSE = () => {
      if (window.EventSource) {
        closeSSE();
        state.sse = new EventSource(
          process.env.VUE_APP_APIHOST + `/sse/connect/${state.clientId}?token=${getToken()}`
        );
        console.log("state.sse", state.sse);

        state.sse.onopen = (evt) => {
          state.reConnectCount = 10;
          console.log("onopen", evt);
        };
        state.sse.onmessage = (evt) => {
          console.log("onmessage", evt);
          const data = JSON.parse(evt.data || "{}");
          //结束标识符
          if (data.code == 0) {
            //增量推送
            state.chatData[state.chatData.length - 1].answer["id"] =
              state.dataId;
            state.chatData[state.chatData.length - 1].answer["diagram"] =
              state.storageWsData["diagram"];
            state.chatData[state.chatData.length - 1].answer["quote"] =
              removeDuplicateArr(state.storageWsData["quote"]);
            state.chatData[state.chatData.length - 1].answer[
              "recommend_questions"
            ] = state.storageWsData["recommend_questions"];
            state.chatData[state.chatData.length - 1].answer["data_source"] =
              state.storageWsData["data_source"];
            state.chatData[state.chatData.length - 1].answer["isEnd"] = 1;
            state.chatData[state.chatData.length - 1].answer["isAdvise"] = 1;
            state.chatData[state.chatData.length - 1].answer[
              "isHistoryBtn"
            ] = 0;
            state.chatData[state.chatData.length - 1].answer["questionType"] = state.check;
            scrollToBottom();
            state.waitBtnDisabled = false;
            return;
          }
          //开始标识符
          if (data.code == 1) {
            //清除等待提示
            clearTiper();
            state.rawAnswer = "";
            state.chatData.push({ type: "bot", answer: { msg: "" } });
            return;
          }
          state.storageWsData = data;
          for (let key in data) {
            if (
              key === "quote" ||
              key === "diagram" ||
              key === "recommend_questions" ||
              key === "message" ||
              key === "data_source"
            ) {
              continue;
            } else {
              state.chatData[state.chatData.length - 1].answer[key] = data[key];
            }
          }
          scrollToBottom();
          console.log("结束标识符state.storageWsData", state.storageWsData);
          state.waitBtnDisabled = false;
        };
        state.sse.onerror = (e) => {
          console.log("onerror", e);
          state.waitBtnDisabled = false;
          //closeSSE()
          //因为配置到开发环境会一分钟自动断开 需要自动重连
          if (state.reConnectCount) {
            state.reConnectCount--;
            setTimeout(() => {
              createSSE();
            }, 1000);
          }
        };
      } else {
        state.waitBtnDisabled = false;
        console.log("你的浏览器不支持sse推流");
      }
    };
    //设置等待回答时的提示语以及按钮状态
    const setTiper = () => {
      clearTiper();
      state.chatData.push({
        type: "bot",
        answer: { msg: state.waittingText[0] },
      });
      state.waittingTimer = setInterval(() => {
        let len = state.waittingText.length;
        state.chatData[state.chatData.length - 1].answer.msg =
          state.waittingText[state.waittingIndex];
        state.waittingIndex = (state.waittingIndex + 1) % len;
      }, 300);
    };

    const removeDuplicateArr = (arr) => {
      const nameList = []
      const newArr = []
      if (arr.length > 0) {
        arr.forEach(item => {
          if (nameList.indexOf(item.title) < 0) {
            nameList.push(item.title)
            item.file_content_list = []
            item.file_content_list.push({
              file_content: item.file_content,
              index: item.index
            })
            newArr.push(item)
          } else {
            newArr[nameList.indexOf(item.title)].file_content_list.push({
              file_content: item.file_content,
              index: item.index
            })
          }
        })
      }
      return newArr
    };
    //清除等待回答时的提示语以及按钮状态
    const clearTiper = () => {
      state.waittingIndex = 1;
      if (state.waittingTimer) {
        clearInterval(state.waittingTimer);
        state.waittingTimer = null;
        state.chatData.pop();
      }
    };

    //历史记录按钮
    const showHistory = ref(false);
    const handleClickHistory = () => {
      showHistory.value = !showHistory.value;
    };
    const handleCloseHistory = () => {
      showHistory.value = false;
    };

    //查看历史对话项
    const isHistory = ref(false);
    const getHistoryDetailChatNo = (chatNo) => {
      state.flag = true;
      isHistory.value = true;
      state.currentChatNo = chatNo;
      state.chatData = [];
      historyDetailChatNo(chatNo)
        .then((res) => {
          if (res.code === 200) {
            res.data.forEach((item) => {
              state.chatData.push({
                type: "user",
                answer: {
                  message: item.question,
                },
              });
              if (item.answer) {
                const chatDataItem = {
                  type: "bot",
                  answer: {
                    ...(JSON.parse(item.answer || "{}") || {}),
                    id: item.id,
                    isEnd: 1,
                    isAdvise: 0,
                    isHistoryBtn: 1,
                    feedbackResult: item.feedbackResult,
                    historyItem: true
                  }
                }
                chatDataItem.answer.quote = removeDuplicateArr(chatDataItem.answer.quote)
                state.chatData.push(chatDataItem);
              } else {
                state.chatData.push({
                  type: "bot",
                  answer:
                    "抱歉，我没能理解您的意思，详细信息请致电人工客服！祝生活愉快！",
                });
              }
            });
          }
        })
        .finally(() => {
          scrollToBottomWithAnimation();
          state.flag = false;
        });
    };

    //清空对话框
    const clearChatData = () => {
      state.chatData = [];
      state.currentChatNo = "";
    };

    // 提供文本
    const provideText = (questionType) => {
      if (questionType === 'data') {
        return 'GI指标数据库'
      } else if (questionType === 'knowledge') {
        return '知识库'
      } else {
        return '企业库'
      }
    }

    // 停止输出答案
    const stopAnswer = () => {
        state.chatData[state.chatData.length - 1].answer["stopOutput"] = true;
    }
    const back = () => {
        router.back()
    }

    onMounted(() => {
      state.streamType = state.currentModelData?.streamType;
      if (window.EventSource && state.streamType) {
        //因为PC可以账号在多个电脑同时登录；使用随机数区分
        state.clientId =
          localStorage.getItem("username") +
          "_pc_" +
          String(Math.random() * 10000000).slice(0, 6);
        createSSE();
      }
      /*
      getWatermark().then((res) => {
        store.commit("user/saveWatermark", res.data);
      });
      */
    });

    return {
      back,
      submit,
      checkPdf,
      feedback,
      ...toRefs(state),
      getHistoryDetailChatNo,
      questionAssociative,
      debounce,
      goChat,
      handleType,
      addChat,
      copyAll,
      showHistory,
      handleClickHistory,
      replayMsg,
      historyRef,
      username,
      blurEvent,
      goToback,
      handleCloseHistory,
      clearChatData,
      handleKeyDown,
      isHistory,
      provideText,
      stopAnswer,
      startType
    };
  },
};
</script>

<style lang="scss" scoped>
$continue-ask-box-width: 60%;
$user-box-max-width: 50%;
$min-width: 420px;
.border-box {
  box-sizing: border-box;
}
.fx {
  display: flex;
}
.fx-c {
  display: flex;
  flex-direction: column;
}
.fx-1 {
  flex: 1;
}
.fx-js-ac {
  justify-content: space-between;
  align-items: center;
}
.fx-jc-ac {
  justify-content: center;
  align-items: center;
}
.fx-ac {
  align-items: center;
}

.float-left {
  float: left;
  clear: both; /* 清除浮动 */
}
.float-right {
  float: right;
  clear: both; /* 清除浮动 */
}
.black {
  font-family: PingFangSC, PingFang SC;
  font-size: 16px;
  color: #1D2129;
}
.blue {
  font-family: PingFangSC, PingFang SC;
  font-size: 16px;
  color: #0068FB;
}
.white {
  font-family: PingFangSC-Regular;
  font-size: 16px;
  color: #ffffff;
  line-height: 28px;
  font-weight: 400;
}
.gi-wrapper {
  width: 100%;
  height: 100%;
  overflow-x: hidden;
}
.top {
  height: 60px;
  background: rgba(255,255,255,0.3);
  box-shadow: 0px 2px 10px 0px rgba(0,0,0,0.06);
  .img-font {
    height: 60px;
    background-size: 100% 100%;
    padding-left: 24px;
    margin-right: 16px;
    .szg-img {
      display: inline-block;
      width: 39px;
      height: 36px;
      background-size: 100% 100%;
      margin-right: 8px;
      background-image: url("./images/logo.png");
    }
    .font {
      font-family: PingFangSC, PingFang SC;
      font-weight: 500;
      font-size: 18px;
      color: #1D2129;
    }
  }

  .new-dialogue {
    font-family: PingFangSC-Regular;
    font-size: 14px;
    color: #ffffff;
    font-weight: 400;
    padding-left: 13px;
    &.el-button {
      width: 116px;
      height: 38px;
      background: linear-gradient( 315deg, #009BFF 0%, #066CF8 100%);
      border-radius: 21px;
      font-family: PingFangSC, PingFang SC;
      font-size: 16px;
      color: #FFFFFF;
      .img-plus {
        width: 16px;
        height: 16px;
        background-size: 100% 100%;
        margin-right: 8px;
      }
    }
  }
  .right {
    padding-right: 40px;
    .history-btn{
      height: 34px;
      line-height: 34px;
      background: linear-gradient( 315deg, rgba(0, 155, 255, .1) 0%, rgba(52, 82, 255, .1) 100%);
      border-radius: 19px;
      border: 1px solid rgba(0,104,251,0.3);
      .img-plus {
        width: 16px;
        height: 16px;
        background-size: 100% 100%;
        margin-right: 8px;
      }
    }
  }
}

.middle {
  padding: 0 30px;
  height: 42px;
  background-image: url("./images/middle-bg.png");
  background-size: 100% 100%;
  .left {
    height: 100%;
    cursor: pointer;
    .back-img {
      width: 46px;
      height: 46px;
      background-size: 100% 100%;
      margin-right: 8px;
    }
    .font {
      font-family: PingFangSC-Semibold;
      font-size: 16px;
      color: #ffffff;
      letter-spacing: 0;
      text-shadow: 0 2px 4px #002461;
      font-weight: 600;
    }
  }
  .right {
    height: 100%;
    font-size: 28px;
    color: #ffffff;
    letter-spacing: 2px;
  }
}
.main {
  height: calc(100vh - 60px);
  background: #F3F6F9;
  overflow: hidden;
}
.main-left {
  height: calc(100vh - 252px);
  .que-ans {
    height: 100%;
    overflow-y: auto;
    transition: scroll-position 0.5s ease-out;
    position: relative;
    .robot-img{
      position: absolute;
      top: 40px;
      left: 40px;
      width: 84px;
      height: 84px;
    }
  }
  .left-bot {
    margin-bottom: 16px;
    position: relative;
    width: 55.55%;
    min-width: 800px;
    margin: 0 auto;
    .img-bot {
      width: 30px;
      height: 30px;
      background-size: 100% 100%;
      position: absolute;
      left: -46px;
    }
    .welcome {
      padding: 16px;
      font-family: PingFangSC-Regular;
      font-size: 16px;
      color: #303133;
      line-height: 28px;
      font-weight: 400;
      position: relative;
      width: 100%;
      margin: 0 auto;
      border-radius: 4px;
      border: 1px solid #FFFFFF;
      &.yes-no {
        padding-bottom: 0;
      }
    }
    .welcome-bg {
      height: 76px;
      background: url("./images/welcome-bg.png");
      background-size: 100% 100%;
      display: flex;
      align-items: center;
    }
    .white-bg {
      border-radius: 8px;
      background: #ffffff;
      box-shadow: 0px 4px 10px 0px rgba(176, 179, 187, 0.44);
      position: relative;
      &::before {
        content: "";
        position: absolute;
        top: 16px;
        left: -6px;
        width: 0;
        height: 0;
        border-top: 6px solid transparent;
        border-bottom: 6px solid transparent;
        border-right: 6px solid #ffffff;
      }
    }
    .yes-no {
      margin-top: 8px;
      margin-left: 16px;
      font-family: PingFangSC-Regular;
      font-size: 13px;
      color: #ffffff;
      letter-spacing: 0;
      font-weight: 400;
      .yes {
        width: 36px;
        height: 36px;
        background: linear-gradient(133deg, #27b0ff 0%, #1f5cef 100%);
        border: 1px solid rgba(46, 121, 248, 1);
        border-radius: 50%;
      }
      .no {
        margin-left: 9px;
        width: 36px;
        height: 36px;
        background: linear-gradient(180deg, #b2c2d1 0%, #374152 100%);
        border: 1px solid rgba(101, 108, 116, 1);
        border-radius: 50%;
      }
    }
  }
  .bot-guess-wrapper {
    padding-top: 34px;
    min-width: 892px;
    .guess {
      border-radius: 8px;
      width: 100%;
      width: 55.55%;
      min-width: 800px;
      margin: 0 auto;
      margin-top: 40px;
      .guess-top {
        .refresh{
          display: flex;
          align-items: center;
          cursor: pointer;
        }
        .refresh-img{
          display: block;
          width: 16px;
          height: 16px;
          margin-right: 8px;
        }
      }
      .list {
        padding-top: 20px;
        flex-wrap: wrap;
        .item {
          cursor: pointer;
          text-align: center;
          margin-right: 16px;
          margin-bottom: 16px;
          background: rgba(255,255,255,0.5);
          border-radius: 4px;
          border: 1px solid #FFFFFF;
          font-family: PingFangSC, PingFang SC;
          font-size: 16px;
          color: #4E5969;
          padding: 8px 24px;
          line-height: 1;
          &:hover {
            color: blue;
          }
        }
      }
    }
  }
  .bot-wrapper {
    width: 100%;
    .advise-button {
      position: absolute;
      right: 10px;
      top: 0;
    }
    .loading-box{
      margin: 12px auto;
      width: 55.55%;
      min-width: 800px;
      display: flex;
      justify-content: space-between;
      font-family: PingFangSC, PingFang SC;
      font-size: 16px;
      color: #0068FB;
      .loading-text{
        display: flex;
        align-items: center;
      }
      .loading-icon{
        width: 14px;
        height: 14px;
        margin-right: 8px;
        animation: rotate 1s linear infinite;
      }
      .loading-stop{
        cursor: pointer;
      }
    }
    .copy-create {
      margin: 12px auto;
      position: relative;
      width: 55.55%;
      min-width: 800px;
      display: flex;
      justify-content: space-between;
      .provide{
        display: flex;
        align-items: center;
        .provide-icon{
          width: 16px;
          height: 16px;
          margin-right: 8px;
        }
        .provide-text{
          font-family: PingFangSC, PingFang SC;
          font-size: 16px;
          color: #0068FB;
        }
      }
      .feedback-box{
        display: flex;
        justify-content: flex-end;
      }
      .feedback-btn{
        cursor: pointer;
        font-family: PingFangSC, PingFang SC;
        font-size: 16px;
        color: #0068FB;
        margin-left: 8px;
        border-left: 1px solid #0068FB;
        padding-left: 8px;
        &:nth-of-type(1){
          border-left: none;
        }
      }
    }
    .continue-ask {
      width: 55.55%;
      min-width: 800px;
      margin: 40px auto 0 auto;
      letter-spacing: 0;
      .text{
        font-family: PingFangSC, PingFang SC;
        font-weight: 500;
        font-size: 16px;
        color: #1D2129;
        margin-bottom: 16px;
      }
      .item {
        display: inline-block;
        padding: 8px 24px;
        margin-right: 11px;
        margin-bottom: 10px;
        background: rgba(255,255,255,0.5);
        border-radius: 4px;
        border: 1px solid #FFFFFF;
        font-family: PingFangSC, PingFang SC;
        font-weight: 400;
        font-size: 16px;
        color: #4E5969;
        line-height: 1;
        cursor: pointer;
        &:hover {
          color: #0068FB;
        }
      }
    }
  }
}
:deep(.main-content){
  position: relative;
  background: rgba(241,245,251,0.8);
  border-radius: 12px 12px 12px 12px;
  border: 1px solid #FFFFFF;
}
.main-right {
  z-index: 2;
  height: calc(100vh - 60px);
  position: absolute;
  right: 0;
  top: 0;
  transform: translateY(-100%);
}
.ask-footer {
  position: fixed;
  box-sizing: border-box;
  width: 100%;
  bottom: 0;
  padding-bottom: 32px;
  .ask-wrapper {
    width: 100%;
    width: 55.55%;
    min-width: 800px;
    margin: 0 auto;
    position: relative;
    .ask-check {
      margin-bottom: 8px;
      .origin {
        font-family: PingFangSC-Regular;
        font-size: 13px;
        color: #2e79f8;
        text-align: center;
        font-weight: 400;
        &.el-button {
          width: 74px;
          height: 32px;
          border-radius: 16px;
          border: 1px solid #8897B7;
          font-family: PingFangSC, PingFang SC;
          font-size: 15px;
          color: #4E5969;
          background: transparent;
        }
        &:hover,
        &.checked {
          color: #066CF8;
          &.el-button {
            border: 1px solid #0068FB;
          }
        }
      }

      .second {
        margin-left: 8px;
      }
    }
    :deep(.el-textarea) {
      .el-textarea__inner {
        height: 98px;
        resize: none; // 去除右下角图标
        border-radius: 8px;
        padding: 16px 116px 16px 72px;
        font-family: PingFangSC, PingFang SC;
        font-size: 16px;
        color: #1D2129;
      }
    }
    .el-input-style {
      clear: both;
      min-width: 242px;
      position: relative;
    }
    .microphone {
      width: 40px;
      height: 40px;
      background: linear-gradient( 315deg, rgba(0, 155, 255, .1) 0%, rgba(52, 82, 255, .1) 100%);
      border: 1px solid rgba(0,104,251,0.3);
      border-radius: 50%;
      position: absolute;
      top: 20px;
      left: 16px;
      .icon {
        display: block;
        width: 24px;
        height: 24px;
        background-image: url("./images/voice.png");
        background-size: 100% 100%;
      }
    }
    .send-btn {
      align-items: center;
      position: absolute;
      right: 16px;
      top: 23px;
      .el-button {
        width: 86px;
        height: 34px;
        background: linear-gradient( 315deg, #009BFF 0%, #066CF8 100%);
        border-radius: 17px;
        &.is-disabled {
          background: linear-gradient(180deg, #b2c2d1 0%, #5b6c89 100%);
        }
      }
    }
  }
  .popover {
    box-sizing: border-box;
    padding: 16px;
    width: 350px;
    height: 142px;
    background: rgba(255,255,255);
    border-radius: 4px;
    box-shadow: 0px 2px 10px 0px rgba(0,0,0,0.06);
    position: absolute;
    top: -110px;
    left: 56px;
    .associative {
      padding-left: 4px;
      line-height: 22px;
      cursor: pointer;
      text-align: left;
      font-size: 16px;
      color: #8897B7;
    }
    .associative:hover {
      background: #efefef;
    }
  }
  .popover-content {
    overflow: auto;
    height: 100%;
  }
  .popover-content::-webkit-scrollbar {
    width: 4px;
    max-height: 88px !important;
    border-radius: 4px;
  }
  .popover-content::-webkit-scrollbar-thumb {
    background: #c9cdd4;
  }
}
.enter-drawer {
  animation: enter-animation 0.6s ease;
  transform: translateY(0);
}
.exit-drawer {
  animation: leave-animation 0.6s ease;
}
.user-question-box{
  margin: 36px 0;
}
.user-question{
  font-family: PingFangSC, PingFang SC;
  font-weight: 500;
  font-size: 16px;
  color: #384D6B;
  width: 100%;
  height: 30px;
  display: flex;
  align-items: center;
}
.answer-box{
  padding: 16px;
  font-family: PingFangSC, PingFang SC;
  font-size: 16px;
  color: #384D6B;
  line-height: 28px;
  width: 100%;
  margin: 0 auto;
  background: rgba(255,255,255,0.5);
  border-radius: 4px;
  border: 1px solid #FFFFFF;
}
@keyframes enter-animation {
  0% {
    transform: translateY(-100%);
  }
  100% {
    display: block;
    transform: translateY(0);
  }
}
@keyframes leave-animation {
  0% {
    display: block;
    transform: translateY(0);
  }
  100% {
    transform: translateY(-100%);
  }
}
@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
<style lang="scss">
.gi-popover.el-popover.el-popper {
  min-width: auto;
  font-family: PingFangSC-Regular;
  font-size: 16px;
  color: #303133;
  font-weight: 400;
  border: 1px solid rgba(46, 121, 248, 1);
  width: auto !important;
  padding: 6px;
  .el-popper__arrow::before {
    border: 1px solid rgba(46, 121, 248, 1);
  }
}
</style>
