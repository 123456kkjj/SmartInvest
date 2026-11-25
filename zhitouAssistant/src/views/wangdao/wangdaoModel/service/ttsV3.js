/**
 *
 * 在线语音合成调用，使用算法部tts接口
 *
 */

 import TTSRecorder from '@/utils/ttsRecorderV3'
 import store from '@/store'
 const XFConfig = {
     nextPlayTimeGap: '',
 }
 store.dispatch('dict/getDict', ['xf_key']).then(res => {
     const dictData = res[0]
     dictData.forEach(item => {
         const isIntName = ['nextPlayTimeGap'].includes(item.itemName)
         XFConfig[item.itemName] = isIntName ? Number(item.itemValue) : item.itemValue
     })
 })
 
 class TTS {
     constructor({
         standing = true,
         req = {
             // speed: 45,
             // voiceName: 'x4_panting',
         },
         page = {
             speeching: false,
             nextStepText: 'next text',
         },
         ttsRecorder = null, // 语音播放集
         nextPlayTimeGap = XFConfig.nextPlayTimeGap, // 提前播放下一段落的时间
     } = {}) {
         this.standing = standing
         this.req = req
         this.page = page
         this.ttsRecorder = new TTSRecorder()
         this.nextPlayTimeGap = nextPlayTimeGap
     }
     // 修改录音听写状态
     setStatus(status) {
       this.onWillStatusChange && this.onWillStatusChange(this.status, status)
       this.status = status
     }
     createConnection(openCallback){
        this.ttsRecorder.initDictParam().then(() => {
            this.ttsRecorder.connectWebSocket(openCallback)
        })
     }
     // 生成播放对象
     speak (voiceIndex, text, endPlayCb, nextPlayCb) {
         let hasPlayNextPlay = false
         let isNeedPlayNext = false
         
         const keys = Object.keys(this.req)
         keys.forEach(key => {
             this.ttsRecorder[key] = this.req[key]
         })
         this.ttsRecorder.webSocketSend(text, voiceIndex)
         this.ttsRecorder.onWillStatusChange = (oldStatus, status, params) => {
             switch (status) {
             case 'play':
                 this.page.speeching = true
                 break;
             case 'progress': 
                 // 剩余播放时间小于nextPlayTimeGap，触发下一播放的回调
                 isNeedPlayNext = (params.totalTime * 1000 - params.currentTime * 1000) < this.nextPlayTimeGap
                 if (isNeedPlayNext && !hasPlayNextPlay) {
                     hasPlayNextPlay = true
                     nextPlayCb && nextPlayCb()
                 }
                 break;
             case 'endPlay':
                 this.page.speeching = false
                 endPlayCb && endPlayCb()
                 break;
             }
         }
     }
     getWsStatus () {
        return this.ttsRecorder.wsStatus
     }
     getVoiceStatus () {
        return this.ttsRecorder.status
     }
     stopPlay () {
         this.ttsRecorder.stop()
         this.page.speeching = false
     }
 }
 
 export default TTS
 