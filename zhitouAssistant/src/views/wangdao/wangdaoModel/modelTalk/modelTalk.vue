<template>
    <ModelLayout :isChating="isChating" :logo="isShowAIDigital ? 'dataGroup' : 'grg'" :isSingleModelTalk="page.isSingleModelTalk" :dialogueData="dialogueData" :newConversationCB="newConversationCB" @getHistoryList="getChatDetail" :defaultModelData="currentModelData" @addChat="addChat" v-model:value="inputText" @exampleChat="exampleChat" @stopTTS="stopTTS" @stopASR="stopASR" v-model:checkList="checkList" @chatQueryChange="chatQueryChange" :key="$route.fullPath">
      <div class="chat-card-box gray-bg" ref="chatBoxRef">
            <div class="chat-window" id="chat-window" :style="page.activeWebContentIndex >= 0 ? 'height: initial' : 'height: 100%'">
                <div class="left">
                    <ul class="chat-list">
                        <li class="chat-item" v-for="(item, index) in chatData" :key="item" :class="isShowAIDigital && 'law-chat-item'">         
                            <div class="bot" v-if="item.type == 'bot'">
                                <div class="avatar">
                                    <img :src="page.modelInfo?.showIcon" :alt="page.modelInfo?.modelName" v-if="page.isSingleModelTalk" />
                                    <img :src="currentModelData.webIcon" :alt="currentModelData.modelName" v-else />
                                </div>
                                <div>
                                    <div class="chat-con" :class="(getModelType == 4 || getModelType == 3) ? 'columnFlex' : ''">
                                        <div class="rowFlexBetween">
                                            <webBtn class="" v-if="item?.webContent?.length > 0" :data="item?.webContent" @toggleWebContent="toggleWebContent(index)"></webBtn>
                                            <div class="g-flex-1 g-flex g-flex-row-right">
                                                <el-button size="small" round @click="exportChat(index)" v-if="isChatContent(item)">导出Word</el-button>
                                            </div>
                                        </div>
                                        <el-divider class="g-m-t-8 g-m-b-8" v-if="item?.webContent?.length > 0 || isChatContent(item)" />

                                        <!-- 思考内容 -->
                                        <think v-if="item?.answer?.thinkingMessage" :thinkStatus="item?.answer?.thinkStatus" :isWaitingAnswer="isWaitingAnswer"
                                            :message="item.answer.thinkingMessage" :thinkTime="item?.answer?.thinkTime"></think>

                                        <div class="chat-content">
                                            <!-- 模型类型 modelType AI助手 1 通用大模型 2 银行金融助手 3 国资助手 4  带思考的大模型 8-->
                                            <!-- 银行金融助手 -->
                                            <BankingAssistant v-if="getModelType == 3" :chatItem="item.answer" :callback="submit" v-model:sendAble="isChating" :feedbackCallback="feedback" :evaluateType="currentModelData.evaluateType"></BankingAssistant>
                                            <!-- 国资助手 -->
                                            <NationProperty v-else-if="getModelType == 4 && item.answer.message" :chatItem="item.answer" :callback="submit" v-model:sendAble="isChating" :evaluateType="currentModelData.evaluateType"></NationProperty>
                                            <!-- AI助手 -->
                                            <AiAssistant v-else-if="[1, 8].includes(getModelType)" :chatItem="item.answer" :callback="checkPdf" :feedbackCallback="feedback" :submitCallback="submit" v-model:sendAble="isChating" :evaluateType="currentModelData.evaluateType"></AiAssistant>
                                            <!-- 通用大模型 -->
                                            <GeneralModel  v-else-if="getModelType == 2" :chatItem="item.answer" :evaluateType="currentModelData.evaluateType"></GeneralModel>
                                            <!-- 法务风控助手 -->
                                            <LawHelper v-else-if="getModelType == 5" :chatItem="item.answer" :questionCallback="submit" :evaluateType="currentModelData.evaluateType" :callback="checkPdf"></LawHelper>

                                            <div class="advise-button" v-if="getEvaluateType && item.answer?.id">
                                                <feedbackBlock :chatItem="item.answer" :evaluateType="getEvaluateType" v-model:feedbackResult="item.answer.feedbackResult"></feedbackBlock>
                                            </div>
                                        </div>
                                    </div>
                                    <btnList>
                                        <template #button>
                                            <!-- TTS播放 -->
                                            <template v-if="isTTSCapability">
                                                <!-- 1 讯飞 2 自研 3 自研V3 -->
                                                <responseBtnListV3 :chatData="chatData" :chatDataItem="item" :isChating="isChating" :isLatest="index === (page.activeBotIndex)" :itemIndex="index" v-model:stopAllSpeakIndex="digital.stopAllSpeakIndex" v-model:isPlay="digital.isDigitalTalking" :autoPlay="digital.autoPlay" v-if="isShowAIDigital && tts_version == 3"></responseBtnListV3>
                                                <responseBtnList :chatData="chatData" :chatDataItem="item" :isChating="isChating" :isLatest="index === (page.activeBotIndex)" :itemIndex="index" v-model:stopAllSpeakIndex="digital.stopAllSpeakIndex" v-model:isPlay="digital.isDigitalTalking" :autoPlay="digital.autoPlay" v-if="isShowAIDigital && [2, 1].includes(tts_version)"></responseBtnList>
                                            </template>
                                        </template>
                                    </btnList>
                                </div>
                            </div>
                            <div class="user" v-else-if="item.type == 'user' && !item.answer.hide">
                                <div class="avatar avatar-user"></div>

                                <div>
                                    <div class="chat-con" v-if="!isShowInputStatus(index)">
                                        <div class="send-content">
                                            <template v-if="item.answer?.fileInfo?.length > 0">
                                                <div class="g-flex flex-wrap-wrap">
                                                    <file-info :file="item" v-for="(item, index) in item.answer?.fileInfo" :key="String(index)"></file-info>
                                                </div>
                                            </template>
                                            <span>{{item.answer.message}}</span>
                                        </div>
    
                                    </div>
                                    
                                    <!-- 按钮 -->
                                    <btnList v-if="!isShowInputStatus(index)">
                                        <template #button>
                                            <questionBtnList @copy="copyHandler(item.answer.message)" @edit="editAsk(index)" @reWrite="reWrite(item, index)"></questionBtnList>
                                        </template>
                                    </btnList>
                                </div>
                                <div class="w-full" v-if="isShowInputStatus(index)">
                                    <el-input v-model="item.editAsk" :autosize="{ minRows: 4}" type="textarea" placeholder="请输入" />
                                    <div class="g-text-right g-m-t-12">
                                        <el-button size="small" @click="cancelEditAsk(index)">取消</el-button>
                                        <el-button size="small" type="primary" @click="editAskSubmit(index, item)">确认</el-button>
                                    </div>
                                </div>
            
                            </div>
                        </li>
                    </ul>
                    <div class="footer-box gray-bg">

                        <div class="model-tab">
                            <span :class="['btn', chatModelType == 1 && 'active-btn', isWaitingAnswer && 'disabled']" @click="changeChatModel(1)">
                                <img v-if="chatModelType == 1" class="icon-logo" src="@/assets/img/aiWudaoAssistant/lightDeepseekLogo.png"
                                alt="">
                                <img v-else class="icon-logo" src="@/assets/img/aiWudaoAssistant/deepseekLogo.png" alt="">
                                DeepSeek-R1(满血版)
                            </span>
                            <span :class="['btn', chatModelType == 2 && 'active-btn', isWaitingAnswer && 'disabled']" @click="changeChatModel(2)">
                                <img v-if="chatModelType == 2" class="icon-logo" src="@/assets/img/aiWudaoAssistant/lightAnswerLogo.png"
                                alt="">
                                <img v-else class="icon-logo" src="@/assets/img/aiWudaoAssistant/answerLogo.png" alt="">
                                智投问答助手
                            </span>
                        </div>

                        <div class="chat-footer" :class="isShowAIDigital && 'law-chat-footer'" @click="goChat">
                            <!-- 选择知识库选项 -->
                            <div class="keyword-options g-flex" v-if="isLaw && librartList?.length > 0">
                                <span>请选择知识库：</span>
                                <el-checkbox-group v-model="checkList" :min="1">
                                    <el-checkbox class="g-m-r-10 checkbox" v-for="(item, index) in librartList" :key="index" :label="item.library" />
                                </el-checkbox-group>
                            </div>              
                            <!-- 联想相关问题 -->
                            <div class="popover" v-if="associativeList.length > 0">
                                <div class="popover-content">
                                    <div class="associative" v-for="(item, index) in associativeList" :key="index" @click="submit(item)">{{ item }}</div>
                                </div>
                                <!-- <div class="arrow"></div> -->
                            </div>
            
                            <div class="ask-box">
                                <analysis-files class="g-m-l-10 g-p-t-8" :isSingleModelTalk="page.isSingleModelTalk" :modelId="page.isSingleModelTalk ? expandBtnsForm.model : currentModelData.id" v-model:isUploading="page.isUploadingFile" v-model:data="page.fileList" v-if="page.fileList?.length > 0"></analysis-files>
                                <el-input class="input-textarea" type="textarea" :rows="6" resize="none" v-model="inputText" placeholder="请输入您想了解的内容" @keyup="handleKeyup" @input="debounce(questionAssociative,500)"></el-input>
                                            
                                <div class="submitBtn rowFlexBetween" :class="[!isSupportExtension && 'g-flex-row-right']">
                                    <template v-if="isShowAIDigital">
                                        <voice-dictation ref="voiceDictationRef" class="voice-box" @result="voiceToTextResult">
                                            <template v-slot:event="{ start, stop }">
                                                <img class="icon-16 g-m-r-14 pointer" src="@/assets/img/wangdaomodel/recording_icon.png" @click="stop(), toggleRecordStatus(false)" v-if="digital.recordStatus">
                                                <img class="icon-16 g-m-r-14 pointer" src="@/assets/img/wangdaomodel/mic.png" @click="start(), toggleRecordStatus(true)" v-else>
                                            </template>
                                        </voice-dictation>
                                    </template>
                
                                    <!-- 深度思考选项 -->
                                    <div class="g-m-l-12" v-if="isSupportExtension">
                                        <expandBtns :disabledKeys="getDisabledKeys" :showExpandBtn="getShowExpandBtn" v-model:model="expandBtnsForm.model" v-model:deepThinking="expandBtnsForm.deepThinking" v-model:onlineSearch="expandBtnsForm.onlineSearch"></expandBtns>
                                    </div>
                                    <div class="g-flex">
                                        <el-tooltip effect="dark" content="最多50个，每个100M，支持上传文档、图片" placement="top" :disabled="expandBtnsForm.onlineSearch" v-if="isSupportExtension && getShowExpandBtn.includes('fileUpload')">
                                            <g-btn-upload class="g-m-r-8" :showFileList="false" :data="uploadFileData" :auto-upload="false" :action="page.uploadUrl" :limit="50" :sizeLimitMB="100" multiple acceptType=".doc, .docx, .pdf, .xls, .xlsx, .txt, .md, .jpg, .jpeg, .png" @fileChange="fileUploadChange">
                                                <template #main>
                                                    <el-button class="upload-btn" :disabled="expandBtnsForm.onlineSearch" circle>
                                                        <img class="icon-14" src="@/assets/img/chat/paperclip.svg" alt="">
                                                    </el-button>
                                                </template>
                                            </g-btn-upload>
                                        </el-tooltip>

                                        <el-tooltip effect="dark" content="存在解析失败文件，请删除后提问" placement="top" :disabled="!isExistFailFile">
                                            <el-button class="g-m-r-12 send-btn" type="primary" :loading="loading" :disabled="!isSendable" @click="handleSubmit(isWaitingAnswer)">
                                                <img class="icon-16" src="@/assets/img/wangdaomodel/stop.svg" alt="" v-if="isWaitingAnswer">
                                                <img class="icon-16" src="@/assets/img/wangdaomodel/send.png" alt="" v-else>
                                            </el-button>
                                        </el-tooltip>
                                    </div>
                                </div>
                            </div>
                            <div class="ai-desc">内容由AI生成，仅供参考</div>
                            <div class="digital-container" v-if="isShowAIDigital && isTTSCapability">
                                <digital :mode="digital.mode" v-model:autoPlay="digital.autoPlay"></digital>
                            </div>
                            <div class="recording-shadow animate__animated" :class="[digital.isShowRecordShadow ? 'animate__fadeIn' : 'animate__fadeOut']" v-show="digital.recordStatus" @click="shadowHandle">
                                <img class="recording-gif" src="@/assets/img/wangdaomodel/recording.gif" alt="">
                            </div>
                        </div>
                    </div>
                </div>
                <div class="right" >
                    <div class="g-m-l-20 animate__animated" :class="page.activeWebContentIndex >= 0 && 'animate__fadeInRight'" v-if="page.activeWebContentIndex >= 0">
                        <webContent :data="chatData?.[page.activeWebContentIndex]?.webContent" @toggleWebContent="page.activeWebContentIndex = -1"></webContent>
                    </div>
                </div>
            </div>
      </div>
    </ModelLayout>
    <el-dialog v-model="dialogVisible" title="预览" width="60%" center :before-close="onClose" class="modelTalk" @open="dialogOpenHandler" id="dialogBox" :key="$route.fullPath">
        <div ref="modelTalkRef"  id="modelTalk" style="width:100%;height:100%;">
              <!-- <iframe v-if="/.pdf/.test(source)" :src="source" frameborder="0" width="100%" height="600px" ></iframe> -->
              <pdf v-for="item in numPages" :key="item" v-if="/.pdf/.test(source)" :src="source" :page="item" style="width:100%"></pdf>
              <!-- <div class="hiddenDownLoad" v-if="/.pdf/.test(source)" ></div> -->
              <div ref="childRef" class="childRef" v-else></div>
          </div>
      </el-dialog>
  </template>
  
  <script>
  import { toRefs,ref, reactive, onMounted, onBeforeMount,watch, nextTick, onBeforeUnmount, computed } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessage } from "element-plus";
  import ModelLayout from '../component/modelLayout.vue' 
  import { getHistoryRecord, getHistoryDetail, questionNewChat, associateWord, feedbackLike, feedbackDislike, disConnectSSE } from '../service/api'
  import { defaultOptions, renderAsync } from "docx-preview";
  import AiAssistant from './components/aiAssistant.vue';
  import BankingAssistant from './components/bankingAssistant.vue'
  import NationProperty from './components/nationProperty.vue';
  import GeneralModel from './components/generalModel.vue';
  import LawHelper from './components/lawHelper.vue'
  import { getDefaultDatabase } from '@/views/system/chat/service/api'
  import {addWaterMark} from '@/utils/watermark'
  import { useStore } from "vuex";
  import { getWatermark } from '@/views/system/watermarkSetting/service/api'
  import { getHistoryRecordForBot, botDetail, stopChat } from '../service/api'
  import modal from "@/utils/modal"
  import voiceDictation from './voiceDictation.vue'
  import digital from './digital.vue'
  import responseBtnList from './responseBtnList.vue'
  import responseBtnListV3 from './responseBtnListV3.vue'
  import btnList from './btnList.vue'
  import commonBtn from './commonBtn.vue'
  import pdf from 'vue3-pdf'
  import think from './components/think.vue';
  import { splitThinkContent, copyHandler, getFileExtension, fileSizeFormatter, getFileIcon, toPage } from '@/utils';
  import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sse';
  import expandBtns from './components/expandBtns.vue'
  import webBtn from './components/webBtn.vue'
  import webContent from './components/webContent.vue'
import analysisFiles from './components/analysisFiles.vue'
import fileInfo from './components/fileInfo.vue'
import questionBtnList from './components/questionBtnList.vue'
import { exportTalkToWord } from './service/utils'
import { openDownloadDialog } from '@/utils/download'
import feedbackBlock from "./components/feedbackBlock.vue"
import { updateDefaultInputText } from '@/utils/auth'
export default {
      components:{
          ModelLayout,
          AiAssistant,
          BankingAssistant,
          NationProperty,
          GeneralModel,
          LawHelper,
          pdf,
          think,
          digital,
          btnList,
          /* commonBtn, */
          voiceDictation,
          responseBtnList,
          responseBtnListV3,
          expandBtns,
          webBtn,
          webContent,
          analysisFiles,
          fileInfo,
          questionBtnList,
          feedbackBlock,
      },
      setup(){
  
          const router = useRouter()
          const route = useRoute()
          const childRef = ref(null)
          const voiceDictationRef = ref()
          const chatBoxRef = ref()
          const state = reactive({
              evaluateType: 0,
              activeName:'first',
              dialogueData:[],
              chatData:[],
              associativeList: [],
              showTip: true,
              currentModelData:{},
              currentChatNo:'',
              inputText:'',
              isChating: false,
              isRecording: false,
              source: '', // 预览pdf文件地址,
              dialogVisible:false,
              modelTalkRef:null,
              numPages:0,
              sse: null,
              rawAnswer: '',
              outputSymbol: '|',
              storageWsData: null,
              streamType: 0,// 0 不推流 1 增量推送 2 全量推送
              dataId: null,
              checkList: [],
              librartList: [],
              digital: {
                  recordStatus: false, // 音频采集状态
                  isShowRecordShadow: false,
                  mode: 'standing', // standing, talking
                  isDigitalTalking: false,
                  autoPlay: true,
                  stopAllSpeakIndex: 0, // 发起关闭所有播报的下标
              },
              page: {
                  // 扩展功能按钮
                  isShowWebContent: false, // 是否展示web内容
                  
                  // 模型
                  isSingleModelTalk: location.hash.includes('modelTalkSingle') ? true : false, // 是否是模型类型
                  modelInfo: {}, // 模型信息
                  
                  // 编辑中的对话下标
                  activeUserIndex: -1,
                  activeBotIndex: -1,
                  activeWebContentIndex: -1, // 当前展示web内容的下标
                  showInputIndexs: [], // 展示输入框的下标
                  
                  // 上传
                  fileList: [], // 上传的文件列表
                  isUploadingFile: false, // 是否正在上传文件

                  // 其他配置
                  reasons: [],
                  chatIdleTime: 0,  // 聊天闲置计时，超过n分钟自动重新连接
                  chatIdleTimeout: 3 * 60 * 1000, // 聊天闲置计时，超过n分钟自动重新连接
                  uploadUrl: process.env.VUE_APP_APIHOST + '/manage/sys/files',
              },
              expandBtnsForm: {
                  model: undefined,
                  deepThinking: undefined,
                  onlineSearch: undefined,
              },
              thinkTimeStart: null,
              thinkTimeEnd: null,
              tts_version: 1,
              isUserNearBottom: true,
              lastScrollTop: 0,
              isUserScroll:false,
              loading: false
          })
        // 路径变更时，重新刷新页面
          watch(() => route.fullPath, () => {
            judgeSingleModelTalk()

            destroyPage()

            nextTick(() => {
                createPage()
            })
          }, { deep: true })

          const isChatContent = (row) => {
            // 有message内容的是欢迎语
            const isWelcome = row?.answer?.message
            return !isWelcome
          }
          // 是否是模型类型
          const judgeSingleModelTalk = () => {
            const isSingleModelTalk = location.hash.includes('modelTalkSingle') ? true : false
            state.page.isSingleModelTalk = isSingleModelTalk
          }
          const store = useStore();
          const isWaitingAnswer = computed(() => {
            return state.isChating
          })

        //   是否支持拓展功能：深度思考开关、联网搜索开关、文件上传提问
          const isSupportExtension = computed(() => {
            return state.page.isSingleModelTalk || (getModelType.value == 8)
          })

        // 模型对话的类型
        const chatModelType = computed(() => {
            return store.getters.chatModelType
        })
          // 是否可以发送
          const isSendable = computed(() => {
            if (state.page.isUploadingFile || isExistFailFile.value || state.digital.recordStatus) {
                return false
            }
            else {
                return true
            }
          })
          // 是否展示扩展按钮
          const getShowExpandBtn = computed(() => {
            let btns = []
            let deepThinkFlag
            let webSearchFlag
            let fileTransferFlag
            const isSingleModelTalk = state.page.isSingleModelTalk

            if (isSingleModelTalk) {
                deepThinkFlag = state.page?.modelInfo?.deepThinkFlag
                webSearchFlag = state.page?.modelInfo?.webSearchFlag
                fileTransferFlag = state.page?.modelInfo?.fileTransferFlag
            }
            else {
                deepThinkFlag = state.currentModelData?.deepThinkFlag
                webSearchFlag = state.currentModelData?.webSearchFlag
                fileTransferFlag = state.currentModelData?.fileTransferFlag
            }

            if (deepThinkFlag) {
                btns.push('deepThinking')
            }
            if (webSearchFlag) {
                btns.push('onlineSearch')
            }
            if (fileTransferFlag) {
                btns.push('fileUpload')
            }
            if (isSingleModelTalk) {
                btns.push('model')
            }

            return btns
          })
          // 是否具备TTS能力（1: 具备，2:不具备）
          const isTTSCapability = computed(() => {
            const tts_capability = store.getters.tts_capability
            const v = tts_capability?.[0]?.value
            if (v == 1) {
                return true
            }
            else {
                return false
            }
          })
          // 是否展示数字人
          const isShowAIDigital = computed(() => {
              const isShowType = ['CivilAssistanceHelper']
              const modelCode = getModelCode.value
              return isShowType.includes(modelCode)
          })
          // 是否深度思考
          const isShowDeepThink = computed(() => {
              const isShowType = [8]
              const modelType = getModelType.value
              return isShowType.includes(modelType)
          })
          // 扩展按钮的禁用状态
          const getDisabledKeys = computed(() => {
              // 回答时，所有按钮禁用
            //   const isChating = state.isChating || state.digital.recordStatus
            //   if (isChating) {
            //       const data = ['model', 'deepThinking', 'onlineSearch']
            //       return data
            //   }

              // 有文件时，禁止联网
              const data = []
              if (state.page.fileList?.length > 0) {
                  data.push('onlineSearch')
              }

              return data
          })
          const isShowInputStatus = computed(() => {
              return (index) => {
                  return state.page.showInputIndexs.includes(index)
              }
          })
          // 获取当前模型类型
          const getModelCode = computed(() => {
              const isSingleModelTalk = state.page.isSingleModelTalk
  
              if (isSingleModelTalk) {
                  return state.page.modelInfo.modelCode
              }
              else {
                  return state.currentModelData.modelCode
              }
          })
          // 获取当前模型类型
          const getModelType = computed(() => {
              const isSingleModelTalk = state.page.isSingleModelTalk
  
              if (isSingleModelTalk) {
                  return state.page.modelInfo.modelType
              }
              else {
                  return state.currentModelData.modelType
              }
          })
          // 获取当前模型类型
          const getEvaluateType = computed(() => {
              const isSingleModelTalk = state.page.isSingleModelTalk
  
              if (isSingleModelTalk) {
                  return state.page.modelInfo.evaluateType
              }
              else {
                  return state.currentModelData.evaluateType
              }
          })
          // 获取当前的流式状态
          const getStreamType = computed(() => {
              const isSingleModelTalk = state.page.isSingleModelTalk
              const streamType = isSingleModelTalk ? state.page.modelInfo?.streamType : state.streamType
              return streamType
          })
          // 获取深度思考的配置
          const getThinkConfig = computed(() => {
              const isSingleModelTalk = state.page.isSingleModelTalk
  
              let isShowThink = false
              let thinkHead = ''
              let thinkTail = ''
              if (isSingleModelTalk) {
                  const isActiveDeepThink = state.expandBtnsForm.deepThinking
                  if (isActiveDeepThink) {
                      isShowThink = true
                  }
  
                  thinkHead = state.page.modelInfo.thinkHead
                  thinkTail = state.page.modelInfo.thinkTail
              }
              else {
                // 如果类型为8，因为其可以自由开关深度思考，所以使用页面的值来判断是否已开启，其他类型则使用后台配置的值
                if (getModelType.value == 8) {
                    const isThinkFlag = state.expandBtnsForm.deepThinking
                    if (isThinkFlag) {
                        isShowThink = true
                    }
                }
                else {
                    const isThinkFlag = state.currentModelData.thinkFlag
                    if (isThinkFlag) {
                        isShowThink = true
                    }
                }
                  thinkHead = state.currentModelData.thinkHead
                  thinkTail = state.currentModelData.thinkTail
              }
  
              return {
                  isShowThink,
                  thinkHead,
                  thinkTail,
              }
          })
          // 获取当前模型id
          const getModelId = computed(() => {
              const isSingleModelTalk = state.page.isSingleModelTalk
  
              if (isSingleModelTalk) {
                  return state.page.modelInfo?.id
              }
              else {
                  return state.currentModelData.id
              }
          })
          // 获取欢迎语
          const getWelcome = computed(() => {
              const isSingleModelTalk = state.page.isSingleModelTalk
  
              if (isSingleModelTalk) {
                  return state.page.modelInfo?.welcome
              }
              else {
                  return state.currentModelData.welcome
              }
          })
          //   上传文件的传参
          const uploadFileData = computed(() => {
            return {
                taskId: '',
                botId: state.expandBtnsForm.model,
            }
          })
        //   存在解析失败的文件
            const isExistFailFile = computed(() => {
                return state.page.fileList?.some((item) => ['fail'].includes(item.status))
            })
          watch(() => state.digital.isDigitalTalking, (newVal) => {
              if (newVal) {
                  state.digital.mode = 'talking'
              }
              else {
                  state.digital.mode ='standing'
              }
          })
          watch(() => state.expandBtnsForm.model, (newVal) => {
              initModelInfo()
          })
  
         const exampleChat = (val) =>{
              state.inputText = val
              submit(val)
         }
          const dialogOpenHandler = () => {
          addWaterMark(store.state.user.watermark,state.modelTalkRef)
          nextTick(()=>{
              // document.getElementById('dialogBox').oncontextmenu = () => false
          })
         }

            // 选择对话模型
        const changeChatModel = (type)=>{
            if (isWaitingAnswer.value) {
                return
            }
            
            store.commit('assistant/setChatModelType', type)
        }
         const isLaw = computed(() => {
              if(state.currentModelData.modelType == 5){
                  return true
              }else{
                  return false
              }
          })
          const checkPdf = (fileurl) => {
              let components = () => import('@/components/previewDialog/previewPDFAndWord.vue')
              modal({
                  url: fileurl,
                  component: components,
              })
  
          }
          const feedback = (val, data, callback) => {
              if(val == 0){//不满意
                  feedbackDislike(data).then((res) => {
                      ElMessage.success('感谢您的评论')
                      callback()
                  })
              }else{
                  feedbackLike(data).then((res) => {
                      ElMessage.success('感谢您的评论')
                      callback()
                  })
              }
          }
          const onClose = () => {
              state.source = ''
              state.dialogVisible = false
          }
          const stopTTS = () => {
              store.commit("others/updateDict", { name: "stopTTSCount", value: store.getters.stopTTSCount + 1 })
          }
          const stopASR = () => {
              voiceDictationRef?.value?.stop()
              toggleRecordStatus(false)
          }
  
          const newConversationCB = () => {
            // 选中问答助手，则跳转过去那边对话
            const isNeedToggle = toggleChatModelType(state.inputText)
            let isNeedReturn = false
            if (isNeedToggle) {
                isNeedReturn = true
            }

            return {
                isNeedReturn
            }
          }

          // 新建对话
          const addChat = (control = false) => {
              if(state.isChating){
                  ElMessage.warning('正在返回答案中')
                  return
              }
              const modelType = getModelType.value
              //对于未进行对话的新建对话 不会再次创建对话
              if((modelType == 4 || state.currentModelData.startButton) && state.chatData.length == 3){
                  ElMessage.success('您已在新建对话中')
                  return 
              }else if(modelType != 4 && state.chatData.length == 1){
                  ElMessage.success('您已在新建对话中')
                  return
              }
              state.chatData = []
              state.page.fileList = []
              state.currentChatNo = ''
              if(control){
                  state.chatData.push({type:'bot',answer:{message: getWelcome.value}})
                  startBtn()
              }
          }
          const downloadFile = (url) => {
              const fullLink = location.origin + url
              toPage(fullLink)
          }
          const getFormData = (val, control, type, btnAnswer, reWriteParams) => {
              val = val?.trim() || ''
              if(val == '' || val == '\n'){
                  state.inputText = ''
              }

              let fileIds
              const isEditHistoryChat = reWriteParams?.userIndex >= 0 // 是否为编辑历史
              if (isEditHistoryChat) {
                fileIds = reWriteParams?.fileIds
              }
              else {
                fileIds = state.page.fileList?.filter(item => item.status === 'success')?.map(item => item.id)
              }

              //点击联想问题的时候直接清空问题
              state.associativeList = []
              if(control && !isEditHistoryChat){
                  const data = {
                      type: 'user',
                      answer:{
                          message: val,
                          hide: btnAnswer?true:false,
                          fileInfo: null
                      },
                  }
  
                  // 如果有文件信息，则添加文件
                  if (state.page.fileList?.length > 0) {
                    const fileInfo = state.page.fileList.map(file => {
                        return {
                            ...file,
                        }
                    })
                      data.answer.fileInfo = fileInfo
                  }
  
                  state.chatData.push(data)
              }
              state.inputText = ''
              let form = null

            //   const form = {
            //       botId: state.expandBtnsForm.model,
            //       chatNo: state.currentChatNo,
            //       editId: params?.id,
            //       question: inputVal,
            //       fileIds,
            //       deepThinkFlag: state.expandBtnsForm.deepThinking,
            //       webSearchFlag: state.expandBtnsForm.onlineSearch,
            //   }

              if(state.currentModelData.modelType != 4 && state.currentModelData.modelType != 1){
                  form = reactive({
                    chatNo:state.currentChatNo,
                    modelId:getModelId.value,
                    question:val,
                    domainList: state.checkList ? state.checkList : [],
                    editId: reWriteParams?.id,

                    fileIds,
                    deepThinkFlag: state.expandBtnsForm.deepThinking,
                    webSearchFlag: state.expandBtnsForm.onlineSearch,
                  })
              }else {
                  form = reactive({
                    chatNo:state.currentChatNo,
                    modelId:getModelId.value,
                    question:val,
                    type: type,
                    noSave: btnAnswer ? true : false,
                    editId: reWriteParams?.id,

                    fileIds,
                    deepThinkFlag: state.expandBtnsForm.deepThinking,
                    webSearchFlag: state.expandBtnsForm.onlineSearch,
                  })
              }
              //不是“大家都在问“的请求方式
              const notBtnAnswer = !btnAnswer
              if((form.type != 'button_id') && !isEditHistoryChat){
                  state.chatData.push({type: 'bot', answer: { message: '' }})
                  setTiper(state.chatData)
              }
  
              return form
          }
          const editAsk = (index) => {
              state.chatData[index].editAsk = state.chatData?.[index]?.answer?.message;
              state.page.showInputIndexs.push(index); // 显示输入框
          }
          // 隐藏历史对话编辑框
          const cleanEditAsk = (index) => {
              const arrIndex = state.page.showInputIndexs.findIndex(item => item == index)
              if (arrIndex != -1){
                  state.page.showInputIndexs.splice(arrIndex, 1)
              }
          }
          const cancelEditAsk = (editIndex) => {
              cleanEditAsk(editIndex)
          }
          // 编辑历史
          const editAskSubmit = (editIndex, row) => {
              // 禁用时禁止发送
              if (state.isChating || state.isRecording) {
                  ElMessage.warning('正在返回答案中')
                  return
              }
  
              const fileIds = row?.answer?.fileInfo?.map(item => item.id)
              cleanEditAsk(editIndex)
              const text = row.editAsk
              const customParams = {
                  userIndex: editIndex,
                  botIndex: editIndex + 1,
                  id: row.id,
                  fileIds,
              }
              
              state.chatData[customParams.userIndex].answer.message = text
              submit(text, true, 'question', customParams)
          }
          // 重新生成
          const reWrite = (row, index) => {
            // 禁用时禁止发送
            if (state.isChating || state.isRecording) {
                ElMessage.warning('正在返回答案中')
                return
            }

            const text = row.answer?.message
            const fileIds = row?.answer?.fileInfo?.map(item => item.id)
            const customParams = {
                userIndex: index,
                botIndex: index + 1,
                id: row.id,
                fileIds,
            }
            
            state.chatData[customParams.userIndex].answer.message = text
            submit(text, true, 'question', customParams)
          }
            const toggleChatModelType = (val) => {
                // 选中问答助手，则跳转过去那边对话
                let chatModelType = store.getters.chatModelType
                // 选中 deepSeek-R1 模式时，提交问题去往deepSeek-R1界面
                if (chatModelType == 2){
                    let params = { addNewChat: true, question: val, modelType: 2 }
                    localStorage.setItem('chatQueryAssistant', JSON.stringify(params))
                    nextTick(() => {
                        router.push({ name: 'answerAssistant' })
                    })
                    return true
                }
                return false
            }
          // 提问问题
          const submit = async (val, control="true", type="question", params) => {
            //提问时isUserScroll 为false,不是用户操作滚动
            state.isUserScroll = false
              // 禁用时禁止发送
              const isEmptyVal = val?.trim() == '' || val?.replace(/\s/g, '')?.trim() == ''
              if (state.isChating || state.isRecording || (isEmptyVal && (state.page.fileList?.length === 0))) {
                return
              }

              const isNeedToggle = toggleChatModelType(val)
              if (isNeedToggle) {
                return
              }
              

              //大家都在问的提问方式
              let form
              const btnAnswer = (val == 'start' && type == "button_id")
              const isEditHistoryChat = params?.userIndex >= 0 // 是否为编辑历史
              if (!isEditHistoryChat || !state.page.isSingleModelTalk) {
                  form = getFormData(val, control, type, btnAnswer, params)
              }
              
              // 直接与模型对话
              const isSingleModelTalk = state.page.isSingleModelTalk
              if (isSingleModelTalk) {
                  modelChat(val, params)
              //非推流方式聊天和button类提问  0 不推流 1 增量推送 2 全量推送
              } else if(!state.currentModelData.streamType || form?.type == 'button_id'){
                  await httpChat(form, btnAnswer, params)
              } else {//推流方式
                  streamChat(form, params)
              }

              if (!isEditHistoryChat) {
                //   滑动到底部
                scrollToBottom()
                //   清除文件
                state.page.fileList = []
              }
          }
          const httpChat = async (param, btnAnswer) => {
              await questionNewChat(param).then(res=>{
                  if(res.code == 200) {
                      const needPop = !btnAnswer
                      clearTiper(state.chatData, needPop)
                      if(!param.noSave){
                          //noSave为true不返回流水号
                          state.currentChatNo = res.data.chatNo
                      }
                      //快速切换对话时；上一个对话还在pending时做过滤处理
                      if(param.noSave || (state.currentChatNo && state.currentChatNo == res.data.chatNo)){
                          // modelType 1 AI助手 2 通用大模型 3 银行金融助手 4 AI国资助手 5 法务风控助手
                          if([1,5].includes(state.currentModelData.modelType)) {
                              res.data.answer['id'] = res.data.dataId
                              state.chatData.push({type:'bot',answer:res.data.answer})
                          }else if(state.currentModelData.modelType == 2) {
                              state.chatData.push({type:'bot',answer:{message:res.data.answer.message}})
                          }else if(state.currentModelData.modelType == 3){
                              state.chatData.push({type:'bot',answer:{message:{...res.data.answer,id:res.data.dataId}}})
                          }else if(state.currentModelData.modelType == 4){
                              state.chatData.push({type:'bot',answer:{message:res.data.answer}})
                          }
                      }
                  }
              })
          }
          const streamChat = (form, params) => {
              state.btnDisabled = true
              let param = {
                  url: '/api/chat/qa/stream',
                  method: 'post',
                  body: form
              }
              state.sse = new sseService(param, processData, openCallback, closeCallback, params)
              state.sse.send()
          }
          const modelChat = (inputVal, params) => {
              let fileIds
              // 编辑，则使用旧的文件；新对话，使用最新上传的文件
              if (params?.id) {
                  fileIds = params?.fileIds
              }
              else {
                  fileIds = state.page.fileList?.filter(item => item.status === 'success')?.map(item => item.id)
              }
              const form = {
                  botId: state.expandBtnsForm.model,
                  chatNo: state.currentChatNo,
                  editId: params?.id,
                  question: inputVal,
                  fileIds,
                  deepThinkFlag: state.expandBtnsForm.deepThinking,
                  webSearchFlag: state.expandBtnsForm.onlineSearch,
              }
              state.btnDisabled = true
              let param = {
                  url: '/api/chat/qa/bot',
                  method: 'post',
                  body: form
              }
              state.sse = new sseService(param, processData, openCallback, closeCallback, params)
              state.sse.send()
          }
          const openCallback = (response) => {
              if(response.status != 200){
                  //接口报错 清除提示语
                  setErrorMessage(state.chatData, '网络繁忙，请稍后重试')
              }
          }
          const closeCallback = () => {
              state.isChating = false
              state.btnDisabled = false          
              clearTiper(state.chatData)      
          }
          const processData = (evt, customParams) => {
              if(!evt.data){
                  return
              }
              const streamType = getStreamType.value
              const botIndex = customParams?.botIndex || state.chatData.length - 1
              const userIndex = botIndex - 1
  
              state.page.activeUserIndex = userIndex
              state.page.activeBotIndex = botIndex
              
              let data = null
              try {
                  data = JSON.parse(evt.data)
              } catch (error) {
                  console.log('error', error);
                  return
              }
              if(data.code == 500){
                  clearTiper(state.chatData)
                  state.chatData[botIndex].answer.message = data.message
                  state.isChating = false
                  return
              }
  
              // 网页标识符
              if (data.viewType === 1) {
                  state.chatData[botIndex].webContent = data.webContent
                  state.page.activeWebContentIndex = botIndex
                  return
              }
  
              //结束标识符
              if(data.code == 0){
                  //清除等待提示 防止整个过程只有两个包 （开始标识符，结束标识符）
                  clearTiper(state.chatData)
                  state.currentChatNo = data.params.chatNo
                  state.dataId = data.params.dataId
                  state.isChating = false
                  //增量推送
                  state.chatData[botIndex].answer['id'] = state.dataId
                  if(streamType == 1){
                      state.chatData[botIndex].answer.message = state.rawAnswer
                  }else if(streamType == 2){
                      //aoc全量的特定展示顺序
                      if(state.storageWsData?.['quote']){
                          state.chatData[botIndex].answer['quote'] = state.storageWsData['quote']
                      }
                  }
                  return
              }
              //开始标识符
              if(data.code == 1){
                  state.currentChatNo = data.params.chatNo
                  state.dataId = data.params.dataId
                  state.rawAnswer = ''
                  state.isChating = true
                  state.chatData[userIndex].id = data.params.dataId
                  return
              }
              //通用大模型(增量)
              if(streamType == 1){
                  if(!data.response){
                      return
                  }
                  clearTiper(state.chatData)
                  //outputSymbol 展示光标
                  state.rawAnswer = data.sensitive ? data.sensitive : (state.rawAnswer+data.response)
                  //敏感问题包 清空回答
                  if(data.response.includes('::Unsafe!!!')){
                    state.rawAnswer = ''
                  }
                  state.chatData[botIndex].answer.message = state.rawAnswer + state.outputSymbol
              }else if(streamType == 2){
                  clearTiper(state.chatData)
                  state.storageWsData = data
                  //SQL; 运维助手(全量)
                  //请不要像注释一样直接替换,直接替换会导致输出答案时头像频闪
                  //state.chatData[botIndex] = {type:'bot',answer:data}
                  for(let key in data){
                      //quote在流更新完全之后再展示
                      if(key == 'quote'){
                          continue;
                      }else{
                          state.chatData[botIndex].answer[key] = data[key]
                      }
                  }
  
                  const { thinkHead, thinkTail } = getThinkConfig.value
                  
                  let target = state.chatData?.[botIndex]?.answer
                  const isShowThink = target?.response?.[0]?.content?.includes(thinkHead)
                    //展示思考推理
                  if(isShowThink){
                      let text = target?.response?.[0]?.content || ''

                      if(!text){
                          return
                      }
                      //text =  [思考内容, 正文]
                      const result = splitThinkContent(text, thinkHead, thinkTail)
                      target.response[0].content = result[1]
                      target.thinkingMessage = result[0]
                      //已经有正文了, 思考完成
                      if(result[1]){
                          //没有生成思考时间 需要计算
                          if(!target.thinkTime){
                              state.thinkTimeEnd = new Date().getTime()
                              const gap = state.thinkTimeEnd - state.thinkTimeStart
                              target.thinkTime = gap / 1000
                              target.thinkTime = target.thinkTime < 99999 ? target.thinkTime : 0
                          }
                          target.thinkStatus = 'thinked'
                          state.thinkTimeStart = null
                          state.thinkTimeEnd = null
                      }else{
                          state.thinkTimeStart = state.thinkTimeStart ? state.thinkTimeStart : new Date().getTime()
                          target.thinkStatus = 'thinking'
                      }
                    }
                    else {
                        let target = state.chatData?.[botIndex]?.answer
                        let text = target?.response?.[0]?.content || ''
                        
                        if(!text){
                            return
                        }
                        target.response[0].content = text
                  }
              }

              const isEditHistoryChat = customParams?.userIndex >= 0 // 是否为编辑历史
              if (isEditHistoryChat) {
                return
              }

              // 如果是用户手动操作不滚动到底部 输入框输入内容时滚到底部
              if(state.isUserScroll){
                smartScroll()
              }else{
                scrollToBottom()
              }
          }
          const getChatDetail = (id) => {
              const isSingleModelTalk = state.page.isSingleModelTalk
              if (isSingleModelTalk) {
                  getHistoryRecordForBot().then(res=>{
                      if(res.code == 200){
                          state.dialogueData = res.data
                      }
                  })
              }
              else {
                  getHistoryRecord(id).then(res=>{
                      if(res.code == 200){
                          state.dialogueData = res.data
                      }
                  })
              }
          }
          const getData = (isNewTalk) => {
              return new Promise((resolve) => {
                  const chatQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
                  if(chatQuery.chatNo){
                      state.currentChatNo = chatQuery.chatNo
                      state.chatData = []
                      if(getModelId.value)//可能为空
                          getChatDetail(getModelId.value)
                      getHistoryDetail(chatQuery.chatNo).then(res => {
                          res.data.forEach(item=>{
                              // modelType 1 AI助手 2 通用大模型 3 银行金融助手 4 AI国资助手 8 带思考的大模型
                              let fileInfo = null
                              let webContent = null
                              if (item.fileUploadFlag) {
                                  fileInfo = item.fileInfoJson?.map(item2 => {
                                      item2.name = item2.originalName
                                      item2.size = item2.contentLength
                                      item2.targetUrl = item2.fileUrl
                                      item2.status = 'success'
                                      return item2
                                  })
                              }
                              if (item.webSearchFlag) {
                                  webContent = item.webContentJson
                              }
  
                              state.chatData.push({type:'user',answer:{message:item.question.replace('\n', '') , fileInfo }, id: item.id})
                              if([1, 8].includes(getModelType.value)) {
                                  if(!item.answer){
                                      return
                                  }
                                  let answer = JSON.parse(item.answer)
                                  answer.id = item.id
                                  answer.feedbackResult = item.feedbackResult
                                  //开启思考过程
                                  const { thinkHead, thinkTail } = getThinkConfig.value
                                // 获取每条历史的是否需要思考过程
                                  const isShowThink = answer.response?.[0]?.content?.includes(thinkHead)
                                  if(isShowThink){
                                      let text = null
                                      let result = []
                                      if(answer.response){
                                          text = answer.response[0].content
                                          result = splitThinkContent(text, thinkHead, thinkTail)
                                      }else{
                                          //算法报错 返回为空
                                          answer.response = [{type: 'str', content: ''}]
                                          result = [answer.message, '']
                                      }
                                      //text = [思考内容, 正文]
                                      answer.response[0].content = result[1]
                                      answer.thinkingMessage = result[0]
                                      answer.thinkStatus = 'thinked'
                                  }
                                  state.chatData.push({type:'bot',answer: answer, webContent, })
                              }
                              if(getModelType.value == 2) {
                                  state.chatData.push({type:'bot',answer:{message:JSON.parse(item.answer).message, webContent }})
                              }
                              if(getModelType.value == 3 || getModelType.value == 4) {
                                  if(item.answer){
                                      state.chatData.push({type:'bot',answer:{message:{...JSON.parse(item.answer),id:item.id,feedbackResult:item.feedbackResult}}, webContent })
                                  }else{
                                      state.chatData.push({type:'bot',answer:{message:'抱歉，我没能理解您的意思，详细信息请致电人工客服！祝生活愉快！'}, webContent })
                                  }
                              }
                              if(getModelType.value == 5) {
                                  if(item.answer){
                                      state.chatData.push({type:'bot',answer:{...JSON.parse(item.answer), id: item.id, feedbackResult: item.feedbackResult }, webContent })
                                  }else{
                                      state.chatData.push({type:'bot',answer:{message:'抱歉，我没能理解您的意思，详细信息请致电人工客服！祝生活愉快！'}, webContent })
                                  }
                              }
                          })
                          resolve()
                      })
                  }
                  if(chatQuery.modelData) {
                      state.currentModelData = chatQuery.modelData           
                      getChatDetail(getModelId.value)
                      if (!isNewTalk) {
                          state.chatData.push({type:'bot',answer:{message: getWelcome.value}, webContent })
                      }
                      /* 
                          说明 因为会前面两个条件并不互斥 所以callback不能放在外面
                      */
                      if(!chatQuery.chatNo){//用于弹出《大家都在问》的按钮列表
                          resolve()
                      }
                  }
              })
              
          }
          const questionAssociative = () => {
              //通用大模型 通用大模型（思考）两种模型不触发关键词查询
              if(!state.inputText || [2, 8].includes(getModelType.value))//请求为空直接过滤
                  return
              let associativeQuery = {
                  modelId: getModelId.value,
                  keyword: state.inputText,
                  domainList: state.checkList.length ? state.checkList : undefined
              }
              associateWord(associativeQuery).then((res) => {
                  if(res.data){//有可能返回为空
                      state.associativeList = res.data.message
                  }else{
                      state.associativeList = []
                  }
              })
          }
          //防止输入时频繁访问借口
          const debounce = (fn, wait=500) => {
              if(!state.inputText){
                  state.associativeList = []
              }
              clearTimeout(state.timer)
              state.timer = setTimeout(fn, wait)
          }
          const startBtn = () => {
              const chatQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
              //获取推荐问题按钮
              if(state.currentModelData.startButton){
                  submit('start', true, "button_id")
              }
          }
          const chatQueryChange = (query, isNewTalk) => {
              if(state.isChating){
                  ElMessage.warning('正在返回答案中')
                  return
              }
              state.page.activeWebContentIndex = -1
              state.page.fileList = []
              getData(isNewTalk).then(() => {
                  // startBtn()
              })
          }
          const scrollToBottom = () => {
              nextTick(() => {
                const element = chatBoxRef.value
                element.scrollTop = element.scrollHeight;
          	})
          }
          const setupScrollListener = () => {
              const chatWindow = chatBoxRef.value
              if (chatWindow) {
                  chatWindow.addEventListener('scroll', () => {
                        const { scrollTop, scrollHeight, clientHeight } = chatWindow
                        // 判断是否接近底部（距离底部0像素以内视为在底部）
                        state.isUserNearBottom = (scrollHeight - (scrollTop + clientHeight)) <= 0
                        state.lastScrollTop = scrollTop
                        if(state.isUserNearBottom){
                            state.isUserScroll = false
                        }
                    })
              }
          }
          // 智能滚动函数
          const smartScroll = () => {
              nextTick(() => {
                  const chatWindow = chatBoxRef.value
                  if (!chatWindow) return
                  
                  // 如果用户在底部附近或内容高度小于容器高度，自动滚动到底部
                  if (state.isUserNearBottom || chatWindow.scrollHeight <= chatWindow.clientHeight) {
                      chatWindow.scrollTop = chatWindow.scrollHeight
                  }
              })
          }
          watch(()=>state.isUserNearBottom,(newVal, oldVal)=>{
                if(newVal){
                    state.isUserScroll = false
                    scrollToBottom()
                }else {
                    state.isUserScroll = true
                    smartScroll()
                }
          },{deep: true})
          const autoSubmit = () => {
              if (state.sse){
                  if (state.inputText) {
                      submit(state.inputText)
                  }
              } else {
                  setTimeout(() => {
                      autoSubmit()
                  }, 100)
              }
          }
  
          const getDefaultConfig = () => {
              state.checkList = []
              getDefaultDatabase(getModelId.value).then((res) => {
                  state.librartList = res.data
                  res.data.forEach((item) => {
                      item.selected ? state.checkList.push(item.library) : null
                  })
              })
          }
          // 结束语音录制
          const toggleChatingStatus = (status) => {
              state.isChating = status
          }
          const toggleRecordStatus = (status) => {
              // 采集中
              if (status) {
                  state.digital.recordStatus = true
                  state.digital.isShowRecordShadow = true
                  // state.isChating = true
              }
              // 结束
              else {
                  state.digital.isShowRecordShadow = false
                  // state.isChating = false
                  setTimeout(() => {
                      state.digital.recordStatus = false
                  }, 400)
              }
          }
          const voiceToTextResult = ({ status, text }) => {
              if (status === 'ing') {
                  state.inputText = text
                  toggleRecordStatus(true)
              }
              else if (status === 'end') {
                  state.inputText = text
                  toggleRecordStatus(false)
              }
          }
          const shadowHandle = () => {
              ElMessage.warning('正在进行语音输入，请结束语音后操作')
          }
          const fileUploadChange = (file, fileList) => {
            state.page.fileList.push(file)
          }
          const exportChat = (index) => {
            const dom = document.getElementsByClassName('chat-item')?.[index]?.getElementsByClassName('chat-content')?.[0]
            openDownloadDialog({
                fileName: `${state.chatData[index - 1].answer.message}.docx`,
                download: (fileName) => exportTalkToWord(dom, { title: fileName.replace(/\.docx$/i, ''), }),
            })
          }
          // 监听键盘按下
          const handleKeyup = (e) => {
            // 不可发送时，不执行
            if (!isSendable.value) {
                return
            }

            // 按下Enter时，不同时按下shift，才触发发送
            const onlyEnter = e.key === 'Enter' && !e.shiftKey
            if (onlyEnter) {
                submit(state.inputText)
            }
          }
          // 页面不可见时，断开连接，节省性能
          const handleVisibilityChange = (e) => {
              const isPageVisiable = document.visibilityState === 'visible'
              if (isPageVisiable) {
                  //
              }
              else {
                  //
              }
          }
          const toggleWebContent = (index) => {
              state.page.activeWebContentIndex = index
          }
          const initModelInfo = async () => {
              const modelId = state.expandBtnsForm.model
              if (!modelId) {
                  return
              }
              await botDetail(modelId).then(res => {
                  state.page.modelInfo = res.data
              })
          }
          const init = async () => {
              const chatQuery = localStorage.getItem('chatQuery')

            //   有输入内容时默认发送
              const inputText = JSON.parse(chatQuery).inputText || JSON.parse(chatQuery).modelData.inputText
              if(chatQuery && inputText) {
                  state.inputText = inputText
                  // 重置默认发送文本
                  updateDefaultInputText('')
                //   自动发送
                    nextTick(() => {
                      submit(inputText)
                  })
              }
              state.chatData = []
              
              if (state.page.isSingleModelTalk) {
                  getChatDetail()
                  await initModelInfo()
                  setTimeout(() => {
                      addChat(true)
                  }, 1000)
              }
              else {
                  await getData().then(() => {
                      startBtn()
                  })
              }
  
              //知识库下拉框选项
              if (getModelId.value) {
                  store.dispatch('dict/getLawHelperDict', getModelId.value)
                  getDefaultConfig()
              }
              
              state.streamType = state.currentModelData.streamType
              getWatermark().then((res) => {
                  store.commit('user/saveWatermark', res.data)
              })         
          }
          const createPage = () => {
              init()
              scrollToBottom()
              setupScrollListener()
              document.addEventListener("visibilitychange", handleVisibilityChange);
          }
          const destroyPage = () => {
            stopTTS()
            document.removeEventListener("visibilitychange", handleVisibilityChange); // 移除监听
          }
          const handleSubmit = (isClose) => {
            if(isClose){
                closeAnswer()
            }else{
                submit(state.inputText)
            }
          }
          const closeAnswer = () => {
            if(state.loading){
                return
            }
            state.loading = true
            stopChat(state.dataId).then((res) => {
                ElMessage.info('已中断内容')
            }).finally(() => {
                state.loading = false
            })
        }
          onBeforeMount(async() => {
              await store.dispatch('dict/getDict', ['xf_set_tts_version', 'tts_capability']).then(res => {
                  state.tts_version = Number(res[0][0].value)
              })
          })
          onMounted(() => {
              createPage()
          })
          onBeforeUnmount(() => {
            destroyPage()
          })
          return {
              isLaw,
              route,
              store,
              ...toRefs(state),
              submit,
              checkPdf,
              getChatDetail,
              addChat,
              exampleChat,
              onClose,
              childRef,
              feedback,
              debounce,
              questionAssociative,
              dialogOpenHandler,
              chatQueryChange,
              isShowAIDigital,
              voiceToTextResult,
              shadowHandle,
              toggleRecordStatus,
              toggleChatingStatus,
              voiceDictationRef,
              stopASR,
              stopTTS,
              isShowDeepThink,
              getDisabledKeys,
              isShowInputStatus,
              toggleWebContent,
              getModelType,
              getStreamType,
              getThinkConfig,
              getModelId,
              editAsk,
              editAskSubmit,
              copyHandler,
              cancelEditAsk,
              getFileExtension,
              fileSizeFormatter,
              getFileIcon,
              downloadFile,
              getShowExpandBtn,
              uploadFileData,
              fileUploadChange,
              isTTSCapability,
              handleSubmit,
              isWaitingAnswer,
              chatBoxRef,
              isSendable,
              handleKeyup,
              isSupportExtension,
              isExistFailFile,
              exportChat,
              isChatContent,
              reWrite,
              getEvaluateType,
              chatModelType,
              changeChatModel,
              newConversationCB,
          }
      }
  }
  </script>
  
  <style lang="scss" scoped>
  .chat-card-box {
      position: relative;
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      background: #F3F6F9;
      min-height: 100%;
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
            min-height: 100%;
        }
        .chat-list {
            flex: 1;
            width: 852px;
        }
          .introduction{
              color: rgba(56, 77, 107, 1);
              width: 196px;
              font-weight: bold;
              .intro-text{
                  color: #999999;
                  font-size: 13px;
                  font-weight: 400;
              }
          }
          .law_file{
              padding: 10px;
              background-color: #fff;
              max-width: 185px;
              position: fixed;
              z-index: 1;
              left: calc(50% + 470px);
              // right: calc(50% + 420px);
              border-radius: 10px;
              top: 108px;
              :deep(.el-checkbox-group){
                  display: flex;
                  flex-direction: column;
              }
              .el-checkbox{
                  color: #999999;
              }
              :deep(.el-checkbox__input.is-checked+.el-checkbox__label) {
                  color: rgba(56, 77, 107, 1);
              }
          }
          .law-chat-item{
              padding-right: 223px;
          }
          .chat-item {
  
              margin: 0 auto;
              width: 852px;
              // width: 100%;
          }
          .chat-item:last-child{
          //   margin-bottom: 60px;  
          }
      }      
      .footer-box {
          width: 100%;
          position: sticky;
          bottom: 0px;
          padding-top: 10px;
          padding-bottom: 10px;
          // z-index: 10;
          // pointer-events: none;
          // &::after {
          //     content: "";
          //     position: absolute;
          //     top: 0;
          //     left: 0;
          //     width: 100%;
          //     height: 100%;
          //     backdrop-filter: blur(10px);
          //     z-index: 1;
          // }
      }
      
      .chat-footer{
          position: relative;
          padding-left: 54px;
          width: 800px;
          margin: 0 auto;
          // height: 80px;
          z-index: 2;
          .el-textarea__inner {
              padding-right: 80px;
          }
        //   &.law-chat-footer{
        //       left: -111px;
        //   }
      }
    //   .submitBtn {
    //       position: absolute;
    //       bottom: 34px;
    //       width: calc(100% - 54px);
    //   }
  }
  .popover{
      box-sizing: border-box;
      padding: 16px 12px;
      padding-right: 4px;
      width: 350px;
      height: 142px;
      background-color: white;
      position: absolute;
      top: -150px;//  (高度+10px)的负数
      .associative{
          color: rgba(0,0,0,0.85);
          font-size: 15px;
          padding-left: 4px;
          line-height: 22px;
          cursor: pointer;
      }
      .associative:hover{
          background: #EFEFEF;
      }
  
   }
  .popover-content{
      overflow: auto;
      height: 100%;
   }
  .popover-content::-webkit-scrollbar{
      width: 4px;
      max-height: 88px !important;
      border-radius: 4px;
  }
  .popover-content::-webkit-scrollbar-thumb{
      background: #C9CDD4;
  }
  .hiddenDownLoad{
      position:absolute;
      right: 80px;
      top: 81px;
      background: rgb(50,54,57);
      width: 200px;
      height: 50px
  }
  .user,.bot {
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
          background:url('@/assets/img/wangdaomodel/grgchat-user.png');
          background-size: cover;
      }
      img{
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
            font-family: 'PingFangSC-Regular', 'Microsoft YaHei', 'Helvetica Neue', 'Hiragino Sans GB','SimHei', 'Arial', sans-serif;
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
      // .user-config {
      //     position: absolute;
      //     left: calc(100% + 10px);
      //     height: 42px;
      // }
  }
  .user {
      &:hover {
          .user-config {
              opacity: 1;
          }
      }
      .chat-con{
          flex: 1;
          // background-color: transparent;
          text-align: unset;
          .send-content {
              width: max-content;
              max-width: 100%;
              word-break: break-all;


            // font-family: 'SimSun', 'STSong', 'Helvetica Neue', Arial, sans-serif;
            white-space: normal;
            font-weight: 400;
            font-size: 15px;
            // color: #000;
            line-height: 20px;
            font-family: 'PingFangSC-Regular', 'Microsoft YaHei', 'Helvetica Neue', 'Hiragino Sans GB','SimHei', 'Arial', sans-serif;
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
  .bot .chat-con{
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
      background: linear-gradient( 180deg, rgba(249,251,252,0) 0%, #F3F6F9 94%);
  }
  .recording-gif {
      margin-bottom: 100px;
      width: 200px;
  }
  .gray-bg {
      background: #F3F6F9;
  }
  .animate__animated {
      // opacity: 0;
      animation-duration: 1200ms;
  }
  .response-btns {
  
  }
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
      box-shadow: 0px 2px 10px 0px rgba(0,0,0,0.06);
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
        // position: absolute;
        // bottom: 6px;
        // right: 0;
        // width: 100%;
        // width: calc(100% - 54px);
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
    font-family: 'PingFangSC-Regular', 'Microsoft YaHei', 'Helvetica Neue', 'Hiragino Sans GB','SimHei', 'Arial', sans-serif;
    color: #384D6B;
}
:deep .upload-btn {
    &.is-disabled{
        img {
            opacity: 0.3;
        }
        color: rgba(56,77,107,0.18);
        background-color: #f5f7fa !important;
    }
}
.advise-button{
    width: 100%;
    text-align: right;
    border-radius: 2px 2px 2px 2px;
    border: none;
    justify-content: flex-end;
    font-size: 15px;
    line-height: 22px;
    //margin-top: 10px;
    color: rgba(0,0,0,0.85);
}

.model-tab {
    padding-left: 54px;
    .btn {
        margin: 0 8px 12px 0;
        padding: 6px 18px;
        display: inline-flex;
        align-items: center;
        color: #8A8C8E;
        border: 1px solid #D3D8E8;
        background: #fff;
        border-radius: 4px;
        cursor: pointer;

        .icon-logo {
            width: 16px;
            margin-right: 5px;
        }
        &.disabled {
            cursor: not-allowed;
        }
    }

    .active-btn {
        color: var(--primary-color);
    }
}
.ai-desc {
    padding-top: 8px;
    text-align: center;
    font-size: 13px;
    color: #A8ABB2;
    line-height: 18px;
}
</style>
  