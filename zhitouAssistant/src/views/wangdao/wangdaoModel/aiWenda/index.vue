<template>
  <el-container class="demo-index">
    <el-main>
      <div class="title fx">
        <div class="title-img"></div>
        <el-icon color="#409efc" class="icon-plus" @click="addChat">
          <CirclePlus />
        </el-icon>
      </div>
      <div class="main-con" id="mainContent">
        <div class="tips-part fx">
          <div class="icon-img"></div>
          <div class="main">
            <p>{{ currentModelData.welcome }}</p>
            <p class="font fx">
              <span>猜您想问:</span>
              <!--<span>换一换</span>-->
            </p>
            <ul class="question fx">
              <li
                v-for="(item, index) in currentModelData.faqList"
                :key="index"
                @click="goChat(item)"
                :title="item"
              >
                {{ item }}
              </li>
            </ul>
          </div>
        </div>
        <div
          class="tips-part fx ask-answer-part"
          v-for="(item, index) in chatData"
          :key="index"
        >
          <div class="bot" v-if="item.type === 'bot'">
            <div class="avatar">
              <img
                :src="currentModelData.webIcon"
                :alt="currentModelData.modelName"
              />
            </div>
            <div class="chat-con columnFlex">
              <AiAssistant
                :chatItem="item.answer"
                :callback="checkPdf"
                :feedbackCallback="feedback"
                :submitCallback="submit"
                :evaluateType="currentModelData.evaluateType"
              ></AiAssistant>
              <div
                class="recommend_questions_item"
                v-if="
                  item.answer.recommend_questions &&
                  item.answer.recommend_questions.length > 0
                "
              >
                <span style="padding-left: 4px" class="tip">继续提问？</span>
                <span
                  class="question"
                  v-for="(item1, index) in item.answer.recommend_questions"
                  :key="'1' + index"
                  style="line-height: 25px"
                  @click="submit(item1)"
                  >{{ item1 }}</span
                >
              </div>
            </div>
          </div>
          <div
            class="user"
            v-else-if="item.type === 'user' && !item.answer.hide"
          >
            <div class="avatar avatar-user"></div>
            <div class="chat-con">
              {{ item.answer.message }}
            </div>
          </div>
        </div>
      </div>

      <div class="ask-part fx">
        <div class="type-btn">
          <button
            :class="{ active: selBtn === 'txt' }"
            @click="handleType('txt')"
          >
            问数据
          </button>
          <button
            :class="{ active: selBtn === 'graph' }"
            @click="handleType('graph')"
          >
            问知识
          </button>
        </div>
        <div class="aks-part-pos">
          <div class="aks-popover">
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
          </div>
          <div class="ask-input-con fx">
            <div class="microphone-img"></div>
            <el-input
              class="ask-input"
              v-model="inputText"
              style="width: 660px"
              placeholder="在此处输入您想了解的内容"
              @keyup.enter="submit(inputText)"
              @input="debounce(questionAssociative, 500)"
            >
              <template #suffix>
                <div class="arrow-img" :disabled="btnDisabled"></div>
              </template>
            </el-input>
          </div>
        </div>
      </div>
    </el-main>
    <el-aside width="25%">
      <div class="title2-img"></div>
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="历史记录" name="历史记录">
          <el-input
            v-model="historyInput"
            style="width: 240px"
            placeholder="搜索历史记录"
            @change="handleChangeSearch"
          >
            <template #suffix>
              <el-icon class="el-input__icon"><search /></el-icon>
            </template>
          </el-input>
          <div class="history-parts">
            <div class="history">
              <p class="grey">当天</p>
              <p
                v-for="(item, idx) in dayArr"
                :key="idx"
                @mouseover="handleMouseOver('day', idx)"
                @mouseout="handleMouseOut('day')"
                @click="getHistoryDetailChatNo(item.chatNo)"
                :class="{ active: curDay === idx }"
              >
                <span class="font-over">{{ item.question }}</span>
                <span class="icons" v-show="curDay === idx">
                  <el-icon><Search /></el-icon>
                  <el-icon
                    class="delete"
                    @click="handleDeleteRecordId('today', item.id)"
                    ><Delete
                  /></el-icon>
                </span>
              </p>
            </div>
            <div class="history">
              <p class="grey">近一周</p>
              <p
                v-for="(item, idx) in weekArr"
                :key="idx"
                @mouseover="handleMouseOver('week', idx)"
                @mouseout="handleMouseOut('week')"
                :class="{ active: curWeeK === idx }"
              >
                {{ item.question }}
                <span class="icons" v-show="curWeeK === idx">
                  <el-icon><Search /></el-icon>
                  <el-icon
                    class="delete"
                    @click="handleDeleteRecordId('pastWeek', item.id)"
                    ><Delete
                  /></el-icon>
                </span>
              </p>
            </div>
            <div class="history">
              <p class="grey">全部</p>
              <p
                v-for="(item, idx) in totalArr"
                :key="idx"
                @mouseover="handleMouseOver('total', idx)"
                @mouseout="handleMouseOut('total')"
                :class="{ active: curTotal === idx }"
              >
                {{ item.question }}
                <span class="icons" v-show="curTotal === idx">
                  <el-icon><Search /></el-icon>
                  <el-icon
                    class="delete"
                    @click="handleDeleteRecordId('total', item.id)"
                    ><Delete
                  /></el-icon>
                </span>
              </p>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-aside>
  </el-container>
</template>
<script>
import { disConnectSSE, questionChat, associateWord } from "../service/api";
import {
  historyPageQuery,
  deleteRecordId,
  historyDetailChatNo,
} from "./api/index";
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
import dayjs from "dayjs";
import { ElMessageBox, ElMessage } from "element-plus";
import modal from "@/utils/modal";

export default {
  components: {
    AiAssistant,
  },
  setup() {
    const router = useRouter();

    const activeName = ref("历史记录");

    const curDay = ref(0);
    const curWeeK = ref(0);
    const curTotal = ref(0);

    const state = reactive({
      currentModelData: {},
      streamType: 0, // 0 不推流 1 增量推送 2 全量推送
      reConnectCount: 10,
      chatData: [],
      inputText: "",
      waittingIndex: 1,
      btnDisabled: false,
      repeatTime: 0,
      waittingText: [
        "正在为您生成对话",
        "正在为您生成对话.",
        "正在为您生成对话..",
        "正在为您生成对话...",
      ],
      associativeList: [],
      selBtn: "txt",
      rawAnswer: "",
      outputSymbol: "|",
    });

    const handleType = (button) => {
      state.selBtn = button;
    };

    const checkPdf = (fileurl) => {
      let components = () =>
        import("@/components/previewDialog/previewPDFAndWord.vue");
      modal({
        url: fileurl,
        component: components,
      });
    };

    const feedback = () => {};

    const goChat = (val) => {
      state.inputText = val;
      submit(val);
    };

    const handleClick = (tab, event) => {
      console.log(tab, event);
    };
    const handleMouseOver = (type, idx) => {
      if (type === "day") {
        curDay.value = idx;
      } else if (type === "week") {
        curWeeK.value = idx;
      } else {
        curTotal.value = idx;
      }
    };
    const handleMouseOut = (vl) => {
      curDay.value = 0;
      curWeeK.value = 0;
      curTotal.value = 0;
    };

    const addChat = (control = false) => {
      if (state.btnDisabled) {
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

      /*
      if (control) {
        state.chatData.push({
          type: "bot",
          answer: { message: state.currentModelData.welcome },
        });
        // startBtn()
      }
      */
    };

    // 提问问题
    const submit = (val, control = "true", type = "question") => {
      // 禁用时禁止发送
      /*
      if (state.btnDisabled) {
        return;
      }
      */
      //大家都在问的提问方式
      const btnAnswer = val == "start" && type == "button_id";
      /*
      const btnAnswer = val == "start" && type == "button_id";
      val = val?.trim() || "";
      if (val == "" || val == "\n") {
        state.inputText = "";
        return;
      }
      */
      //点击联想问题的时候直接清空问题
      state.associativeList = [];
      if (control) {
        state.chatData.push({
          type: "user",
          answer: { message: val, hide: btnAnswer ? true : false },
        });
      }
      state.inputText = "";
      state.repeatTime++;
      let form = null;
      form = reactive({
        modelId: state.currentModelData.id,
        chatNo: state.currentChatNo,
        question: val,
        type: type,
        noSave: btnAnswer ? true : false,
        hiddenId: null,
        clientId: btnAnswer ? undefined : state.clientId,
        domainList: [],
        reqType: state.selBtn === "txt" ? 1 : 2,
      });
      /*
      if (
        state.currentModelData.modelType != 4 &&
        state.currentModelData.modelType != 1
      ) {
        form = reactive({
          chatNo: state.currentChatNo,
          modelId: state.currentModelData.id,
          question: val,
          clientId: state.clientId,
          domainList: state.checkList ? state.checkList : [],
        });
      } else {
        form = reactive({
          chatNo: state.currentChatNo,
          modelId: state.currentModelData.id,
          question: val,
          type: type,
          noSave: btnAnswer ? true : false,
          clientId: btnAnswer ? undefined : state.clientId,
        });
      }
      */
      //不是“大家都在问“的请求方式
      const notBtnAnswer = !btnAnswer;
      questionChat(form)
        .then((res) => {
          handleChangeSearch();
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
            if (state.repeatTime >= 3) {
              state.chatData.push({
                type: "bot",
                answer: { message: "当前在线体验流量受限，请稍后再试" },
              });
              state.btnDisabled = false;
              state.repeatTime = 0;
              return;
            }
            submit(val, false);
          }
        })
        .catch(() => {
          clearTiper();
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

    watch(
      () => state.chatData.length,
      (newVal, oldVal) => {
        scrollToBottom();
      },
      { deep: true }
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
    //防止输入时频繁访问借口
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
        console.log("?", state.sse.close);
        state.sse.close();
        disConnectSSE(state.clientId);
      }
    };
    const createSSE = () => {
      if (window.EventSource) {
        closeSSE();
        state.sse = new EventSource(
          process.env.VUE_APP_APIHOST + `/sse/connect/${state.clientId}?token=${getToken()}`
        );
        state.sse.onopen = (evt) => {
          state.reConnectCount = 10;
          console.log("connect success", evt);
        };
        state.sse.onmessage = (evt) => {
          console.log("onmessage");
          const data = JSON.parse(evt.data);
          //结束标识符
          if (data.code == 0) {
            //增量推送
            state.chatData[state.chatData.length - 1].answer["id"] =
              state.dataId;
            // state.chatData[state.chatData.length - 1].answer.message = state.rawAnswer;
            state.chatData[state.chatData.length - 1].answer["diagram"] =
              state.storageWsData["diagram"];
            state.chatData[state.chatData.length - 1].answer["quote"] =
              state.storageWsData["quote"];
            state.chatData[state.chatData.length - 1].answer[
              "recommend_questions"
            ] = state.storageWsData["recommend_questions"];
            console.log("state.chatData:", state.chatData);
            /*
            if (state.streamType == 1) {
              state.chatData[state.chatData.length - 1].answer.message =
                state.rawAnswer;
            } else if (state.streamType == 2) {
              //aoc全量的特定展示顺序
              state.chatData[state.chatData.length - 1].answer["quote"] =
                state.storageWsData["quote"];
            }
            */
            scrollToBottom();
            return;
          }
          //开始标识符
          if (data.code == 1) {
            //清除等待提示
            clearTiper();
            state.rawAnswer = "";
            state.btnDisabled = false;
            // if (state.currentModelData.modelType == 2) {
            // state.chatData.push({ type: "bot", answer: { message: "" } });
            // } else {
            state.chatData.push({ type: "bot", answer: { message: "" } });
            // state.chatData.push({ type: "bot", answer: {} });
            // }
            return;
          }
          state.storageWsData = data;
          for (let key in data) {
            //quote在流更新完全之后再展示
            if (
              key === "quote" ||
              key === "diagram" ||
              key === "recommend_questions" ||
              key === "message"
            ) {
              continue;
            } else {
              state.chatData[state.chatData.length - 1].answer[key] = data[key];
            }
          }
          // 每次输出时 自动滚动到最底部
          scrollToBottom();
        };
        state.sse.onerror = (e) => {
          console.log("connect close", e);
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
        console.log("你的浏览器不支持sse推流");
      }
    };
    //设置等待回答时的提示语以及按钮状态
    const setTiper = () => {
      clearTiper();
      state.btnDisabled = true;
      state.chatData.push({
        type: "bot",
        answer: { message: state.waittingText[0] },
      });
      state.waittingTimer = setInterval(() => {
        let len = state.waittingText.length;
        state.chatData[state.chatData.length - 1].answer.message =
          state.waittingText[state.waittingIndex];
        state.waittingIndex = (state.waittingIndex + 1) % len;
      }, 300);
    };
    //清除等待回答时的提示语以及按钮状态
    const clearTiper = () => {
      state.waittingIndex = 1;
      state.btnDisabled = false;
      if (state.waittingTimer) {
        clearInterval(state.waittingTimer);
        state.waittingTimer = null;
        state.chatData.pop();
      }
    };

    //获取历史记录
    const historyInput = ref("");
    const dayArr = ref([]);
    const weekArr = ref([]);
    const totalArr = ref([]);
    const getHistoryPageQuery = (type) => {
      let startTime = "";
      let endTime = "";
      if (type === "today") {
        startTime = dayjs().startOf("day").format("YYYY-MM-DD HH:mm:ss");
        endTime = dayjs().endOf("day").format("YYYY-MM-DD HH:mm:ss");
      } else if (type === "pastWeek") {
        startTime = dayjs()
          .startOf("day")
          .subtract(6, "day")
          .format("YYYY-MM-DD HH:mm:ss");
        endTime = dayjs().endOf("day").format("YYYY-MM-DD HH:mm:ss");
      }
      const params = {
        modelId: state.currentModelData.id,
        userId: localStorage.getItem("userId"),
        chatNo: "",
        question: historyInput.value,
        feedbackResult: "",
        startTime: startTime,
        endTime: endTime,
        pageSize: -1,
        pageNo: 1,
        first: true,
      };
      historyPageQuery(params).then((res) => {
        if (type === "today") {
          dayArr.value = res.records;
        } else if (type === "pastWeek") {
          weekArr.value = res.records;
        } else {
          totalArr.value = res.records;
        }
      });
    };

    // 搜索历史记录
    const handleChangeSearch = () => {
      getHistoryPageQuery("today");
      getHistoryPageQuery("pastWeek");
      getHistoryPageQuery(); //全部
    };
    //删除历史记录
    const handleDeleteRecordId = (type, id) => {
      ElMessageBox.confirm("确定删除历史对话吗", "提示").then(() => {
        deleteRecordId(id).then((res) => {
          if (res.code === 200) {
            ElMessage.success("删除成功");
            if (type === "today") {
              getHistoryPageQuery("today");
            } else if (type === "pastWeek") {
              getHistoryPageQuery("pastWeek");
            } else {
              getHistoryPageQuery(); //全部
            }
          } else {
            ElMessage.error("删除失败");
          }
        });
      });
    };

    //查看历史对话项
    const getHistoryDetailChatNo = (chatNo) => {
      if (chatNo) {
        state.chatData = [];
        historyDetailChatNo(chatNo).then((res) => {
          if (res.code === 200) {
            res.data.forEach((item) => {
              state.chatData.push({
                type: "user",
                answer: item.question.replace("\n", ""),
              });
              if (item.answer) {
                state.chatData.push({
                  type: "bot",
                  answer: {
                    ...JSON.parse(item.answer),
                    id: item.id,
                    feedbackResult: item.feedbackResult,
                  },
                });
              } else {
                state.chatData.push({
                  type: "bot",
                  answer:
                    "抱歉，我没能理解您的意思，详细信息请致电人工客服！祝生活愉快！",
                });
              }
            });
          }
        });
      }
    };

    onMounted(() => {
      getHistoryPageQuery("today");
      getHistoryPageQuery("pastWeek");
      getHistoryPageQuery(); //全部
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
      historyInput,
      activeName,
      dayArr,
      weekArr,
      totalArr,
      curDay,
      curWeeK,
      curTotal,
      handleClick,
      handleMouseOver,
      handleMouseOut,
      submit,
      checkPdf,
      feedback,
      ...toRefs(state),
      handleDeleteRecordId,
      handleChangeSearch,
      getHistoryDetailChatNo,
      questionAssociative,
      debounce,
      goChat,
      handleType,
      addChat,
    };
  },
};
</script>
<style lang="scss" scoped>
.fx {
  display: flex;
}
.demo-index {
  height: 100%;
  padding: 10px 20px;
  background-color: #f2f1f7;
}
.el-main {
  color: #333;
  display: flex;
  flex-direction: column;
}
.title {
  align-items: center;
  .title-img {
    background-image: url("@/assets/images/title.png");
    width: 250px;
    height: 60px;
    background-size: cover;
  }
  .icon-plus {
    margin-left: 14px;
    color: #2f79fc;
  }
}
.main-con {
  flex: 1;
  overflow: auto;
  margin-bottom: 40px;
}
.tips-part {
  margin-left: 40px;
  margin-top: 20px;
  .icon-img {
    background-image: url("@/assets/images/tips-icon.png");
    width: 40px;
    height: 40px;
    background-size: cover;
  }
  .main {
    margin-left: 16px;
    width: 650px;
    border-radius: 8px;
    background-color: #fff;
    box-shadow: 0 0 10px 2px rgba(128, 128, 128, 0.5);
    padding: 20px;
    .font {
      width: 480px;
      margin-top: 20px;
      justify-content: space-between;
      color: #3481ff;
    }
    .question {
      justify-content: space-between;
      flex-wrap: wrap;
      li {
        margin-top: 15px;
        margin-left: 10px;
        width: 200px;
        cursor: pointer;
      }
    }
  }
}
.ask-part {
  position: fixed;
  bottom: 10px;
  margin-left: 95px;
  .ask-input-con {
    padding: 10px;
    background-color: white;
    // border: 1px solid #dcdfe6;
    border-radius: 8px;
  }
  .microphone-img {
    background-image: url("@/assets/images/microphone.png");
    width: 40px;
    height: 40px;
    background-size: cover;
  }
  .ask-input {
    margin-left: 10px;
    .arrow-img {
      background-image: url("@/assets/images/arrow.png");
      width: 40px;
      height: 20px;
      background-size: contain;
      background-repeat: no-repeat;
    }
  }
}
.el-aside {
  display: flex;
  flex-direction: column;
  border: 1px solid #1a60fe;
  padding: 20px;
}
.title2-img {
  margin-left: 12px;
  background-image: url("@/assets/images/title2.png");
  width: 240px;
  height: 60px;
  background-size: contain;
  background-repeat: no-repeat;
}
:deep(.el-tabs) {
  flex: 1;
  .el-tabs__content {
    height: calc(100% - 32px);
  }
  .el-tab-pane {
    height: 100%;
  }
}
.history-parts {
  overflow-y: auto;
  height: calc(100% - 32px);
}
.history {
  p {
    position: relative;
    padding: 4px 0;
    cursor: pointer;
    display: flex;
    &.active {
      border: 1px solid #ccb9da;
      padding-left: 4px;
      border-radius: 4px;
    }
    .font-over {
      flex: 1;
    }
    .icons {
      color: #cfcdd8;
      margin-left: 10px;
      .delete {
        margin-left: 4px;
      }
    }
  }
  .grey {
    padding: 6px 0;
    color: #ccc;
  }
}

.ask-answer-part {
  flex-direction: column;
  .ask {
    margin-bottom: 20px;
    .main {
      background-color: #eec;
    }
  }
  .answer {
    display: flex;
  }
}

.aks-part-pos {
  position: relative;
}

.user,
.bot {
  margin-bottom: 20px;
  display: flex;
  .avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    margin-right: 15px;
  }
  .avatar-user {
    background: url("@/assets/img/wangdaomodel/grgchat-user.png");
    background-size: cover;
  }
  img {
    width: 100%;
    height: 100%;
    border-radius: 50%;
  }
  .chat-con {
    overflow-wrap: break-word;
    color: rgba(56, 77, 107, 1);
    font-size: 15px;
    font-family: PingFangSC-Regular;
    text-align: justify;
    line-height: 21px;
    white-space: pre-wrap;
    max-width: 765px;
    padding: 10px 16px;
    background-color: #fff;
    border-radius: 10px 10px 10px 10px;
    .blackBg {
      background-color: #000;
      color: #fff;
      padding: 10px;
    }
    img {
      width: 15px;
      height: 15px;
    }
    .address {
      height: 30px;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
      font-size: 15px;
      font-family: PingFangSC-Regular, PingFang SC;
      font-weight: 400;
      color: #999999;
    }
  }
}

.popover {
  box-sizing: border-box;
  padding: 16px 12px;
  padding-right: 4px;
  width: 350px;
  height: 142px;
  background-color: white;
  position: absolute;
  top: -150px; //  (高度+10px)的负数
  .associative {
    color: rgba(0, 0, 0, 0.85);
    font-size: 15px;
    padding-left: 4px;
    line-height: 22px;
    cursor: pointer;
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
.type-btn {
  button {
    padding: 10px;
    margin: 5px;
    border: 1px solid #999;
    cursor: pointer;
  }

  button.active {
    background-color: #007bff;
    color: white;
  }
}
</style>
