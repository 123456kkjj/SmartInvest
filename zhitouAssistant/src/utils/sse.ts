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
    customParams: number // 传入的下标，用于标记外部所在的位置
    params: any
    messageCallback: Function = null
    openCallback: Function = null
    closeCallback: Function = null
    errorCallback: Function = null
    ctrl: any = new AbortController()
    stoppedManually = false // 主动停止（页面刷新/路由切换），不触发错误回调
    constructor(params, messageCallback, openCallback, closeCallback, customParams?: any, errorCallback?: Function ){
        this.params = params
        this.messageCallback = messageCallback
        this.openCallback = openCallback
        this.closeCallback = closeCallback
        this.errorCallback = errorCallback
        this.customParams = customParams
        this.ctrl = new AbortController()
    }
    async send () {
        // debugger
        const self = this
        fetchEventSource(this.params.url, {
            method: this.params.method,
            headers: {
                //'Tenant-Id': getTenantId(),
                "Authorization": this.params.header?this.params.header:getToken(),
                "X-token": getToken(),
                'Content-Type': 'application/json',
                'Accept': 'text/event-stream',
                "Connection": "keep-alive"
            },
            body: JSON.stringify(this.params.body),
            signal: this.ctrl.signal,
            openWhenHidden: true,
            async onopen(response) {
                console.log('open'); 
                // 如果状态码不是 2xx，手动抛出错误以触发 onerror
                if (response.status < 200 || response.status >= 300) {
                    const errBody = await response.clone().text().catch(() => '')
                    console.error('SSE 请求失败', response.status, errBody)
                    self.ctrl.abort()
                    self.errorCallback && self.errorCallback({ status: response.status, body: errBody })
                    return
                }
                self.openCallback && self.openCallback(response)
            },
            onmessage(ev) {
                self.messageCallback && self.messageCallback(ev, self.customParams)
            },
            onclose() {
                console.log('close');
                self.closeCallback && self.closeCallback()
                self.abort()
            },
            onerror(err) {
                console.log('err', err);
                self.ctrl.abort()
                // 主动停止（页面刷新/路由切换放弃响应）不触发错误回调，避免误报"网络繁忙"
                if (!self.stoppedManually) {
                    // 通知调用方请求失败（如返回非 SSE 流时 fetchEventSource 会抛错进入这里）
                    self.errorCallback && self.errorCallback(err)
                }
                throw err
            },
        }).catch(() => {}) // onerror 中已处理并抛出，此处吞掉避免未捕获的 Promise 异常
    }
    abort(silent = false) {
        this.stoppedManually = silent
        this.ctrl.abort()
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