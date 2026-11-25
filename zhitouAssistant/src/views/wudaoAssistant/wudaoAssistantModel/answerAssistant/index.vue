<template>
  <modelChat @goBack="back">
    <div class="answer-assistant chat-card-box" ref="chatBoxRef">
      <div :class="{ 'chat-window': true, 'home-page-chat': isHomePage }" id="chat-window">
        <div class="left">
          <slot name="contentChat">
            <ul class="chat-list">
              <li class="chat-item" v-for="(item, index) in chatData" :key="index">
                <!-- 机器人回答框 -->
                <div class="bot" v-if="item.type == 'bot'">
                  <div class="avatar">
                    <img v-if="currentModelData.iconUrl" :src="currentModelData.iconUrl" alt="机器人图标">
                    <img v-else src="@/assets/img/aiWudaoAssistant/aiLogo.png" alt="机器人图标" />
                  </div>
                  <div>
                    <div class="chat-con">
                      <div class="chat-content">
                        <!-- 思考内容 -->
                        <think v-if="item?.answer?.thinkingMessage" :thinkStatus="item?.answer?.thinkStatus"
                          :message="item.answer.thinkingMessage" :thinkTime="item?.answer?.thinkTime"></think>
                        <!-- 通用大模型 -->
                        <GeneralModel :chatItem="item.answer" :articleInfoList="item.articleInfoList"></GeneralModel>
                      </div>
                    </div>
                    <!-- 反馈评价 -->
                    <div class="feedback-box" v-if="item.messageId">
                      <!-- 点赞 -->
                      <span :class="{ 'is-disabled': item.commentType === 2, 'not-allowed':item.commentType }"
                        @click="clickGoodFeedback(item)">
                        <img v-if="item.commentType === 1" src="@/assets/img/aiWudaoAssistant/feedback-light.png" />
                        <img v-else src="@/assets/img/aiWudaoAssistant/feedback-icon.svg" />
                      </span>
                      <!-- 点踩 -->
                      <el-popover :ref="(el) => setPopoverRef(el, index)" popper-class="feedback-popover" title="意见反馈"
                        placement="top-end" :width="230" trigger="click" :disabled="Boolean(item.commentType)">
                        <template #reference>
                          <span
                            :class="{ 'bad-feedback': true, 'is-disabled': item.commentType === 1, 'not-allowed': item.commentType }"
                            @click.stop="clickBadFeedback(item,index)">
                            <img v-if="item.commentType === 2" src="@/assets/img/aiWudaoAssistant/feedback-light.png" />
                            <img v-else src="@/assets/img/aiWudaoAssistant/feedback-icon.svg" />
                          </span>
                        </template>
                        <!-- 关闭按钮 -->
                        <el-icon class="close-icon" @click.stop="closePop(index)">
                          <CloseBold />
                        </el-icon>
                        <!-- 内容区域 -->
                        <div class="popover-content" @click.stop>
                          <div class="row">
                            <span>准确度评分</span>
                            <el-rate v-model="feedbackForm.score" />
                          </div>
                          <div class="row" v-for="(row, rowIndex) in chunkedLabels" :key="rowIndex">
                            <span :class="{ 'span-btn': true, 'selected-span-btn': feedbackForm.label == label.id }"
                              v-for="label in row" :key="label.id" @click.stop="selectLabelItem(label.id)">
                              {{ label.name }}
                            </span>
                          </div>
                          <div class="row">
                            <el-input v-model="feedbackForm.feedback" :autosize="{ minRows: 3, maxRows: 3 }"
                              type="textarea" placeholder="请输入其他反馈" />
                          </div>
                          <div class="row-center">
                            <el-button size="small" type="primary" @click.stop="submitFeedback(item)">提交</el-button>
                          </div>
                        </div>
                      </el-popover>
                    </div>
                    <!-- 猜你想问 -->
                    <recommendQuestions v-show="index === chatData.length - 1" :chatItem="item.answer"
                      :questionCallback="clickRecommendQuestionBtn"></recommendQuestions>
                  </div>
                </div>
                <!-- 用户提问 -->
                <div class="user" v-else-if="item.type == 'user'">
                  <!-- 用户图标 -->
                  <div class="avatar avatar-user"></div>
                  <div>
                    <div class="chat-con" v-if="!isShowInputStatus(index)">
                      <div class="send-content">
                        <template v-if="item.answer?.fileInfo?.length > 0">
                            <div class="g-flex flex-wrap-wrap">
                                <g-file-info :file="item" v-for="(item, index) in item.answer?.fileInfo" :key="String(index)"></g-file-info>
                            </div>
                        </template>
                        <span>{{ item.answer.message }}</span>
                      </div>
                    </div>
                    <!-- 按钮 -->
                    <!-- <btnList v-if="!isShowInputStatus(index)">
                    <template #button>
                      <questionBtnList @copy="copyHandler(item.answer.message)" @edit="editAsk(index)"
                        @reWrite="reWrite(item, index)">
                      </questionBtnList>
                    </template>
</btnList> -->
                  </div>
                  <!-- 编辑提问文本 -->
                  <div class="w-full" v-if="isShowInputStatus(index)">
                    <el-input v-model="item.editAsk" :autosize="{ minRows: 4 }" type="textarea" placeholder="请输入" />
                    <div class="g-text-right g-m-t-12 cursor-pointer">
                      <el-button size="small" @click="cancelEditAsk(index)">取消</el-button>
                      <el-button size="small" type="primary" @click="editAskSubmit(index, item)">确认</el-button>
                    </div>
                  </div>
                </div>
              </li>
            </ul>
          </slot>
          <!-- 底部对话输入框 -->
          <footer class="footer-box">
            <div class="tab" :class="{ 'not-allowed': state.isChatting }">
              <span :class="{ 'active-btn': modelType == 1 }" @click="changeModel(1)">
                <img v-if="modelType == 1" class="icon-logo" src="@/assets/img/aiWudaoAssistant/lightDeepseekLogo.png"
                  alt="">
                <img v-else class="icon-logo" src="@/assets/img/aiWudaoAssistant/deepseekLogo.png" alt="">
                DeepSeek-R1(满血版)
              </span>
              <span :class="{ 'active-btn': modelType == 2 }" @click="changeModel(2)">
                <img v-if="modelType == 2" class="icon-logo" src="@/assets/img/aiWudaoAssistant/lightAnswerLogo.png"
                  alt="">
                <img v-else class="icon-logo" src="@/assets/img/aiWudaoAssistant/answerLogo.png" alt="">
                智投问答助手
              </span>
            </div>
            <div class="chat-footer">
              <div class="ask-box">
                <g-analysis-files class="g-m-l-10 g-p-t-8" :action="page.analysisUrl" :baseFormData="getAnalysisFormData" showFileCard accept=".doc, .docx" v-model:isUploading="page.isUploadingFile" v-model:data="page.fileList"  v-if="page.fileList?.length > 0"></g-analysis-files>
                <el-input class="input-textarea" type="textarea" :rows="6" resize="none" v-model="inputText" placeholder="请输入您想了解的内容" @keyup="handleKeyup"></el-input>

                <!-- 提交按钮 -->
                <div class="submitBtn rowFlexBetween g-flex-row-right">
                  
                  <el-tooltip effect="dark" content="最多50个，每个100M，支持上传文档、图片" placement="top" v-if="isWudaoAssistantPage && getShowExpandBtn.includes('fileUpload')">
                    <g-btn-upload class="g-m-r-8 upload-btn-box" :showFileList="false" :auto-upload="false" :limit="50" :sizeLimitMB="100" multiple acceptType=".doc, .docx, .pdf, .xls, .xlsx, .txt, .md, .jpg, .jpeg, .png" @fileChange="fileUploadChange">
                      <template #main>
                        <el-button class="upload-btn" circle size="large">
                          <img class="icon-14" src="@/assets/img/chat/paperclip.svg" alt="">
                        </el-button>
                      </template>
                    </g-btn-upload>
                  </el-tooltip>

                  <div class="g-flex">
                    <!-- 等待和聊天时展示 显示暂停按钮 -->
                    <img v-if="isWaitingAnswer || isChatting" :class="{ 'icon-style': true, 'cursor-pointer': true }"
                      src="@/assets/img/aiWudaoAssistant/icon-stop.png" alt="" @click="closeAnswer()">
                    <!-- 其他情况展示 -->
                    <img :class="{ 'icon-style': true, 'cursor-pointer': true, 'icon-disable': !isSendable }"
                      src="@/assets/img/aiWudaoAssistant/icon-send.png" alt="" @click="handleSubmit()" v-else>
                  </div>
                </div>
              </div>

              <div class="ai-desc">内容由AI生成，仅供参考</div>
            </div>
          </footer>
        </div>
      </div>
    </div>
  </modelChat>

</template>

<script>
import think from '@/views/wudaoAssistant/wudaoAssistantModel/component/think.vue'
import modelChat from '@/views/wudaoAssistant/wudaoAssistantModel/component/modelChat.vue'
import recommendQuestions from '@/views/wudaoAssistant/wudaoAssistantModel/component/recommendQuestions.vue'
import { toRefs, ref, reactive, onMounted, watchEffect, watch, nextTick, onBeforeUnmount, computed, isReactive, onUpdated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from "element-plus";
import GeneralModel from '@/views/wudaoAssistant/wudaoAssistantModel/component/generalModel.vue';
import { wudaoChatStop, wudaoChatDetail, wudaoGetRecommendQuestion, wudaoAddComment, wudaoGetDefaultConfig, wdConfigDefault } from '../service/api'
import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sseCopy';
import EventBus from '@/utils/eventBus';
import store from '@/store'
import { toDefaultAiAssistant, updateDefaultInputText } from '@/utils/auth'
import { getDefaultDatabase } from '@/views/system/chat/service/api'
export default {
  props: {
    inputAreaSubmitCb: {
      type: Function,
    },
    isHomePage: {
      type: Boolean,
      default: false
    }
  },
  components: {
    modelChat,
    GeneralModel,
    think,
    recommendQuestions,
  },
  setup(prop, { emit }) {
    const botIconUrl = ref('')
    const route = useRoute()
    const router = useRouter()
    const chatBoxRef = ref()
    const popovers = ref([])
    const feedbackForm = reactive({
      feedback: "",
      label: 0,
      score: 0
    })
    const labelList = reactive([
      { name: '答非所问', id: 1 },
      { name: '没有帮助', id: 2 },
      { name: '不够全面', id: 3 },
      { name: '逻辑问题', id: 4 },
    ])
    const state = reactive({
      isAnswerStart: false, // 接口返回数据中 开始出现正文信息（过滤思考中信息） 
      loading: false, // 发送或暂停按钮 操作中
      isWaitingAnswer: false, // 思考中状态（已发送消息，但接口未返回数据）
      isChatting: false, // 正在聊天中
      currentChatNo: '', // 当前会话号
      messageId: '', // 每条消息的Id
      taskId: '', // 对话消息Id
      chatData: [],  // 聊天信息
      inputText: '', // 用户输入文字
      isUserNearBottom: true, // 已滑动到底部
      lastScrollTop: 0,
      isUserScroll: false, // 用户手动滑动
      currentModelData: {}, // 当前模型数据，后续可拓展模型
      page: {
        // 编辑中的对话下标
        activeUserIndex: -1,
        activeBotIndex: -1,
        showInputIndexs: [], // 展示输入框的下标

        // 上传文件
        isUploadingFile: false, // 是否正在上传文件
        fileList: [], // 文件列表
        analysisUrl: '/app/wd/chat/fileUpload',
      },
    })
    const chunkedLabels = computed(() => {
      const chunkSize = 2;
      return Array.from(
        { length: Math.ceil(labelList.length / chunkSize) },
        (_, i) => labelList.slice(i * chunkSize, i * chunkSize + chunkSize)
      );
    });
    const modelType = computed(() => {
      return store.getters.chatModelType
    })
    // 获取登陆人id
    const userId = computed(() => {
      return localStorage.getItem("userId")
    })
    // 获取欢迎语
    const getWelcome = computed(() => {
      return state.currentModelData.welcome
    })
    // 用户提问文本的修改状态
    const isShowInputStatus = computed(() => {
      return (index) => {
        return state.page.showInputIndexs.includes(index)
      }
    })
    const getAnalysisFormData = computed(() => {
      return {
        configId: state.currentModelData.id,
      }
    })

    // 是否展示扩展按钮
    const getShowExpandBtn = computed(() => {
      // let btns = []
      // let deepThinkFlag
      // let webSearchFlag
      // let fileTransferFlag
      
      // deepThinkFlag = state.currentModelData?.deepThinkFlag
      // webSearchFlag = state.currentModelData?.webSearchFlag
      // fileTransferFlag = state.currentModelData?.fileTransferFlag

      // if (deepThinkFlag) {
      //     btns.push('deepThinking')
      // }
      // if (webSearchFlag) {
      //     btns.push('onlineSearch')
      // }
      // if (fileTransferFlag) {
      //     btns.push('fileUpload')
      // }
      // if (isSingleModelTalk) {
      //     btns.push('model')
      // }

      // return btns
      return ['fileUpload']
    })
    const isWudaoAssistantPage = computed(() => {
      const isInPage = route.fullPath.includes('/aiAssistant/answerAssistant')
      return isInPage
    })
    
    watch(
      () => [state.isWaitingAnswer, state.isChatting],
      ([newIsWaitingAnswer, newIsChatting]) => {
        // 是否在回复中 ai回复中 不可新建对话 不可切换历史记录
        const isHandleTalk = newIsWaitingAnswer || newIsChatting
        store.commit('assistant/setVuexIsHandleTalk', isHandleTalk)
      },
      { immediate: true } // 立即执行一次以初始化
    )
    // 存在解析失败的文件
    const isExistFailFile = computed(() => {
      return state.page.fileList?.some((item) => ['fail'].includes(item.status))
    })
    // 是否可以发送
    const isSendable = computed(() => {
      const isEmptyVal = state.inputText?.trim() == '' || state.inputText?.replace(/\s/g, '')?.trim() == '' // 输入为空
      if (state.isWaitingAnswer || state.isChatting || isEmptyVal || state.page.isUploadingFile || isExistFailFile.value) {
        return false
      }
      return true
    })
    // 路径变更时，重新刷新页面
    watch(() => route.fullPath, (value) => {
      if (value == '/aiAssistant/answerAssistant' || value.includes('/aiAssistant/answerAssistant?')) {
        store.commit('assistant/setChatModelType', 2)
      }
      if (!prop.isHomePage) {
        nextTick(() => {
          debounce(createPage(), 500)
        })
      }

    }, { deep: true, immediate: true })
    watch(() => state.isUserNearBottom, (newVal, oldVal) => {
      if (newVal) {
        state.isUserScroll = false
        scrollToBottom()
      } else {
        state.isUserScroll = true
        smartScroll()
      }
    }, { deep: true })
    // 动态设置ref
    const setPopoverRef = (el, index) => {
      if (el) popovers.value[index] = el;
    };

    const closePop = (index)=>{
      popovers.value[index].hide()
    }
    const submitFeedback = (item) => {
      addCommend(2,item)
    }
    const selectLabelItem = (labelId)=>{
      if (feedbackForm.label === labelId){
        feedbackForm.label = 0
        return
      }
      feedbackForm.label = labelId
    }
    const clickGoodFeedback = (item) => {
      if (!item) { // 确保 item 有效
        return; // 提前返回或处理错误
      }
      if (item.commentType==null) {
        addCommend(1, item)
      }
    };
    const clickBadFeedback = (item) => {
      if (!item) { // 确保 item 有效
        return; // 提前返回或处理错误
      }
      if (item.commentType == null) {
        clearFeedbackList()
      }
    }
    const addCommend = (type, item) => {
      let params = {
        commentType: type,
        messageId: item.messageId,
        conversationId: state.currentChatNo,
        configId: JSON.parse(localStorage.getItem('defaultConfigInfo')).id,
        userId: userId.value,
        feedback: type === 1 ? null : feedbackForm.feedback,
        label: type === 1 ? null : feedbackForm.label,
        score: type === 1 ? null : feedbackForm.score,
      }
      wudaoAddComment(params).then(res => {
        if (res && res.code === 200) {
          if (type === 1) {
            ElMessage.success('感谢您的评论')
            item.commentType = 1
          } else {
            ElMessage.success('感谢您的评论')
            clearFeedbackList()
            item.commentType = 2
          }
        } else {
          ElMessage.error('评论失败！')
        }
      }).catch(err => {
        ElMessage.error('评论失败！')
      })
    }
    const clearFeedbackList = ()=>{
      feedbackForm.feedback = '',
      feedbackForm.label = 0
      feedbackForm.score = 0
    }
    // 点击【猜你想问】问题
    const clickRecommendQuestionBtn = (question) => {
      state.inputText = question
      submit(question)
    }
    const interceptSubmit = (text) => {
      if (prop.inputAreaSubmitCb) {
        prop.inputAreaSubmitCb(text, modelType.value)
        return false
      }
      else {
        return true
      }
    }
    // 选择对话模型
    const changeModel = (type) => {
      if (state.isChatting) return
      store.commit('assistant/setChatModelType', type)
    }
    const createdNewChat = async () => {
      if (router.currentRoute.value.fullPath == '/aiAssistant/index') {
        localStorage.setItem('chatQueryAssistant', JSON.stringify({}))
        EventBus.emit('addChat', true)
      }
      router.push({ name: 'answerAssistant' });
    }
    // 手动点击发送按钮
    const handleSubmit = () => {
      if (!isSendable.value) return
      const isSubmittable = interceptSubmit(state.inputText)
      if (!isSubmittable) {
        return
      }
      submit(state.inputText)
    }
    const closeAnswer = () => {
      // 等待ai回复时(ai思考中) 此时点击暂停按钮，前端中断axios请求
      if (state.isWaitingAnswer) {
        state.sse.abort(true, state.chatData)
        state.isWaitingAnswer = false
        state.isChatting = false
        clearTiper(state.chatData)
        state.chatData[state.chatData.length - 1].answer.message = '已中断内容'
        state.chatData[state.chatData.length - 1].answer.thinkStatus = 'thinked'
        return
      }
      if (state.loading) {
        return
      }
      state.loading = true
      let params = {
        conversationId: state.currentChatNo,
        taskId: state.taskId,
        userId: userId.value,
        configId: JSON.parse(localStorage.getItem('defaultConfigInfo')).id
      }
      wudaoChatStop(params).then((res) => {
        clearTiper(state.chatData)
        if (!state.isAnswerStart) {
          state.chatData[state.chatData.length - 1].answer.message = '已中断内容'
        }
        ElMessage.info('已中断内容')
      }).finally(() => {
        state.chatData[state.chatData.length - 1].answer.thinkStatus = 'thinked'
        state.isAnswerStart = false
        state.isWaitingAnswer = false
        state.isChatting = false
        state.loading = false
      })
    }
    // 底部文本对话输入框——监听键盘按下
    const handleKeyup = (e) => {
      // 不可发送时，不执行
      if (!isSendable.value) {
        return
      }
      // 按下Enter时，不同时按下shift，才触发发送
      const onlyEnter = e.key === 'Enter' && !e.shiftKey
      if (onlyEnter) {
        const isSubmittable = interceptSubmit(state.inputText)
        if (!isSubmittable) {
          return
        }


        submit(state.inputText)
      }
    }
    // 首页点击对话输入框 ——进入默认助手deepseek
    const inputAreaClick = () => {
      // 执行回调函数
      emit('inputAreaClickCb', state.inputText)
    }
    // 点击头部返回按钮 有对话内容时生成历史记录
    const back = () => {
      if (state.chatData.length >= 2) {
        EventBus.emit('getHistory')
      }
      router.push({ path: '/aiAssistant/index' });
    }
    // 取消文本编辑
    const cancelEditAsk = (editIndex) => {
      cleanEditAsk(editIndex)
    }
    // 隐藏历史对话编辑框
    const cleanEditAsk = (index) => {
      const arrIndex = state.page.showInputIndexs.findIndex(item => item == index)
      if (arrIndex != -1) {
        state.page.showInputIndexs.splice(arrIndex, 1)
      }
    }
    // 编辑历史提问文本
    const editAskSubmit = (editIndex, row) => {
      // 禁用时禁止发送
      if (state.isWaitingAnswer || state.isChatting) {
        ElMessage.warning('正在返回答案中')
        return
      }

      // const fileIds = row?.answer?.fileInfo?.map(item => item.id)
      cleanEditAsk(editIndex)
      const text = row.editAsk
      const customParams = {
        userIndex: editIndex,
        botIndex: editIndex + 1,
        id: row.id,
        // fileIds,
      }

      state.chatData[customParams.userIndex].answer.message = text
      submit(text, true, 'question', customParams)
    }
    // 提问问题
    const submit = async (val, control = "true", type = "question", params) => {
      let currentModelType = store.getters.chatModelType
      // 选中 deepSeek-R1 模式时，提交问题去往deepSeek-R1界面
      if (currentModelType == 1) {
        updateDefaultInputText(val)
        nextTick(() => {
          toDefaultAiAssistant()
        })
        return
      }
      //提问时isUserScroll 为false,不是用户操作滚动
      state.isUserScroll = false
      if (!isSendable.value) return
      val = val?.trim() || ''
      const data = {
        type: 'user',
        answer: {
          message: val,
          fileInfo: null,
        },
      }

      // 如果有文件信息，则添加文件
      if (state.page.fileList?.length > 0) {
        const fileInfo = state.page.fileList?.filter(item => item.status === 'success')?.map(file => {
          return {
            ...file,
          }
        })
        data.answer.fileInfo = fileInfo
      }
      state.chatData.push(data)
      state.inputText = ''
      state.chatData.push({ type: 'bot', answer: { message: '', thinkingMessage: '', thinkStatus: '', articleInfoList: '' } })

      setTiper(state.chatData)
      // 提问前先滚动到底部
      scrollToBottom()
      // 流式接口请求
      streamChat(val, params)

      nextTick(() => {
        state.page.fileList = []
      })
    }
    // 流式接口请求
    const streamChat = (question, params) => {
      // 文件
      const files = state.page.fileList?.filter(item => item.status === 'success')?.map(item => {
        const data = {
          fileId: item.data.fileId,
          fileName: item.data.fileName,
          fileUrl: item.data.fileUrl,
        }
        return data
      })
      console.log(files)

      // 数据
      let data = {
        conversationId: state.currentChatNo || '',
        query: question,
        userId: userId.value,
        configId: JSON.parse(localStorage.getItem('defaultConfigInfo')).id,
        files,
      }
      let param = {
        url: '/api/app/wd/chat/sendMsg',
        method: 'post',
        body: data
      }
      state.isWaitingAnswer = true
      state.sse = new sseService(param, processData, openCallback, closeCallback, params)
      state.sse.send()
    }
    const openCallback = (response) => {
      if (response.status != 200) {
        //接口报错 清除提示语
        setErrorMessage(state.chatData, '网络繁忙，请稍后重试')
        state.chatData[state.chatData.length - 1].answer.message = '网络繁忙，请稍后重试'
        state.isWaitingAnswer = false
        state.isChatting = false
      }
    }
    const closeCallback = async() => {
      await queryRecommendQuestion()
      state.isChatting = false
      state.btnDisabled = false
      state.isAnswerStart = false
      clearTiper(state.chatData)
      let botIndex = state.chatData.length - 1
      // 处理流结束后，接口answer值为null的情况，抛出提示语'网络繁忙，请稍后重试'
      if (!state.chatData[botIndex].answer.message){
        state.chatData[botIndex].answer.message = '网络繁忙，请稍后重试'
      }
    }
    // 处理流式输出 返回数据
    const processData = async (evt, customParams) => {
      if (!evt.data) {
        return
      }
      // 数据开始返回 思考结束isWaitingAnswer为false
      state.isWaitingAnswer = false
      state.isChatting = true
      const botIndex = customParams?.botIndex || state.chatData.length - 1
      const userIndex = botIndex - 1

      state.page.activeUserIndex = userIndex
      state.page.activeBotIndex = botIndex

      let data = null
      try {
        data = JSON.parse(evt.data)
      } catch (error) {
        state.isChatting = false
        return
      }
      if (data.code == 500) {
        clearTiper(state.chatData)
        state.chatData[botIndex].answer.message = '网络繁忙，请稍后重试'
        state.isChatting = false
        return
      }
      //开始标识符
      if (data.code == 1) {
        state.currentChatNo = data.data.conversation_id
        state.messageId = data.data.message_id
        state.isChatting = true
        state.chatData[userIndex].id = data.data.message_id
        return
      }
      //结束标识符
      if (data.code == 0) {
        state.currentChatNo = data.data.conversation_id
        state.messageId = data.data.message_id
        //增量推送
        state.chatData[botIndex].answer['id'] = state.messageId
        state.taskId = data.data?.task_id
        if (data.data?.reasoningContent || data.data?.reasoning_content) {
          clearTiper(state.chatData)
          state.chatData[botIndex].answer.thinkStatus = 'thinking'
          state.chatData[botIndex].answer.thinkingMessage = data.data?.reasoningContent || data.data?.reasoning_content
        }
        // 去除ai回答文本 头部的多个 \n换行符
        let answerData = JSON.parse(JSON.stringify(data.data?.answer || '')).replace(/^\n+/g, '')
        if (answerData) {
          //清除等待提示 防止整个过程只有两个包 （开始标识符，结束标识符）
          clearTiper(state.chatData)
          state.isAnswerStart = true
          state.chatData[botIndex].messageId = state.messageId
          state.chatData[botIndex].answer.thinkStatus = 'thinked'
          state.chatData[botIndex].answer.message = answerData || state.chatData[botIndex].answer.message
        }
        state.chatData[botIndex].articleInfoList = data.data.metadata?.retriever_resources
        await nextTick()
        scrollWebPage()
        return
      }
      scrollWebPage()
    }
    const fileUploadChange = (file, fileList) => {
      state.page.fileList.push(file)
    }
    const scrollWebPage = () => {
      // 如果是用户手动操作不滚动到底部 输入框输入内容时滚到底部
      if (state.isUserScroll) {
        smartScroll()
      } else {
        scrollToBottom()
      }
    }
    const queryRecommendQuestion = async() => {
      //未生成答复的 或者 缺少消息id的 无法获取【猜你想问】 
      if (!state.messageId) return
      const botIndex = state.chatData.length - 1
      const userIndex = botIndex - 1
      let params = {
        messageId: state.messageId,
        question: state.chatData[userIndex].answer.message,
        configId: JSON.parse(localStorage.getItem('defaultConfigInfo')).id,
        conversationId: state.currentChatNo || '',
        userId: userId.value
      }

      if (!params.conversationId) { return }

      await wudaoGetRecommendQuestion(params).then(res => {
        if (res.code === 200) {
          state.chatData[botIndex].answer.recommendQuestions = res.data
          scrollWebPage()
        }
      }).catch((err => {
        console.error('获取猜你想问失败！', err.msg)
      }))
    }
    // 新建对话
    const addChat = async (control = false) => {
      if (state.isWaitingAnswer || state.isChatting) {
        ElMessage.warning('正在返回答案中')
        return
      }
      //对于未进行对话的新建对话 不会再次创建对话
      if (state.chatData.length == 1) {
        await ElMessage.closeAll() // 使用异步可以避免提示消息一直往下生成
        ElMessage.success('您已在新建对话中')
        return
      }
      state.inputText = ''
      state.chatData = []
      state.page.fileList = []
      state.currentChatNo = ''
      // 新建对话时，出现默认欢迎语
      if (control) {
        state.chatData.push({ type: 'bot', answer: { message: getWelcome } })
      }
    }
    //防止输入时频繁访问借口
    const debounce = (fn, wait = 500) => {
      if (!state.inputText) {
        state.associativeList = [] // 联想问题列表
      }
      clearTimeout(state.timer)
      state.timer = setTimeout(fn, wait)
    }
    // 智能滚动函数
    const smartScroll = () => {
      nextTick(() => {
        const chatWindow = chatBoxRef.value
        if (!chatWindow) return

        // 如果用户在底部附近或内容高度小于容器高度，自动滚动到底部
        if (state.isUserNearBottom || chatWindow.scrollHeight <= chatWindow.clientHeight + 20) {
          chatWindow.scrollTop = chatWindow.scrollHeight
        }
      })
    }
    // 滚动到页面底部
    const scrollToBottom = () => {
      nextTick(() => {
        const element = chatBoxRef.value
        if (element) {
          element.scrollTop = element.scrollHeight
        }
      })
    }
    // 设置页面滚动监听
    const setupScrollListener = () => {
      const chatWindow = chatBoxRef.value
      if (chatWindow) {
        chatWindow.addEventListener('scroll', () => {
          const { scrollTop, scrollHeight, clientHeight } = chatWindow
          // 判断是否接近底部（距离底部0像素以内视为在底部）
          state.isUserNearBottom = (scrollHeight - (scrollTop + clientHeight)) <= 0
          state.lastScrollTop = scrollTop
          if (state.isUserNearBottom) {
            state.isUserScroll = false
          }
        })
      }
    }
    // 初始化
    const init = async () => {
      //获取默认配置
      await getDefaultConfig()
      // 获取数据
      await getData()
    }
    const getDefaultConfig = async() =>{
      // await wudaoGetDefaultConfig().then(res=>{
      await wdConfigDefault().then(res=>{
        state.currentModelData = {
          ...res.data,
          welcome: res.data?.welcomeMsg || '您好，我是问答助手，根据私域或开放域知识库进行问答，支持知识溯源。'
        }
      })
    }
    // 获取数据
    const getData = () => {
      return new Promise((resolve) => {
        // state.currentModelData.welcome = '您好，我是问答助手，根据私域或开放域知识库进行问答，支持知识溯源。'
        const chatQuery = JSON.parse(localStorage.getItem('chatQueryAssistant') || '{}')
        // 首页输入框内带入问题的新建对话
        if (chatQuery && chatQuery.question) {
          state.inputText = chatQuery.question
          localStorage.setItem('chatQueryAssistant', JSON.stringify({}))
          //   自动发送
          nextTick(() => {
            state.chatData.push({ type: 'bot', answer: { message: getWelcome.value } })
            submit(chatQuery.question)
          })
        }
        // 本地缓存localStorage 有记录正在浏览的会话号
        if (chatQuery.chatNo) {
          state.currentChatNo = chatQuery.chatNo
          state.inputText = ''
          state.messageId = ''
          state.chatData = []
          let params = {
            conversationId: chatQuery.chatNo,
            configId: JSON.parse(localStorage.getItem('defaultConfigInfo')).id,
            limit: 100
          }
          //获取会话详情
          wudaoChatDetail(params).then(res => {
            if (res.code === 200 && res.data) {
              state.chatData.push({ type: 'bot', answer: { message: getWelcome } })
              state.messageId = res.data[res.data.length - 1].messageId
              res.data.map(item => {

                if (item.query || (item.files?.length > 0)) {
                  const files = item.files?.map(file => {
                    return {
                      id: file.file_id,
                      name: file.file_name,
                      targetUrl: file.file_url,
                      status: 'success',
                      size: file.size,
                    }
                  })

                  state.chatData.push({ type: 'user', answer: { message: item.query.replace('\n', ''), fileInfo: files }, id: item?.id })
                }
                if (item.answer) {
                  let thinkMsg = ''
                  let answerData = ''
                  if (typeof item.answer === 'string') {
                    // 1. 转义特殊字符（如 \n → \\n）
                    const escapedString = item.answer
                      .replace(/\n/g, "\\n")  // 处理换行符
                      .replace(/\r/g, "\\r")  // 处理回车符（可选）
                      .replace(/\t/g, "\\t") // 处理制表符（可选）
                    try {
                      const data = JSON.parse(escapedString)
                      if(data.response && data.response.length){
                        answerData = data.response[0].content
                      }else{
                        answerData = JSON.parse(JSON.stringify(item.answer||'')).replace(/^\n+/g, '')
                      }
                    } catch (e) {
                      console.error("JSON 解析失败:", e.message)
                    }
                  } else {
                    answerData = JSON.parse(JSON.stringify(item.answer||'')).replace(/^\n+/g, '')
                  }
                  state.chatData.push({ type: 'bot', answer: { message: answerData, thinkingMessage: thinkMsg, thinkStatus: 'thinked' }, id: item?.id, messageId: item?.messageId, commentType: item?.commentInfo?.commentType, articleInfoList: reactive(item?.articleList || []) })
                } else if (item.query) {
                  state.chatData.push({ type: 'bot', answer: { message: '网络繁忙，请稍后重试' } })
                }
                scrollWebPage()
              })
            }
          }).finally(async () => {
            await queryRecommendQuestion()
            scrollToBottom()
          })

        }
      })

    }
    // 初始化页面
    const createPage = () => {
      init()
      scrollToBottom()
      setupScrollListener()
    }
    onMounted(() => {
      EventBus.on('stopTalking', () => {
        closeAnswer()
      })
      EventBus.on('addChat', (payload) => { // 实时监听
        debounce(addChat(payload), 500)
      })
    })
    onBeforeUnmount(() => {
      EventBus.off('stopTalking')
      EventBus.off('addChat')
    })
    return {
      botIconUrl,
      modelType,
      chatBoxRef,
      state,
      feedbackForm,
      ...toRefs(state),
      labelList,
      chunkedLabels,
      isShowInputStatus,
      isSendable,
      setPopoverRef,
      closePop,
      submitFeedback,
      selectLabelItem,
      changeModel,
      cancelEditAsk,
      editAskSubmit,
      back,
      inputAreaClick,
      handleKeyup,
      closeAnswer,
      handleSubmit,
      clickRecommendQuestionBtn,
      clickGoodFeedback,
      clickBadFeedback,
      submit,
      getShowExpandBtn,
      isWudaoAssistantPage,
      fileUploadChange,
      getAnalysisFormData,
    }
  }
}
</script>

<style lang="scss" scoped>
.chat-card-box {
  position: relative;
  margin: 16px;
  border-radius: 10px;
  width: calc(100% - 32px);
  height: calc(100% - 32px);
  display: flex;
  flex-direction: column;
  background: #eef4fc;
  overflow: hidden;
  overflow-y: auto;

  .chat-window {
    display: flex;
    align-items: flex-start;
    margin: 0 auto;
    height: 100%;
    box-sizing: border-box;

    .left {
      display: flex;
      flex-direction: column;
      flex: 1;
      height: 100%;
    }

    .chat-list {
      flex: 1;
      width: 852px;
    }

    .introduction {
      color: rgba(56, 77, 107, 1);
      width: 196px;
      font-weight: bold;

      .intro-text {
        color: #999999;
        font-size: 13px;
        font-weight: 400;
      }
    }

    .law_file {
      padding: 10px;
      background-color: #fff;
      max-width: 185px;
      position: fixed;
      z-index: 1;
      left: calc(50% + 470px);
      // right: calc(50% + 420px);
      border-radius: 10px;
      top: 108px;

      :deep(.el-checkbox-group) {
        display: flex;
        flex-direction: column;
      }

      .el-checkbox {
        color: #999999;
      }

      :deep(.el-checkbox__input.is-checked+.el-checkbox__label) {
        color: rgba(56, 77, 107, 1);
      }
    }

    .chat-item {

      margin: 0 auto;
      width: 852px;
      // width: 100%;
    }

    .chat-item:last-child {
      //   margin-bottom: 60px;  
    }
  }

  .home-page-chat {
    margin: 0;
    padding: 20px 32px 0 32px;

    .left {
      overflow: hidden;
    }
  }

  .footer-box {
    width: 100%;
    position: sticky;
    bottom: 0px;
    padding-top: 10px;
    padding-bottom: 8px;
    background: #eef4fc;
    .tab {
      padding-left: 54px;
      span {
        display: inline-flex;
        align-items: center;
        color: #8A8C8E;
        padding: 6px 18px;
        border: 1px solid #D3D8E8;
        background: #fff;
        border-radius: 4px;
        margin: 0 8px 12px 0;

        .icon-logo {
          width: 16px;
          margin-right: 5px;
        }
      }

      .active-btn {
        color: #2A5BF4;
      }
    }
  }


  .chat-footer {
    position: relative;
    z-index: 2;
    padding-left: 54px;
    .el-textarea__inner {
      padding-right: 80px;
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
    background: #EFEFEF;
  }

}

.hiddenDownLoad {
  position: absolute;
  right: 80px;
  top: 81px;
  background: rgb(50, 54, 57);
  width: 200px;
  height: 50px
}

.user,
.bot {
  position: relative;
  margin-top: 60px;
  display: flex;

  .avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    margin-right: 15px;
  }

  .avatar-user {
    background: url('@/assets/img/wangdaomodel/grgchat-user.png');
    background-size: cover;
  }

  img {
    width: 100%;
    height: 100%;
    border-radius: 50%;
  }

  .chat-con {
    overflow-wrap: break-word;
    //   color: rgba(56, 77, 107, 1);
    font-size: 15px;
    //   font-family: PingFangSC-Regular;
    text-align: justify;
    line-height: 21px;
    white-space: pre-wrap;
    max-width: 765px;
    padding: 10px 16px;
    background-color: #fff;
    border-radius: 10px 10px 10px 10px;
    font-family: 'PingFangSC-Regular', 'Microsoft YaHei', 'Helvetica Neue', 'Hiragino Sans GB', 'SimHei', 'Arial', sans-serif;
    color: #384D6B;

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

  .feedback-box {
    margin-top: 10px;
    float: right;

    img {
      width: 16px;
      margin-right: 16px;
    }

    .bad-feedback {
      img {
        width: 16px;
        margin-right: 16px;
        transform: rotate(180deg);
      }
    }
  }
}

.user {
  &:hover {
    .user-config {
      opacity: 1;
    }
  }

  .chat-con {
    flex: 1;
    text-align: unset;

    .send-content {
      width: max-content;
      max-width: 100%;
      word-break: break-all;
      white-space: normal;
      font-weight: 400;
      font-size: 15px;
      // color: #000;
      line-height: 20px;
      font-family: 'PingFangSC-Regular', 'Microsoft YaHei', 'Helvetica Neue', 'Hiragino Sans GB', 'SimHei', 'Arial', sans-serif;
      color: #384D6B;
    }
  }

  .user-config {
    position: absolute;
    left: calc(100% + 16px);
    top: 16px;
    transition: all 0.3s ease-in-out;
    opacity: 0;
  }
}

.bot .chat-con {
  width: 765px;
}

@media screen and (max-width: 1400px) {
  .law_file {
    position: sticky !important;
    float: right;
    top: 60px !important;
    left: unset !important;
    right: 16px;
  }
}

.digital-container {
  position: absolute;
  left: 100%;
  bottom: 0px;
}

.recording-shadow {
  position: absolute;
  bottom: 100%;
  left: 0;
  width: 100%;
  height: calc(100vh - 48px - 80px);
  display: flex;
  justify-content: center;
  align-items: flex-end;
  z-index: 10;
  background: linear-gradient(180deg, rgba(249, 251, 252, 0) 0%, #F3F6F9 94%);
}

.recording-gif {
  margin-bottom: 100px;
  width: 200px;
}

.gray-bg {
  background: #F3F6F9;
}
.is-disabled {
  opacity: 0.3;
}
.not-allowed{
  cursor: not-allowed;
}

.animate__animated {
  // opacity: 0;
  animation-duration: 1200ms;
}

.response-btns {}

.keyword-options {
  margin-top: 14px;
  margin-bottom: 14px;
  font-size: 13px;
  color: #384D6B;
  line-height: 12px;
}

.ask-box {
  position: relative;
  padding-bottom: 10px;
  background: #FFF;
  box-shadow: 0px 2px 10px 0px rgba(0, 0, 0, 0.06);
}

.input-textarea {
  height: 100%;
  margin-bottom: 8px;

  // padding-bottom: 48px;
  // box-sizing: border-box;
  :deep .el-textarea__inner {
    height: 88px;
    // padding-bottom: 48px;
    padding-right: 120px;
    box-sizing: border-box;
    box-shadow: unset;
  }
}

.submitBtn {
  .icon-style {
    width: 40px;
    margin-right: 10px;
  }

  .icon-disable {
    opacity: 0.3;
  }
}

.checkbox {
  height: max-content;

  :deep .el-checkbox__label {
    font-size: 13px;
    font-weight: 400;
  }
}

.right {
  position: sticky;
  top: 0;
  height: calc(100vh - 48px);
}

.send-btn {
  padding: 8px;
}

:deep .welcome {
  // font-family: 'SimSun', 'STSong', 'Helvetica Neue', Arial, sans-serif;
  white-space: normal;
  font-weight: 400;
  font-size: 15px;
  // color: #000;
  line-height: 20px;
  font-family: 'PingFangSC-Regular', 'Microsoft YaHei', 'Helvetica Neue', 'Hiragino Sans GB', 'SimHei', 'Arial', sans-serif;
  color: #384D6B;
}

:deep .upload-btn {
  &.is-disabled {
    img {
      opacity: 0.3;
    }

    color: rgba(56, 77, 107, 0.18);
    background-color: #f5f7fa !important;
  }
}

.advise-button {
  width: 100%;
  text-align: right;
  border-radius: 2px 2px 2px 2px;
  border: none;
  justify-content: flex-end;
  font-size: 15px;
  line-height: 22px;
  //margin-top: 10px;
  color: rgba(0, 0, 0, 0.85);
}

.feedback-popover {
  position: relative;
  .close-icon{
    position: absolute;
    top: 10px;
    right: 10px;
  }
  .popover-content{
    .row {
        font-size: 15px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
    
        .span-btn {
          padding: 5px 18px;
          border: 1px dotted #cbcbcb;
          border-radius: 3px;
        }
    
        .selected-span-btn {
          background-color: #e9eefe;
          color: #2A5BF4;
          border: 1px solid #2A5BF4;
        }
      }
    
      .row-center {
        font-size: 15px;
        display: flex;
        justify-content: center;
        margin-bottom: 10px;
    
        .el-button {
          padding: 5px 25px;
        }
      }
  }
}
.ai-desc {
    padding-top: 8px;
    text-align: center;
    font-size: 13px;
    color: #A8ABB2;
    line-height: 18px;
}
.upload-btn-box {
  width: max-content !important;
}
</style>
