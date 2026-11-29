<template>
 <el-dialog :model-value="visible" :title="title"
    :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
        width="850px">
    <div>
      <div class="content" v-if="paragraph" v-html="paragraph" id="tinyEditor"></div>
      <div v-else> 生成段落中，请稍后.... </div>
      <div class="text-center" style="margin-top:50px">
          <el-button type="primary" :disabled="paragraph.length === 0" :loading="submitLoading" @click="handlerCopy">
              复制
          </el-button>
          <el-button  @click="handleClose">
              取消
          </el-button>
        </div>
   </div>
</el-dialog>
</template>

<script lang="ts">
import {
  computed,
  defineComponent,
  nextTick,
  onMounted,
  reactive,
  ref,
  toRefs,
  onBeforeUnmount,
  watch,
} from "vue";
import { chatMessages } from '@/agent/messages'
import modal, { destroyAllModals } from '@/utils/modal'
import { ElMessageBox, ElMessage } from 'element-plus'
import { DifyWriteApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'
import { treeDataToOne,processHtmlData }from '../service/editor'
import { copyHandler, simulateProgress } from '@/utils'
import { debounce, deepCopy } from '@/utils/index'
import { createSmartScroll } from '@/utils/smartScroll'
import useScrollToBottom from '@/utils/useScrollToBottom'
import moment from 'moment'
import { toStop } from '@/agent/api'
import { getHistoryList,getVariables,getHistoryMes } from '@/agent/api'
import { useRoute, useRouter } from 'vue-router'
let smartScroll
export default defineComponent({
  name: "paragraph",
  props: {
    close: {
      type: Function,
    },
    title: {
      type: String,
      default: '段落'
    },
    nodeData: {
      type: Object,
      default: () => {}
    },
    currentModelData: {
      type: Object,
      default: () => {}
    }
  },
  setup(prop, { emit }) {
    const route = useRoute()
    const state = reactive({
      paragraph:'',//段落内容
      info: {
        title: '', // 文章标题
        docId: '', // 文章唯一ID
        writeId: '', // 写作id，每次可以不一样，理解为对话id
        status: '', // 文章状态, start, progress, end
        renderScene: '', // 渲染方式，第一次生成create、获取历史history
        taskId:'',// 每次会话的任务id
        },
        submitLoading:false,
        visible:true,
        files:[{
            "type": "document",
            "transfer_method": "local_file",
            "url": "",
            "upload_file_id": null
        }],
        filename:''

        
    })
    const scrollToBottom = useScrollToBottom('tinyEditor')
    // \n 切换成 p标签
    const transBreakToPara = (text) => {
        // console.log('transBreakToPara', text); //标题span如何区分有数字的
          const paragraphs = text.split(/\n+/);
          const html = paragraphs.map(p => {
            if (!p.trim()) return '';
            
            // 检查Markdown风格的标题
            const mdMatch = p.match(/^(#{1,6})\s+(.+)$/);
            if (mdMatch) {
                const level = Math.min(mdMatch[1].length, 6);
                return `<h${level}>${mdMatch[2]}</h${level}>`;
            }
            
            // 检查数字编号标题
            const numMatch = p.match(/^(\d+(\.\d+)*)\s+(.+)$/);
            if (numMatch) {
                const level = Math.min(numMatch[1].split('.').length, 6);
                return `<h${level}>${p}</h${level}>`;
            }
            
            // 检查一级标题（只有数字后跟点的情况）
            const firstLevelMatch = p.match(/^(\d+)\.\s+(.+)$/);
            if (firstLevelMatch) {
                return `<h1>${p}</h1>`;
            }
            
            // 普通段落
            return `<p>${p}</p>`;
        }).join('');
        
        return html;
        // const paragraphs = text.split(/\n+/)
        // const html = paragraphs.map(p => `<p>${p}</p>`).join('')
        // return html
    }
    const applyIndent2charsToAllParagraphs = (editor) => {
        editor.getBody().querySelectorAll('p').forEach(p => {
            p.style.textIndent = '2em';
        });
    };
   const stop = ()=>{
     const params = {
          taskId:state.info.taskId, //任务id
          user:prop.currentModelData.name || userID
      }
      toStop(params)
      prop.close()
   }   
   const handleClose = (done: () => void)=>{
    //  state.info.status = 'end'
    //  stop()
    prop.close()
    }
    const alertReloadMsg = () => {
        ElMessageBox.confirm('生成段落异常，是否重新生成段落？', '提示',
            {
                confirmButtonText: '确认',
                cancelButtonText: '取消',
                type: 'warning',
            }
        ).then(() => {
            streamArticle()
        }).catch(() => {
            
        })
    }
    const handlerCopy = () => {
        copyHandler(state.paragraph)
        prop.close()
    }
    //多节点数据获取成一个string
    const getStrData = (data) => {
        let oneNodeData = data.isArray?data: [data]
        oneNodeData = oneNodeData.map(item => {
            item.root=true
            return item
        })
        const oneNode = treeDataToOne(oneNodeData)
        const oneStr = oneNode.join('\n')
        return oneStr
    }
    const streamArticle = ()=>{
        console.log('streamArticle --------------');
        
      const nodeData = getStrData(prop.nodeData)
      const question = '生成技术方案'
      const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
      const aiDocFile = JSON.parse(sessionStorage.getItem('aiDocFile') || '{}')
      console.log('aiDocFile',aiDocFile);
      console.log('aiDocForm',aiDocForm);
      const files = JSON.stringify(aiDocFile)!== '{}'? aiDocFile:state.files
      const project_name = JSON.stringify(aiDocForm)!== '{}'? aiDocForm?.title:state.filename
      chatMessages({
        onStart: async (params) => {
            console.log('onStart----'); 
            state.info.status = 'start'
            state.info.renderScene = 'create'
            state.info.title = aiDocForm.title || '标书' + moment(new Date()).format('YYYYMMDDHHmmss') //params.title
            state.paragraph = ''
        },
        onPending: async (data) => {
            console.log('onPending----',);
              if(data.task_id){
                state.info.taskId = data.task_id //任务id
              }
              if(data.conversation_id){
                  state.info.writeId = data.conversation_id // 写作id，每次可以不一样，理解为对话id
              }
            if(data.answer){
                state.info.status = 'progress'
                // state.paragraph += data.answer
                smartScroll?.forceScrollToBottom()
            }
                setTimeout(() => {
                    scrollToBottom.scroll()
                }, 0)
        },
        onEnd: (res) => {
            console.log('onEnd----',);
            state.info.status = 'end'
            // console.log('段落内容----',state.paragraph);
             if(res.data){
                if(res.data.status === 'succeeded') {// 执行状态:running / succeeded / failed / stopped
                  let outsData = res.data.outputs.answer;
                  state.paragraph = outsData
                    // state.paragraph = transBreakToPara(outsData) //这里复制过去有问题

                }else if(res.data.status === 'failed'){
                    ElMessage.warning('大纲生成失败，请稍后重试')//res.data.error||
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
        },
        onError: (error) => {
            console.log('error',error);
            state.info.status = 'error'
            nextTick(() => {
                alertReloadMsg()
            })
        },
        onClose: (data) => {
            console.log('onClose----');
        },
        config: {
            header: DifyWriteApiKey,
            url: '/api/v1/chat-messages',
            method: 'post',
            body: {
                "response_mode": "streaming",
                "files": files,
                inputs:{ 
                    frame: nodeData ,
                    project_name: project_name,//aiDocForm?.title, 
                    },
                query: question, //内容+问题
                "user": prop.currentModelData.name || userID,
            }
        }
    })
    }
    const initSmartScroll = () => {
          setTimeout(() => {
                const iframe = document.querySelector('#tinyEditor_ifr') as HTMLIFrameElement
                if (!iframe || !iframe.contentWindow || !iframe.contentDocument) {
                    console.warn('iframe not ready')
                    return
                }

                const iframeDoc = iframe.contentDocument
                const scrollableContainer = iframeDoc.body

                if (!scrollableContainer) {
                    console.warn('scrollable container not found')
                    return
                }

                smartScroll = createSmartScroll({
                    container: scrollableContainer
                })
            }, 1000)
    }
    // 不是第一次生成的拿历史对话的file数据
    const getConversations = async()=>{
        const params = {
            user: prop.currentModelData.name || userID,
            limit: 20
        }
        // 获取会话列表
        const res = await getHistoryList(params)
        // console.log('res',res,res.data.data);
        if(res.data){
            const params1 = {
                conversation_id: res.data.data[0].id,
                user: prop.currentModelData.name || userID,
            }
            // 获取历史对话
            const res1 = await getHistoryMes(params1)
            console.log('res1--',res1.data.data[0].message_files[0]);
            if(res1.data){
                state.files[0].upload_file_id = res1.data.data[0].message_files[0].upload_file_id
                state.filename =  res1.data.data[0].message_files[0].filename
            }
        }
    }
    const init = async ()=>{
        await getConversations()
    //   const hasHistory = route.query.docId
    //   console.log('hasHistory',hasHistory);  
    //   if(hasHistory) {
    //     getConversations()
    //   }else{
       await streamArticle()
    //   } 
    }
    const onBeforeUnload = (event) => {
            event.preventDefault();
            event.returnValue = "";
      }
     onMounted( () => {
        init()
        initSmartScroll()
            
        window.addEventListener("beforeunload", onBeforeUnload);
    });
       onBeforeUnmount(() => {
            window.removeEventListener("beforeunload", onBeforeUnload);
        })
    return {
      ...toRefs(state),
      init,
      streamArticle,
      alertReloadMsg,
      getStrData,
      handlerCopy,
      handleClose,
      applyIndent2charsToAllParagraphs,
      onBeforeUnload,
      transBreakToPara,
      stop,
      getConversations
     
    };
  },
});
</script>

<style lang="scss" scoped>
.content{
    height: 600px;
    overflow: scroll;
}
</style>
