import { getToken } from '@/utils/auth'
import { reactive, nextTick } from 'vue'
import { fetchEventSource } from '@microsoft/fetch-event-source';
/* 
    params: {
        url: 'api/xxxxx',
        method: 'POST',
        body: {}
    }
*/
export class sseService {
  customParams: number; // 传入的下标，用于标记外部所在的位置
  params: any;
  messageCallback: Function = null;
  openCallback: Function = null;
  closeCallback: Function = null;
  ctrl: any = new AbortController();
  constructor(
    params,
    messageCallback,
    openCallback,
    closeCallback,
    customParams?: any
  ) {
    this.params = params;
    this.messageCallback = messageCallback;
    this.openCallback = openCallback;
    this.closeCallback = closeCallback;
    this.customParams = customParams;
    this.ctrl = new AbortController();
  }
  async send() {
    // debugger;
    const self = this;
    fetchEventSource(this.params.url, {
      method: this.params.method,
      headers: {
        //'Tenant-Id': getTenantId(),
        Authorization: getToken(),
        "X-token": getToken(),
        "Content-Type": "application/json",
        Accept: "text/event-stream",
        Connection: "keep-alive",
      },
      body: JSON.stringify(this.params.body),
      signal: this.ctrl.signal,
      openWhenHidden: true,
      async onopen(response) {
        console.log("open");
        self.openCallback && self.openCallback(response);
      },
      onmessage(ev) {
        self.messageCallback && self.messageCallback(ev, self.customParams);
      },
      onclose() {
        console.log("close");
        self.closeCallback && self.closeCallback();
        self.abort();
      },
      onerror(err) {
        console.log("err", err);
        self.ctrl.abort();
        throw err;
      },
    });
  }
  abort(isHandleStop?: Boolean,chatList?:any) {
    if (isHandleStop){
        if (seeModule.waittingTimer) {
          clearInterval(seeModule.waittingTimer);
        }
        chatList[chatList.length - 1].answer.message = '已中断内容';
    }
    this.ctrl.abort();
  }
}
const seeModule = reactive({
    waittingText: ['正在生成对话', '正在生成对话.', '正在生成对话..', '正在生成对话...'],
    waittingIndex: 1,
    waittingTimer: null,
  })
  export default seeModule
  //设置等待回答时的提示语以及按钮状态
  export function setTiper (chatList) {
      clearTiper(chatList)    
      chatList[chatList.length - 1].answer.message = seeModule.waittingText[0]
      seeModule.waittingTimer = setInterval(() => {
          const len = seeModule.waittingText.length
          chatList[chatList.length - 1].answer.message = seeModule.waittingText[seeModule.waittingIndex]
          seeModule.waittingIndex = (seeModule.waittingIndex+1) % len
      }, 300)
  }
  //清除等待回答时的提示语以及按钮状态
  export function clearTiper (chatList, needPop = false) {
      if(!seeModule.waittingTimer){
          return
      }
      seeModule.waittingIndex = 1
      if(seeModule.waittingTimer){
            clearInterval(seeModule.waittingTimer)
            seeModule.waittingTimer = null
            chatList[chatList.length - 1].answer.message = ''
            if(needPop){
                chatList.pop()
            }
      }
  }
  export function setErrorMessage (chatList, message) {
      clearTiper(chatList)
      setMessage(chatList, message)
  }
  const setMessage = (chatList, message) => {
      const target = chatList[chatList.length - 1]
      target.answer.response = target.answer.response ? target.answer.response : [{
          type: 'str',
          content: undefined,
      }]
      const responseTarget = target.answer.response
      responseTarget[0].content = message
  }
  // export function scrollToBottom () {
  //     nextTick(() => {
  //         const element = document.getElementById('chat-window')
  //         element.scrollTop = element.scrollHeight;
  //     })
  // }
  export function scrollToBottom(eleId = 'chat-window') {
      nextTick(() => {
          const element = document.getElementById(eleId);
          const targetPosition = element.scrollHeight;
          const startPosition = element.scrollTop;
          const distance = targetPosition - startPosition;
          const duration = 400; // 滑动的时间（毫秒）
          let startTime = null;
  
          function animation(currentTime) {
              if (startTime === null) startTime = currentTime;
              const timeElapsed = currentTime - startTime;
              const progress = Math.min(timeElapsed / duration, 1); // 进度百分比
              const easing = progress < 0.5 
                  ? 2 * progress * progress 
                  : -1 + (4 - 2 * progress) * progress; // 缓动函数
  
              element.scrollTop = startPosition + distance * easing;
  
              if (timeElapsed < duration) {
                  requestAnimationFrame(animation);
              }
          }
  
          requestAnimationFrame(animation);
      });
  }