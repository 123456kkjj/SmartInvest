<template>
    <div class="container">
        <div class="container-content">
            <div class="upload-card">
                <g-btn-upload class="upload-area" :showFileList="false" :auto-upload="false" :sizeLimitMB="100" acceptType=".doc, .docx, .pdf, .txt" v-model:data="page.fileList"
                @fileChange="fileUploadChange"
            >
                    <template #main>
                        <div class="hero-shell-wrap">
                        <div class="hero-shell">
                            <div class="hero-left">
                                <div class="eyebrow">TENDER&nbsp;DOSSIER&nbsp;/&nbsp;招标文件</div>
                                <div class="title">将招标文件<em>拖拽</em>到此处<br>或点击上传</div>
                                <div class="sub">支持 Word、PDF、TXT 格式，单个文件不超过 15MB</div>
                                <div class="hero-actions">
                                    <div class="select-btn">
                                        <el-icon class="btn-icon"><UploadFilled /></el-icon>
                                        <span>选择文件上传</span>
                                    </div>
                                    <span class="hero-note">信鸽将为你完成 <b>解析 · 抽取 · 成稿</b></span>
                                </div>
                            </div>
                            <div class="hero-right">
                                <svg class="feather-art" viewBox="0 0 360 360" fill="none" aria-hidden="true">
                                    <defs>
                                        <linearGradient id="wingA" x1="20" y1="300" x2="330" y2="30" gradientUnits="userSpaceOnUse">
                                            <stop stop-color="#00795C"/><stop offset=".34" stop-color="#00A97F"/><stop offset=".66" stop-color="#19C6C6"/><stop offset="1" stop-color="#C9A227"/>
                                        </linearGradient>
                                        <linearGradient id="wingB" x1="30" y1="320" x2="330" y2="60" gradientUnits="userSpaceOnUse">
                                            <stop stop-color="#4BE3BF"/><stop offset=".5" stop-color="#00A97F"/><stop offset="1" stop-color="#C9A227"/>
                                        </linearGradient>
                                    </defs>
                                    <path d="M24 300C96 150 204 64 330 34 286 138 224 224 116 276c-38 20-70 30-92 24Z" fill="url(#wingA)" opacity=".18"/>
                                    <path d="M24 318C90 196 200 106 336 70" stroke="url(#wingB)" stroke-width="1.6" stroke-dasharray="4 7" opacity=".65"/>
                                    <path d="M96 286C144 218 202 166 278 124" stroke="url(#wingA)" stroke-width="1.1" opacity=".55"/>
                                    <path d="M132 306C180 242 236 194 306 158" stroke="url(#wingB)" stroke-width="1" opacity=".5"/>
                                    <path d="M196 320C232 272 274 236 326 210" stroke="url(#wingA)" stroke-width="1" opacity=".45"/>
                                    <circle cx="330" cy="70" r="4" fill="#FFC53D" opacity=".8"/>
                                    <circle cx="96" cy="286" r="3" fill="#4BE3BF" opacity=".8"/>
                                </svg>
                                <svg class="hero-pigeon" viewBox="0 0 64 64" fill="none" aria-hidden="true">
                                    <defs>
                                        <linearGradient id="heroBird" x1="8" y1="6" x2="56" y2="56" gradientUnits="userSpaceOnUse">
                                            <stop stop-color="#00795C"/><stop offset=".4" stop-color="#00A97F"/><stop offset=".72" stop-color="#19C6C6"/><stop offset="1" stop-color="#C9A227"/>
                                        </linearGradient>
                                    </defs>
                                    <g stroke="url(#heroBird)" stroke-width="1.1" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M16 7h.01" stroke="#E2552B" stroke-width="2.4"/>
                                        <path d="M3.4 18H12a8 8 0 0 0 8-8V7a4 4 0 0 0-7.28-2.3L2 20"/>
                                        <path d="m20 7 2 .5-2 .5"/>
                                        <path d="M10 18v3"/>
                                        <path d="M14 17.75V21"/>
                                        <path d="M7 18a6 6 0 0 0 3.84-10.61"/>
                                    </g>
                                </svg>
                                <span class="hero-vertical">AIR&nbsp;MAIL&nbsp;·&nbsp;信鸽专递</span>
                                <div class="mission-chip">MISSION&nbsp;01&nbsp;·&nbsp;使命必达</div>
                                <div class="stamp">
                                    <div class="stamp-inner">
                                        <svg class="stamp-pigeon" viewBox="0 0 64 64" fill="none" aria-hidden="true">
                                            <g stroke="#00A97F" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round">
                                                <path d="M16 7h.01" stroke="#E2552B" stroke-width="2.6"/>
                                                <path d="M3.4 18H12a8 8 0 0 0 8-8V7a4 4 0 0 0-7.28-2.3L2 20"/>
                                                <path d="m20 7 2 .5-2 .5"/>
                                                <path d="M10 18v3"/>
                                                <path d="M14 17.75V21"/>
                                                <path d="M7 18a6 6 0 0 0 3.84-10.61"/>
                                            </g>
                                        </svg>
                                        <div class="s-cn">招标文件专递</div>
                                        <div class="s-en">XINGE&nbsp;INTELLIGENT&nbsp;BID</div>
                                        <div class="doc-rule"></div>
                                        <div class="s-val">标</div>
                                        <div class="s-en">CHINA&nbsp;·&nbsp;2026</div>
                                    </div>
                                </div>
                                <div class="postmark">
                                    <div class="pm-in"><b>信鸽智投</b>XINGE&nbsp;·&nbsp;AI<br>使命必达</div>
                                </div>
                            </div>
                        </div>
                        <div class="hero-foot">
                            <span class="foot-label">投递须知</span>
                            <span class="foot-item">支持 DOC / DOCX / PDF / TXT</span>
                            <span class="foot-item">单文件不超过 15MB</span>
                            <span class="foot-item">支持多文件投递</span>
                            <span class="foot-sign">信鸽已就位&nbsp;·&nbsp;使命必达</span>
                        </div>
                        </div>
                    </template>
                </g-btn-upload>
            </div>
            <!-- :closeAction="page.closeAction" dynamicKey="taskId"  前端动态id去掉 -->
            <div class="file-list-wrap">
                <g-analysis-files :action="page.analysisUrl"  showFileCard accept=".doc, .docx, .pdf, .txt" v-model:isUploading="page.isUploadingFile" v-model:data="page.fileList" :useAxiosWithHeaders="true" :apiKey="DifyBidApiKey" ></g-analysis-files>
            </div>
        </div>
        <div class="footer">
            <el-tooltip effect="dark" content="存在正在上传或解析失败文件，请等待或删除后操作" placement="top" :disabled="isSendable">
                <el-button class="next-btn" type="primary" :disabled="!isSendable" @click="nextStep" :loading="page.loading">
                    <span>下一步</span>
                    <svg class="next-bird" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                        <path d="M16 7h.01" stroke="#FFD23F" stroke-width="2.4"/>
                        <path d="M3.4 18H12a8 8 0 0 0 8-8V7a4 4 0 0 0-7.28-2.3L2 20"/>
                        <path d="m20 7 2 .5-2 .5"/>
                        <path d="M10 18v3M14 17.75V21"/>
                        <path d="M7 18a6 6 0 0 0 3.84-10.61"/>
                    </svg>
                </el-button>
            </el-tooltip>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import pageData from './service/step3PageService'
import { writeArticle ,wdConfigDefault,wudaoChatDetail,configPageQuery,runWorkflow ,outlineAgentInfo,requireAgentInfo,towAgentInfo,stepAgentInfo,bidAgentInfo,extractBidTemplate} from './service/api'
import { ElMessageBox, ElMessage } from "element-plus"
import modal , { destroyAllModals } from '@/utils/modal'
import getThemeConfig from '@/theme/index'
import { deepCopy } from '@/utils'
import { outline } from './service/api'
import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sseCopy';
import { toTreeData,toTreeData22,toTreeData3,tileData,toRichText, } from '../../docEditor/service/editor'
import { chatMessages } from './service/messages'
import { getOutLineWorkFlow }from './service/workflow'
import { axiosWithHeaders,DifyApiKey,DifyOutlineApikey,DifyRequireApikey,DifyStepApiKey,DifyApiKeyCon, DifyBidApiKey, userID, DifyKeyApiKey } from '@/utils/header'
import { parseFileWithMineruFull } from './service/mineru'
import localforage from 'localforage'
export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
        step1Form: {
            type: Object,
            default: () => {}
        },
        fileList: {
            type: Array,
            default: () => []
        },
    },
    components: {
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            form: {
                title:'',
                reference: undefined,
                materials: undefined,
                outline: [],

                summary: '', //摘要
                parseText: '', // MinerU 解析出的招标文件全文（markdown），供关键信息抽取/大纲生成使用
                parseBlocks: [], // MinerU content_list 结构化块（标题层级/表格HTML），供"从原文档抽取"精确截取
                tenderFileName: '', // 招标文件原始文件名（含扩展名），docx 时原文 Blob 在 IndexedDB（aiDocTenderFile）
                bidTemplateFile: null as any, // 投标文件模板抽取结果 { fileId, fileName, fileUrl, fullUrl }，fileId 随标书保存上送
                extract: '', // 关键信息抽取结果（第2步写入）
                conversationId:'',// 会话id下个页面用
                messageId:'',////消息唯一 ID
                agentUser:'' //用户标识
            },
            page: {
                loading: false,
                // 上传文件
                isUploadingFile: false,
                limitNum: 1,
                analysisUrl: '/v1/files/upload',//'/manage/sys/file-parser/start', ///app/wd/chat/fileUpload
                closeAction: '/manage/sys/file-parser/stop',
                fileList: [],
            },
            // 当前模型数据，后续可拓展模型
            currentModelData: {
                id:'',
                welcome:'',
                name:''
            }, 
            isAnswerStart: false, // 接口返回数据中 开始出现正文信息（过滤思考中信息）
            isWaitingAnswer: false, // 思考中状态（已发送消息，但接口未返回数据）
            isChatting: false, // 正在聊天中
            currentChatNo: '', // 当前会话号
            messageId: '', // 每条消息的Id
            taskId: '', // 对话消息Id
            chatData: [],  // 聊天信息
            sse: null as sseService | null, // 添加这行
            requireModelData:{
                id:''
            },
            requireData:'',
            workflowRunId:'',//workflow 执行 ID
            outlineAgentInfo:{name:''},
            requireAgentInfo:{name:''}
            
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
            emit('update:fileList', state.page.fileList)
        }, { deep: true })
        watch(() => state.page.fileList, () => {
            updateFormFiles()
        }, { deep: true })

        let isSendable = computed(() => {
            const isExistFail = state.page.fileList?.some(item => item.status === 'fail') // 存在解析失败的文件
            const isUploading = state.page.isUploadingFile
            if (isExistFail || isUploading) {
                return true//false
            }
            else {
                return true
            }
        })
        const getAnalysisFormData = computed(() => {
            return {
                configId: state.currentModelData.id,
            }
        })
        // 获取登陆人id
        const userId = computed(() => {
            return localStorage.getItem("userId")
        })
        // 获取欢迎语
        const getWelcome = computed(() => {
            return state.currentModelData.welcome
        })
        const streamChat = (question,params)=>{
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

            state.form.title =  files[0].fileName;
            // 数据
            let data = {
                conversationId: state.currentChatNo || '',
                query: question,
                userId: userId.value,
                configId: JSON.parse(localStorage.getItem('defaultConfigInfo'))?.id,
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
            // console.log('发送消息开始open---');
            if (response.status != 200) {
                //接口报错 清除提示语
                setErrorMessage(state.chatData, '网络繁忙，请稍后重试')
                ElMessage.warning('网络繁忙，请稍后重试')
                state.chatData[state.chatData.length - 1].answer.message = '网络繁忙，请稍后重试'
                state.isWaitingAnswer = false
                state.isChatting = false
                state.page.loading = false
                destroyAllModals()
            }
        }
       const closeCallback = async() => {
            // await queryRecommendQuestion()
            state.isChatting = false
            // state.btnDisabled = false
            state.isAnswerStart = false
            clearTiper(state.chatData)
            let botIndex = state.chatData.length - 1
            // 处理流结束后，接口answer值为null的情况，抛出提示语'网络繁忙，请稍后重试'+
            console.log(99999999999999);
            
            if (!state.chatData[botIndex].answer.message){
                ElMessage.warning('网络繁忙，请稍后重试')
                state.chatData[botIndex].answer.message = '网络繁忙，请稍后重试'
                state.page.loading = false
                destroyAllModals()
            }else{
                let outLineStr = state.chatData[botIndex].answer.message
                console.log('closeCallback----',state.chatData);
                toTransOutlineData(outLineStr)
            }
        }
        // 处理大纲的数据结构
       const toTransOutlineData = (outStr)=>{
        // 第三种
        // state.form.outline = toTreeData3(outStr);
        // console.log(state.form.outline);
        // 第一种
        //   let temp = toTreeData3(outStr);
        //   let oneArray = tileData([temp[0].children[0]])
        //   oneArray = oneArray.map(item =>`<p>${item.text}</p>`)
        //   state.form.summary = oneArray.join('') //toRichText(oneArray)

        //   const modifiedTemp = [...temp];
        //   modifiedTemp.forEach((item)=>{
        //         item.data.label = state.form.title
        //         item.data.text = state.form.title
        //         item.children.shift()
        //    })
        //   state.form.outline = modifiedTemp
        //   console.log('state.form.outline----',state.form.outline);
        //   console.log('state.form.summary----',state.form.summary);
        // 第四种
         let temp = toTreeData3(String(outStr || ''))
         let oneArray = tileData(temp)
         oneArray = oneArray.map(item =>`<p>${item.text}</p>`)
         // 兜底：解析结果不是 markdown 大纲结构（无 # 标题）时按行保留原文，避免摘要为空
         if (!oneArray.length) {
            oneArray = String(outStr || '').split(/\r?\n/).filter(line => line.trim()).map(line => `<p>${line.trim()}</p>`)
         }
         state.form.summary = oneArray.join('')
          emit('nextStep')
          destroyAllModals()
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
                // console.log('data.data--',data.data);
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
                return
            }
        }
        //处理大纲工作流数据
        const streamRequireChat= (ques,params)=>{
            // 文件
            const files = state.page.fileList?.filter(item => item.status === 'success')?.map(item => {
                const data = {
                fileId: item.data.fileId,
                fileName: item.data.fileName,
                fileUrl: item.data.fileUrl,
                }
                return data
            })
            // 数据
            let data = {
                // conversationId: state.currentChatNo || '',
                query: '提取'+files[0].fileName+'文件的招标要求',
                userId: userId.value,
                configId: state.requireModelData.id,
                files,
            }
            let param = {
                url: '/api/app/wd/chat/sendMsg',
                method: 'post',
                body: data
            }
            state.isWaitingAnswer = true
            state.sse = new sseService(param, processRequireData,openRequireCb, closeRequireCb, params)
            state.sse.send()
        }
        const processRequireData=(evt, customParams)=>{
            if (!evt.data) {
                return
             }
            // 数据开始返回 思考结束isWaitingAnswer为false
            state.isWaitingAnswer = false
            state.isChatting = true
            let data = null
            try {
                data = JSON.parse(evt.data)
            } catch (error) {
                state.isChatting = false
                return
            }
             //开始标识符
             if (data.code == 0) {
                 // 去除ai回答文本 头部的多个 \n换行符
                let answerData = JSON.parse(JSON.stringify(data.data?.answer || '')).replace(/^\n+/g, '')
                if (answerData) {
                    //清除等待提示 防止整个过程只有两个包 （开始标识符，结束标识符）
                    // clearTiper(state.requireData)
                    state.isAnswerStart = true
                    state.requireData = answerData || ''
                }
             }
        }
        const openRequireCb = ()=>{
            console.log('openRequireCb');
        }
        const closeRequireCb = ()=>{
            state.isChatting = false
            state.isAnswerStart = false
            // clearTiper(state.requireData)
            console.log('closeRequireCb----',state.requireData);
            state.form.summary = state.requireData 
        }
        // 执行工作流获取大纲
        const runWorkflows = ()=>{
            let files = []
            state.isWaitingAnswer = true
            files = state.page.fileList.map((item)=>{
                return {
                    type: "document",
                    transfer_method: "local_file",
                    url: item.preview_url,
                    upload_file_id: item.id
                }
            })
            state.form.title =  state.page.fileList[0].name;
            getOutLineWorkFlow({
                onStart: async (params) => {
                    console.log('onStart----'); 
                },
                onPending: async (data) => {
                    // console.log('onPending----',data);
                     state.isWaitingAnswer = false
                     state.isChatting = true
                      if(data.task_id){
                       data.task_id = state.taskId
                    }
                    if(data.workflow_run_id){
                        data.workflow_run_id = state.workflowRunId
                    }
                },
                onEnd: (res) => {
                    // console.log('onEnd----',res);
                    state.isChatting = false
                    state.isAnswerStart = false
                    if(res.data){
                        if(res.data.status === 'succeeded') {// 执行状态:running / succeeded / failed / stopped
                            let outLineStr = res.data.outputs.out
                            state.form.outline = toTreeData3(outLineStr);
                            emit('nextStep')
                            destroyAllModals()
                        }else if(res.data.status === 'failed'){
                            ElMessage.warning(res.data.error||'大纲生成失败，请稍后重试')
                        } else if(res.data.status === 'stopped'){
                            ElMessage.info('工作流已被手动停止')
                        }else if(res.data.status === 'running'){
                            ElMessage.warning('工作流仍在运行中，请稍后查看结果')
                        }else{
                            ElMessage.warning(`未知状态: ${res.data.status}`)
                        }
                    }else{
                        // ElMessage.warning(`未知状态: ${res.data.status}`)
                    }
                     destroyAllModals()
                },
                onError: (error) => {
                    console.log(error);
                    destroyAllModals()
                },
                onFormEmpty: () => {
                     destroyAllModals()
                },
                config: {
                    header: DifyOutlineApikey,
                    url: 'v1/workflows/run',
                    method: 'post',
                    body: {
                        "inputs": {
                            files,
                        },
                        "response_mode": "streaming",
                        "user": state.outlineAgentInfo.name
                    }
                }
            })
        }
        // 执行对话形式获取要求
        const runRequireChat = ()=>{
            console.log('step1------------runRequireChat');
            
            let files = []
            state.isWaitingAnswer = true
            let question = '生成标书要求'
            files = state.page.fileList.map((item)=>{
                return {
                    type: "document",
                    transfer_method: "local_file",
                    url: item.preview_url,
                    upload_file_id: item.id
                }
            })
            state.form.title =  state.page.fileList[0].name;
            chatMessages({
                onStart: async (params) => {
                    console.log('onStart----'); 
                },
                onPending: async (data) => {
                    // console.log('onPending----',data);
                     state.isWaitingAnswer = false
                     state.isChatting = true
                    //  if(data.task_id){
                    //    state.taskId = data.task_id   //任务 ID
                    //  }
                    //  if(data.conversation_id){
                    //     state.currentChatNo = data.conversation_id   //会话 ID
                    //  }
                    //  if(data.message_id){
                    //     state.messageId = data.message_id  //消息唯一 ID
                    //  }
                    //  if(data.workflow_run_id){
                    //     state.workflowRunId = data.workflow_run_id//工作流 ID
                    //  }
                },
                onEnd: (res) => {
                    // console.log('onEnd----',res);
                    state.isChatting = false
                    state.isAnswerStart = false
                    if(res.data){
                        if(res.data.status === 'succeeded') {// 执行状态:running / succeeded / failed / stopped
                            let outsData = res.data.outputs.answer;
                            console.log('摘要----',outsData);
                            // toTransOutlineData(outsData)
                        }else if(res.data.status === 'failed'){
                            ElMessage.warning(res.data.error||'大纲生成失败，请稍后重试')
                        } else if(res.data.status === 'stopped'){
                            ElMessage.info('工作流已被手动停止')
                        }else if(res.data.status === 'running'){
                            ElMessage.warning('工作流仍在运行中，请稍后查看结果')
                        }else{
                            ElMessage.warning(`未知状态: ${res.data.status}`)
                        }
                    }else{
                        ElMessage.warning(`未知状态`)
                    }
                    //  destroyAllModals()
                },
                onError: (error) => {
                    console.log('000',error);
                    ElMessage.warning('网络繁忙，请稍后重试')
                    // destroyAllModals()
                },
                onClose: (data) => {
                    console.log('onClose----');
                    // destroyAllModals()
                },
                config: {
                    header: DifyKeyApiKey,
                    url: '/v1/chat-messages',
                    method: 'post',
                    body: {
                        "inputs": {
                            files,
                        },
                        "response_mode": "streaming",
                        "user": state.requireAgentInfo.name,
                        "query": question,
                    }
                }
            })
        }
        //发送消息
        const runChatMessage = ()=>{
            console.log(11111111);
            
            let files = []
            state.isWaitingAnswer = true
            let question = '生成大纲和要求'
            files = state.page.fileList.map((item)=>{
                return {
                    type: "document",
                    transfer_method: "local_file",
                    url: item.preview_url,
                    upload_file_id: item.id
                }
            })
            state.form.title =  state.page.fileList[0].name;
            chatMessages({
                onStart: async (params) => {
                    console.log('onStart----'); 
                },
                onPending: async (data) => {
                    // console.log('onPending----',data);
                     state.isWaitingAnswer = false
                     state.isChatting = true
                     if(data.task_id){
                       state.taskId = data.task_id   //任务 ID
                     }
                     if(data.conversation_id){
                        state.currentChatNo = data.conversation_id   //会话 ID
                     }
                     if(data.message_id){
                        state.messageId = data.message_id  //消息唯一 ID
                     }
                     if(data.workflow_run_id){
                        state.workflowRunId = data.workflow_run_id//工作流 ID
                     }
                },
                onEnd: (res) => {
                    console.log('onEnd----',res);
                    state.isChatting = false
                    state.isAnswerStart = false
                    if(res.data){
                        if(res.data.status === 'succeeded') {// 执行状态:running / succeeded / failed / stopped
                            let outsData = res.data.outputs.answer;
                            toTransOutlineData(outsData)
                        }else if(res.data.status === 'failed'){
                            ElMessage.warning(res.data.error||'大纲生成失败，请稍后重试')
                        } else if(res.data.status === 'stopped'){
                            ElMessage.info('工作流已被手动停止')
                        }else if(res.data.status === 'running'){
                            ElMessage.warning('工作流仍在运行中，请稍后查看结果')
                        }else{
                            ElMessage.warning(`未知状态: ${res.data.status}`)
                        }
                    }else{
                        ElMessage.warning(`未知状态`)
                    }
                     destroyAllModals()
                },
                onError: (error) => {
                    console.log(error);
                    ElMessage.warning(error.message || '网络繁忙，请稍后重试')
                    destroyAllModals()
                },
                onClose: (data) => {
                    console.log('onClose----');
                     destroyAllModals()
                },
                config: {
                    header: DifyKeyApiKey,
                    url: '/v1/chat-messages',
                    method: 'post',
                    body: {
                        "inputs": {
                            files,
                        },
                        "response_mode": "streaming",
                        "user": state.currentModelData.name || userID,
                         "query": question,
                    }
                }
            })
        }
        //发送消息-先获取摘要
        const getChatMessage = ()=>{
            console.log(222121);

            state.isWaitingAnswer = true
            let question = '生成要求'
            let selectKey = '摘要'
            // 标书解析应用的文件入参：file_input（Array[File] 文件列表变量，upload_file_id 需为该应用下上传的 id）
            const successFile = state.page.fileList.find((item) => item.status === 'success') || state.page.fileList[0]
            const fileInput = [{
                type: "document",
                transfer_method: "local_file",
                upload_file_id: successFile?.id
            }]
            state.form.title =  state.page.fileList[0].name;
            chatMessages({
                onStart: async (params) => {
                    // console.log('onStart----'); 
                },
                onPending: async (data) => {
                    // console.log('onPending----',data);
                     state.isWaitingAnswer = false
                     state.isChatting = true
                     if(data.task_id){
                       state.taskId = data.task_id   //任务 ID
                     }
                     if(data.conversation_id){
                        state.currentChatNo = data.conversation_id   //会话 ID
                        state.form.conversationId = data.conversation_id
                     }
                     if(data.message_id){
                        state.messageId = data.message_id  //消息唯一 ID
                        state.form.messageId = data.message_id
                     }
                     if(data.workflow_run_id){
                        state.workflowRunId = data.workflow_run_id//工作流 ID
                     }
                },
                onEnd: (res) => {
                    console.log('onEnd----', res);
                    state.isChatting = false
                    state.isAnswerStart = false
                    try {
                        if(res.data){
                            if(res.data.status === 'succeeded') {// 执行状态:running / succeeded / failed / stopped
                                console.log('标书解析返回 outputs:', res.data.outputs)
                                let outsData = res.data.outputs?.text;
                                // 工作流输出 text 为数组（每个文件一个元素），拼接为字符串
                                if (Array.isArray(outsData)) {
                                    outsData = outsData.join('\n\n')
                                }
                                if (!outsData || !String(outsData).trim()) {
                                    // 解析成功但内容为空时按失败处理，避免生成空大纲
                                    console.warn('标书解析结果为空，outputs:', res.data.outputs)
                                    ElMessage.warning('未解析到文件内容，请重试')
                                    state.page.isUploadingFile = true
                                    return
                                }
                                toTransOutlineData(outsData)
                            }else if(res.data.status === 'failed'){
                                ElMessage.warning('生成异常，请重新生成')//res.data.error||
                                state.page.isUploadingFile = true
                            } else if(res.data.status === 'stopped'){
                                ElMessage.info('工作流已被手动停止')
                            }else if(res.data.status === 'running'){
                                ElMessage.warning('工作流仍在运行中，请稍后查看结果')
                            }else{
                                ElMessage.warning(`未知状态: ${res.data.status}`)
                            }
                        }else{
                            ElMessage.warning(`未知状态`)
                        }
                    } catch (e) {
                        // 结果处理异常时也要关闭加载弹窗，避免一直停留在"招标文件解析中"
                        console.error('标书解析结果处理失败', e)
                        ElMessage.warning('标书解析结果处理失败，请重试')
                    } finally {
                        destroyAllModals()
                    }
                },
                onError: (error) => {
                    console.log(error);
                    // ElMessage.warning('网络繁忙，请稍后重试')
                    destroyAllModals()
                },
                onClose: (data) => {
                    // console.log('onClose----');
                     destroyAllModals()
                },
                config: {
                    header: DifyBidApiKey,
                    url: 'v1/workflows/run',
                    method: 'post',
                    body: {
                        "inputs": {
                            file_input: fileInput,
                        },
                        "response_mode": "streaming",
                        "user": state.currentModelData.name || userID
                    }
                }
                // config: {
                //     header: DifyBidApiKey,
                //     url: '/v1/chat-messages',
                //     method: 'post',
                //     body: {
                //         // conversation_id:'',
                //         // parent_message_id:null,
                //         "response_mode": "streaming",
                //         "user": state.currentModelData.name || userID,
                //         "query": question,
                //          files:files,
                //          "inputs": {
                //             "select": selectKey
                //         },
                //     }
                // }
            })
        }
        // 招标文件原文（docx）存入 IndexedDB：供"从原文档抽取"用 docx-preview 渲染带样式 HTML
        //（MinerU/OCR 路径不保留样式）。业务文件服务无简单上传端点（仅分片上传），故不占用后端接口
        const saveTenderFile = (raw: File) => {
            const meta = { name: raw.name, size: raw.size, lastModified: raw.lastModified }
            localforage.setItem('aiDocTenderFile', { meta, blob: raw })
                .catch(e => console.warn('[styled-extract] 招标文件原文存入 IndexedDB 失败，带样式抽取不可用', e))
        }
        // 使用 MinerU 解析招标文件（异步任务 + 轮询），返回 markdown 文本后生成大纲
        const parseBidFile = async () => {
            try {
                const successFile = state.page.fileList.find((item) => item.status === 'success') || state.page.fileList[0]
                if (!successFile?.raw) {
                    ElMessage.warning('文件异常，请重新上传')
                    state.page.loading = false
                    destroyAllModals()
                    return
                }
                state.form.title = successFile.name
                state.form.tenderFileName = successFile.name
                if (/\.docx$/i.test(successFile.name)) saveTenderFile(successFile.raw)
                const parsed = await parseFileWithMineruFull(successFile.raw)
                if (!parsed.markdown || !String(parsed.markdown).trim()) {
                    ElMessage.warning('未解析到文件内容，请重试')
                    state.page.loading = false
                    destroyAllModals()
                    return
                }
                // 保留解析全文与结构化块供后续步骤使用；重新解析时清空旧的关键信息抽取结果，避免沿用旧文件的结果
                state.form.parseText = parsed.markdown
                state.form.parseBlocks = parsed.contentList || [] // content_list 结构化块，供"从原文档抽取"按标题层级精确截取
                state.form.extract = ''
                // 投标文件模板抽取（独立调用，失败不阻断主流程）：结果存入表单随标书流转，fileId 保存标书时上送
                extractBidTemplate(successFile.raw).then((res: any) => {
                    state.form.bidTemplateFile = res?.data || null
                    console.log('[extractBidTemplate] 投标文件模板----', state.form.bidTemplateFile)
                }).catch(e => {
                    state.form.bidTemplateFile = null
                    console.warn('[extractBidTemplate] 投标文件模板抽取失败（不影响主流程）', e)
                })
                // MinerU 解析结果调试入口：控制台日志 + window 全局引用，供核对解析全文/标题层级
                console.log('[mineru] 解析全文----', parsed.markdown)
                console.log('[mineru] 结构化块----', parsed.contentList)
                ;(window as any).__mineruParse = { markdown: parsed.markdown, contentList: parsed.contentList }
                toTransOutlineData(parsed.markdown)
            } catch (error: any) {
                console.error('招标文件解析失败', error)
                ElMessage.warning(error?.message || '招标文件解析失败，请重试')
                state.page.loading = false
                destroyAllModals()
            }
        }
        const createOutline = (params) => {
            state.page.loading = true

             modal({
                 title: '提示',
                 time: 10000,
                 tips: '招标文件解析中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
             })
            
            let val = '提取招标文件的招标要求，并写出投标文件的大纲' //对话输入的问题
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
            state.chatData.push({ type: 'bot', answer: { message: '', thinkingMessage: '', thinkStatus: '', articleInfoList: '' } })

            setTiper(state.chatData)
            // MinerU 解析招标文件
            parseBidFile()
            // 发送消息--第四种
            //  emit('nextStep')
            // getChatMessage()
            // 发送消息--第一种
            // runChatMessage()
            // 执行工作流--第二种
            // runWorkflows()
            // runRequireChat()
            // 悟道流式接口请求--第三种
            // streamChat(val, params)
            // 流式接口请求-提取招标要求 
            // streamRequireChat('提取船舶招标文件的招标要求',{}) 
            // outline(state.form).then(res => {
            //     state.form.outline = res.data.response
            //     emit('nextStep')
            // }).finally(() => {
            //     state.page.loading = false
            //     destroyAllModals()
            // })
        }
        const nextStep = () => {
            if(state.page.fileList.length >0){
                createOutline({})
                // emit('nextStep')
            }else{
                 ElMessage.error('请先上传文件')
            }
        }
        const initData = () => {
            // raw File/Blob 不能被 cloneDeep 复制（会变成空对象），先暂存引用再还原
            const raws = (prop.fileList || []).map((item: any) => (item?.raw instanceof Blob ? item.raw : null))
            ;(state as any).form = JSON.parse(JSON.stringify(prop.data))
            state.page.fileList = deepCopy(prop.fileList)
            state.page.fileList.forEach((item, i) => {
                if (raws[i]) item.raw = raws[i]
            })

            emit('update:isChangeStep', false)
        }
        const updateFormFiles = () => {
            // 文件来源于素材库
            const isAssetsFile = state.page.fileList?.filter(item => item.status === 'success')?.[0]?.fileSource === 'assets'
            // 文件ids
            const successFileIds = state.page.fileList?.filter(item => item.status === 'success')?.map(item => item.id)

            state.form.reference = undefined
            state.form.materials = undefined
            
            if (isAssetsFile) {
                state.form.materials = successFileIds
            }
            else {
                state.form.reference = successFileIds
            }
        }
          const toUplaodFile = async () => {
            let url = '/v1/files/upload'
            const formData = new FormData();
            let file = state.page.fileList[0].raw
            formData.append('file', file);
            const res = await axiosWithHeaders({
                    headers:{
                        Authorization: DifyBidApiKey,
                        'Content-Type': 'multipart/form-data'
                    },
                    url: url,
                    method: 'POST',
                    data: formData
                })
             let temRes = []
             temRes.push({
                type: "document",
                transfer_method: "local_file",
                url: res.data.preview_url || '',
                upload_file_id: res.data.id})
            sessionStorage.setItem('aiDocFile', JSON.stringify(temRes))
        }
        const fileUploadChange = (file, fileList) => {
            // 个数限制
            // if ((state.page.limitNum >= 0) && (state.page.fileList?.length >= state.page.limitNum)) {
            //     ElMessageBox.confirm(`最多只能上传${state.page.limitNum}个文件`)
            //     return
            // }
           
            state.page.fileList.push(file)

            // 只限定1个
            // state.page.fileList = [file]
            //上传文件获取id-生成标书内容用到
            toUplaodFile()
        }
        const assetsChoose = () => {
            modal({
                chooseType: 'single',
                component: () =>import("./assetsChoose/index.vue"),
                submit: (selections) => {
                    const files = selections.map(item => {
                        return {
                            id: item.id,
                            name: item.fileName,
                            status: 'success',
                            targetUrl: item.url,
                            size: item.materialSize,
                            data: item,
                            fileSource: 'assets', // 文件来源：素材库
                        }
                    })
                    state.page.fileList = files
                }
            })
        }
        const getDefaultConfig = async() =>{
            // 获取dify 应用基本信息（招标文件解析应用）
             await bidAgentInfo().then(res=>{
                state.currentModelData = res.data
                state.form.agentUser = res.data.name
            }).catch(err => {
                console.warn('获取招标文件解析应用信息失败，user 使用兜底值', err)
            })
            // await towAgentInfo().then(res=>{
            //     state.currentModelData = res.data
            // })
            // await outlineAgentInfo().then(res=>{
            //     state.outlineAgentInfo = res.data
            // })
            // await requireAgentInfo().then(res=>{
            //     state.requireAgentInfo = res.data
            // })
            // await wdConfigDefault().then(res=>{
            //     state.currentModelData = {
            //     ...res.data,
            //     welcome: res.data?.welcomeMsg || '您好，我是问答助手，根据私域或开放域知识库进行问答，支持知识溯源。'
            //     }
            // })
        }
        const getData = ()=>{
            return new Promise((resolve) => {
                 const chatQuery = JSON.parse(localStorage.getItem('chatQueryAssistant') || '{}')
                 // 首页输入框内带入问题的新建对话
                // if (chatQuery && chatQuery.question) {
                //     // state.inputText = chatQuery.question
                //     localStorage.setItem('chatQueryAssistant', JSON.stringify({}))
                //     //   自动发送
                //     // nextTick(() => {
                //     //     state.chatData.push({ type: 'bot', answer: { message: getWelcome.value } })
                //     //     submit(chatQuery.question)
                //     // })
                // }
                // 本地缓存localStorage 有记录正在浏览的会话号
                if (chatQuery.chatNo) {
                     state.currentChatNo = chatQuery.chatNo
                     state.messageId = ''
                     state.chatData = []
                     let params = {
                        conversationId: chatQuery.chatNo,
                        configId: JSON.parse(localStorage.getItem('defaultConfigInfo')).id,
                        limit: 1 //	请求数量，1-100，默认20  只展示1条
                     }
                    //获取会话详情
                    wudaoChatDetail(params).then((res:any) => {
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
                                console.log('详情数据----',state.chatData);
                                // state.page.fileList = state.chatData[1].answer.fileInfo;
                                // scrollWebPage()
                            })
                         }
                    }).finally(async () => {
                        // await queryRecommendQuestion()
                        // scrollToBottom()
                    })
                }
            })
        }
        const getRequire = async() =>{
        
            // await configPageQuery({pageNo:1,pageSize:20}).then((res:any)=>{
            //     let configData = res?.records?.find(item=>item.appid === '1753')
            //     state.requireModelData = {
            //     ...configData,
            //     }
            // })
        }
        const init = async()=>{
             // 获取大纲工作流配置
            await getDefaultConfig()
            // await getRequire()
           
            // 获取悟道会话详情数据
            // await getData()
           
        }
        onMounted(() => {
            init()
            initData()
        })
        return {
            ...toRefs(state),
            pageData,
            nextStep,
            formRef,
            fileUploadChange,
            isSendable,
            assetsChoose,
            getThemeConfig,
            getAnalysisFormData,
            getDefaultConfig,
            streamChat,
            init,
            getData,
            getWelcome,
            toTransOutlineData,
            getRequire,
            streamRequireChat,
            processRequireData,
            closeRequireCb,
            openRequireCb,
            runWorkflows,
            runChatMessage,
            runRequireChat,
            getChatMessage,
            toUplaodFile,
            DifyBidApiKey
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    width: 100%;
    margin: 0 auto;
    box-sizing: border-box;
}
.container-content {
    width: calc(100% - 24px);
    background: #F5F7FB;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px 12px 12px 12px;
    border: 1px solid #EFF0F3;
    padding: 15px 13px;

}
// 上传卡片：虚线边框 + 文件夹插画背景
.upload-card {
    width: 100%;
    aspect-ratio: 2390 / 730;
    // border: 1px dashed #B9CFF5;
    border-radius: 16px;
    background: url('@/assets/img/aiDoc/tender/upload_bg.png') no-repeat center center;
    background-size: 100% 100%;
    overflow: hidden;
}
.upload-area {
    width: 100%;
    height: 100%;
    :deep(.el-upload) {
        width: 100%;
        height: 100%;
        display: flex;
        align-items: flex-end;
        justify-content: center;
        cursor: pointer;
    }
}
.upload-main {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding-bottom: 4%;
    .title {
        font-size: 20px;
        font-weight: 500;
        color: #262449;
        line-height: 22px;
    }
    .sub {
        margin-top: 6px;
        font-size: 13px;
        color: #888AA8;
        line-height: 12px;
    }
    .select-btn {
        margin-top: 20px;
        display: flex;
        align-items: center;
        height: 44px;
        padding: 0 32px;
        background: #2B6CF6;
        border-radius: 8px;
        font-size: 16px;
        color: #FFFFFF;
        .btn-icon {
            margin-right: 6px;
            font-size: 18px;
        }
    }
}
// 已上传文件卡片：白色描边小卡片
.file-list-wrap {
    margin-top: 16px;
    :deep(.file-box) {
        width: auto;
        min-width: 200px;
        padding: 10px 16px;
        background: #FFFFFF;
        border: 1px solid #E5EAF3;
        border-radius: 8px;
    }
    :deep(.file-name) {
        font-weight: 500;
        color: #1D2129;
    }
    :deep(.file-desc) {
        color: #86909C;
    }
    :deep(.del) {
        position: static;
        margin-left: 12px;
        color: #C4C9D4 !important;
    }
    :deep(.shadow) {
        border-radius: 8px;
    }
}
.footer {
    display: flex;
    justify-content: center;
    margin: 48px 0 0px;
    .next-btn {
        width: 140px;
        height: 40px;
        border-radius: 8px;
        font-size: 15px;
        .next-icon {
            margin-left: 4px;
        }
    }
}
/* ===== 信鸽智投 · 招标文件投递页 ===== */
.container-content {
    width: calc(100% - 24px);
    background: transparent;
    box-shadow: none;
    border: none;
    padding: 0;
}
.upload-card {
    width: 100%;
    height: clamp(400px, 48vh, 530px);
    aspect-ratio: auto;
    border-radius: 24px;
    background: linear-gradient(180deg, #FFFFFF 0%, #FBFFFD 100%);
    border: 1px solid #D8EEE7;
    box-shadow: 0 34px 60px -46px rgba(7, 86, 66, .55), inset 0 0 0 1px rgba(201, 162, 39, .08);
    overflow: hidden;
    position: relative;
    &::before {
        content: "";
        position: absolute;
        left: 0;
        right: 0;
        top: 0;
        height: 4px;
        z-index: 4;
        background: linear-gradient(90deg, #00795C 0%, #00A97F 18%, #4BE3BF 36%, #E8C36A 58%, #C9A227 76%, #E2552B 100%);
    }
    &::after {
        content: "";
        position: absolute;
        inset: 14px;
        border: 1px dashed rgba(0, 169, 127, .22);
        border-radius: 17px;
        pointer-events: none;
        z-index: 1;
    }
}
.upload-area {
    width: 100%;
    height: 100%;
    :deep(.el-upload) {
        width: 100%;
        height: 100%;
        display: flex;
        align-items: stretch;
        justify-content: stretch;
        cursor: pointer;
    }
}
.hero-shell-wrap {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    min-height: 0;
}
.hero-shell {
    position: relative;
    z-index: 2;
    width: 100%;
    flex: 1;
    min-width: 0;
    min-height: 0;
    display: flex;
}
.hero-foot {
    flex-shrink: 0;
    height: 62px;
    display: flex;
    align-items: center;
    gap: 26px;
    padding: 0 48px;
    box-sizing: border-box;
    border-top: 1px dashed #D8EEE7;
    background: linear-gradient(90deg, rgba(242, 253, 249, .82), rgba(255, 251, 242, .6));
    font-size: 11px;
    color: #5A7B73;
    position: relative;
    z-index: 3;
    .foot-label {
        font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
        font-size: 10px;
        letter-spacing: .14em;
        color: #00795C;
        font-weight: 700;
        flex-shrink: 0;
    }
    .foot-item {
        display: inline-flex;
        align-items: center;
        gap: 7px;
        white-space: nowrap;
        &::before {
            content: "";
            width: 5px;
            height: 5px;
            border-radius: 50%;
            background: #00A97F;
            box-shadow: 0 0 0 3px rgba(0, 169, 127, .08);
        }
    }
    .foot-sign {
        margin-left: auto;
        font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
        font-size: 10px;
        letter-spacing: .14em;
        color: #A0BDB4;
        white-space: nowrap;
    }
}
.hero-left {
    flex: 1.15;
    min-width: 0;
    padding: 44px 52px 38px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    position: relative;
    z-index: 3;
    .eyebrow {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 10px;
        letter-spacing: .28em;
        color: #00795C;
        font-weight: 600;
    }
    .eyebrow::before {
        content: "";
        width: 30px;
        height: 2px;
        border-radius: 2px;
        background: linear-gradient(90deg, #00795C, #00A97F 55%, #C9A227);
    }
    .title {
        margin-top: 18px;
        font-family: "PingFang SC", "HarmonyOS Sans SC", "Microsoft YaHei", sans-serif;
        font-size: 38px;
        line-height: 1.36;
        font-weight: 800;
        letter-spacing: -.015em;
        color: #0B2A24;
        max-width: 680px;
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
            left: 2px;
            right: 2px;
            bottom: 1px;
            height: 5px;
            border-radius: 4px;
            background: linear-gradient(90deg, #E2552B, #FFC53D 55%, #C9A227);
            opacity: .85;
            z-index: -1;
        }
    }
    .sub {
        margin-top: 14px;
        font-size: 14px;
        color: #5A7B73;
        letter-spacing: .02em;
        line-height: 1.6;
    }
    .hero-actions {
        margin-top: 30px;
        display: flex;
        align-items: center;
        gap: 18px;
        flex-wrap: wrap;
    }
    .select-btn {
        margin-top: 0;
        height: 50px;
        padding: 0 28px;
        display: inline-flex;
        align-items: center;
        background: linear-gradient(120deg, #00795C 0%, #00A97F 46%, #19C6C6 100%);
        border-radius: 14px;
        font-size: 13.5px;
        font-weight: 600;
        letter-spacing: .06em;
        color: #FFFFFF;
        box-shadow: inset 0 1px 0 rgba(255, 255, 255, .45), inset 0 0 0 1px rgba(232, 195, 106, .22), 0 18px 30px -16px rgba(0, 121, 92, .55);
        transition: transform .2s, box-shadow .2s;
        &:hover {
            transform: translateY(-1px);
            box-shadow: inset 0 1px 0 rgba(255, 255, 255, .5), 0 22px 36px -16px rgba(0, 121, 92, .65);
        }
        .btn-icon {
            margin-right: 8px;
            font-size: 17px;
        }
    }
    .hero-note {
        font-size: 10.5px;
        letter-spacing: .04em;
        color: #8AA9A0;
        b {
            color: #E2552B;
            font-weight: 600;
        }
    }
}
.hero-right {
    flex: .85;
    min-width: 0;
    position: relative;
    border-left: 1px dashed #D8EEE7;
    background:
        radial-gradient(70% 60% at 56% 34%, rgba(75, 227, 191, .2), transparent 70%),
        radial-gradient(60% 50% at 84% 86%, rgba(255, 197, 61, .16), transparent 70%),
        radial-gradient(50% 50% at 20% 90%, rgba(25, 198, 198, .12), transparent 70%),
        #FBFFFD;
    display: grid;
    place-items: center;
    overflow: hidden;
    &::before {
        content: "";
        position: absolute;
        width: 380px;
        height: 380px;
        border-radius: 50%;
        background: radial-gradient(circle, rgba(75, 227, 191, .28) 0%, rgba(75, 227, 191, 0) 66%);
        filter: blur(4px);
        z-index: 0;
    }
    &::after {
        content: "";
        position: absolute;
        right: 18px;
        top: 48px;
        width: 300px;
        height: 300px;
        border-radius: 50%;
        border: 1px solid rgba(201, 162, 39, .22);
        box-shadow: 0 0 0 22px rgba(201, 162, 39, .025);
        z-index: 0;
        pointer-events: none;
    }
}
.feather-art {
    position: absolute;
    right: -36px;
    top: -18px;
    width: 390px;
    height: 390px;
    z-index: 0;
    pointer-events: none;
}
.hero-pigeon {
    position: absolute;
    left: 18px;
    top: 84px;
    width: 350px;
    height: 350px;
    opacity: .26;
    z-index: 0;
    pointer-events: none;
}
.hero-vertical {
    position: absolute;
    right: 20px;
    top: 50%;
    transform: translateY(-50%);
    writing-mode: vertical-rl;
    font-size: 9px;
    letter-spacing: .42em;
    color: #00A97F;
    opacity: .8;
    z-index: 2;
}
.mission-chip {
    position: absolute;
    left: 28px;
    bottom: 28px;
    z-index: 4;
    display: inline-flex;
    align-items: center;
    gap: 8px;
    height: 28px;
    padding: 0 12px;
    border-radius: 100px;
    background: linear-gradient(180deg, rgba(255, 255, 255, .94), rgba(255, 251, 242, .88));
    border: 1px solid #E6D6A8;
    box-shadow: 0 10px 22px -18px rgba(80, 60, 10, .35);
    font-size: 9px;
    letter-spacing: .16em;
    color: #6B5A2A;
    backdrop-filter: blur(6px);
    &::before {
        content: "";
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background: linear-gradient(135deg, #C9A227, #FFC53D);
        box-shadow: 0 0 0 3px rgba(201, 162, 39, .14);
    }
}
.stamp {
    position: relative;
    z-index: 2;
    width: 240px;
    height: 300px;
    background: rgba(255, 255, 255, .92);
    border: 1px solid #E6D6A8;
    border-radius: 20px;
    padding: 12px;
    transform: rotate(-3deg);
    box-shadow: 0 30px 54px -28px rgba(0, 105, 80, .38), 0 0 0 8px rgba(255, 255, 255, .5), 0 0 0 9px rgba(201, 162, 39, .16);
    backdrop-filter: blur(6px);
    &::before {
        content: "";
        position: absolute;
        inset: 7px;
        border: 1px dashed rgba(201, 162, 39, .38);
        border-radius: 14px;
        pointer-events: none;
    }
    &::after {
        content: "";
        position: absolute;
        inset: 0;
        border-radius: 20px;
        background: linear-gradient(115deg, transparent 34%, rgba(255, 255, 255, .55) 48%, transparent 62%);
        pointer-events: none;
        mix-blend-mode: screen;
    }
}
.stamp-inner {
    width: 100%;
    height: 100%;
    border-radius: 13px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 9px;
    background: linear-gradient(180deg, #FFFFFF 0%, #F7FDF9 100%);
    position: relative;
    z-index: 1;
}
.stamp-pigeon {
    width: 108px;
    height: 108px;
}
.s-cn {
    font-size: 15px;
    font-weight: 700;
    letter-spacing: .26em;
    color: #123A32;
    padding-left: .26em;
}
.s-en {
    font-size: 7.5px;
    letter-spacing: .24em;
    color: #00A97F;
    padding-left: .24em;
}
.s-val {
    font-size: 30px;
    font-weight: 800;
    line-height: 1;
    background: linear-gradient(120deg, #00795C 0%, #00A97F 52%, #19C6C6 100%);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
}
.doc-rule {
    width: 64px;
    height: 1px;
    background: linear-gradient(90deg, transparent, #C9A227, transparent);
}
.postmark {
    position: absolute;
    right: 44px;
    bottom: 44px;
    width: 128px;
    height: 128px;
    border: 1.5px solid rgba(201, 162, 39, .62);
    border-radius: 50%;
    color: #00795C;
    display: grid;
    place-items: center;
    transform: rotate(-13deg);
    background: rgba(255, 255, 255, .78);
    box-shadow: inset 0 0 0 4px rgba(255, 255, 255, .82), inset 0 0 0 5px rgba(201, 162, 39, .22), 0 16px 28px -22px rgba(0, 105, 80, .5);
    z-index: 4;
    &::before {
        content: "";
        position: absolute;
        left: -34px;
        top: 50%;
        width: 30px;
        height: 18px;
        background: repeating-linear-gradient(180deg, transparent 0 3px, rgba(201, 162, 39, .4) 3px 4px);
    }
    .pm-in {
        text-align: center;
        font-size: 8px;
        letter-spacing: .14em;
        line-height: 1.8;
        b {
            display: block;
            font-size: 14px;
            letter-spacing: .06em;
            font-weight: 700;
        }
    }
}
.file-list-wrap {
    margin-top: 14px;
    :deep(.file-list-box) {
        flex-direction: column;
        flex-wrap: nowrap;
        gap: 8px;
        max-height: none;
        overflow: visible;
        padding-top: 0;
        margin-top: 0;
    }
    :deep(.file-box) {
        width: 100%;
        min-width: 0;
        height: 56px;
        padding: 0 16px;
        background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
        border: 1px solid #D8EEE7;
        border-radius: 14px;
        box-shadow: 0 1px 0 rgba(255, 255, 255, .95) inset, 0 18px 30px -28px rgba(7, 86, 66, .4);
        align-items: center;
    }
    :deep(.file-icon) {
        width: 32px !important;
        height: 36px !important;
        margin-right: 12px;
    }
    :deep(.file-name) {
        max-width: none;
        font-weight: 500;
        font-size: 14px;
        color: #123A32;
        span {
            color: #8AA9A0;
        }
    }
    :deep(.file-desc) {
        color: #8AA9A0;
        margin-top: 3px;
    }
    :deep(.del) {
        position: static;
        margin-left: 12px;
        color: #C4C9D4 !important;
    }
    :deep(.shadow) {
        border-radius: 14px;
        background: rgba(7, 86, 66, .55);
        backdrop-filter: blur(2px);
    }
    :deep(.progress .el-progress-bar__inner) {
        background: linear-gradient(90deg, #00795C, #00A97F 55%, #19C6C6);
    }
}
.footer {
    margin: 26px 0 6px;
    .next-btn {
        width: 150px;
        height: 46px;
        border-radius: 14px;
        font-size: 15px;
        letter-spacing: .06em;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        .next-icon {
            margin-left: 4px;
        }
        .next-bird {
            width: 18px;
            height: 18px;
            stroke: #FFFFFF;
            fill: none;
            stroke-width: 1.5;
            stroke-linecap: round;
            stroke-linejoin: round;
        }
    }
}
@media (max-width: 1280px) {
    .hero-left {
        padding: 36px 36px 32px;
        .title {
            font-size: 32px;
        }
    }
    .stamp {
        width: 190px;
        height: 240px;
    }
    .postmark {
        right: 28px;
        bottom: 30px;
        width: 100px;
        height: 100px;
    }
    .hero-foot {
        gap: 16px;
        padding: 0 32px;
        .foot-sign {
            display: none;
        }
    }
}

/* 让上传卡与下方按钮吃满内容区高度 */
.container {
    height: 100%;
    display: flex;
    flex-direction: column;
}
.container-content {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
}
.upload-card {
    flex: 1;
    height: auto;
    min-height: 480px;
    max-height: none;
}
.file-list-wrap {
    flex-shrink: 0;
}
.footer {
    flex-shrink: 0;
    margin: 18px 0 0;
}
</style>
