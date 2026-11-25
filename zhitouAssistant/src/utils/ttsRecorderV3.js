/**
 *
 * 在线语音合成调用，算法部tts接口
 *
 */

// 1. websocket连接：判断浏览器是否兼容，获取websocket url并连接，这里为了方便本地生成websocket url
// 2. 连接websocket，向websocket发送数据，实时接收websocket返回数据
// 3. 处理websocket返回数据为浏览器可以播放的音频数据
// 4. 播放音频数据
// ps: 该示例用到了es6中的一些语法，建议在chrome下运行
import CryptoJS from 'crypto-js'
import transcodeWorker from './transcode.worker'
import { Base64 } from 'js-base64'
import store from '@/store'


//APPID，APISecret，APIKey在控制台-我的应用-语音合成（流式版）页面获取
const XFConfig = {
  APPID: '',
  API_KEY: '',
  API_SECRET: '',
  API_URL: '',
  voiceName: '',
  speed: 50,
  volume: 50,
  pitch: 50,
  TTS_FADEOUT: 2, // 音频淡出开关，1:开启，2:关闭
}

function getWebsocketUrl() {
  return new Promise((resolve, reject) => {
    var apiKey = XFConfig.API_KEY
    var apiSecret = XFConfig.API_SECRET
    var url = XFConfig.API_URL
    var host = location.host
    var date = new Date().toGMTString()
    var algorithm = 'hmac-sha256'
    var headers = 'host date request-line'
    var signatureOrigin = `host: ${host}\ndate: ${date}\nGET /v2/tts HTTP/1.1`
    var signatureSha = CryptoJS.HmacSHA256(signatureOrigin, apiSecret)
    var signature = CryptoJS.enc.Base64.stringify(signatureSha)
    var authorizationOrigin = `api_key="${apiKey}", algorithm="${algorithm}", headers="${headers}", signature="${signature}"`
    var authorization = btoa(authorizationOrigin)
    // url = `${url}?authorization=${authorization}&date=${date}&host=${host}`
    url = `${url}`
    resolve(url)
  })
}
class TTSRecorder {
  constructor({
    speed = XFConfig.speed,
    volume = XFConfig.volume,
    pitch = XFConfig.pitch,
    voiceName = XFConfig.voiceName,
    appId = XFConfig.APPID,
    text = '',
    tte = 'UTF8',
    defaultText = '无播报内容',
    pcmBit = 16, // pcm音频采样点 位数
    rate = 24000, // 提交请求的采样率
    // audioRate = 34000, // 转成音频的采样率
    audioRate = 35000, // 转成音频的采样率
    playable = true,
     //ws连接状态 no 没有连接 building 建造中 builded 已建立
  } = {}) {
    this.speed = speed
    this.volume = volume
    this.pitch = pitch
    this.voiceName = voiceName
    this.text = text
    this.tte = tte
    this.defaultText = defaultText
    this.appId = appId
    this.audioData = []
    this.audioDataOffset = 0
    this.status = 'init'
    this.pcmBit = pcmBit
    this.rate = rate
    this.audioRate = audioRate
    this.auf = `audio/L${pcmBit};rate=${rate}`
    this.wsStatus = 'no'
    this.voiceIndex = -1 // 当前播放的下标
    this.acceptVoiceIndex = null // 当前ws接收的音频下标
    this.voiceSplitArr = [] // 多段音频分段的长度，如[100, 200, 300]
    this.pingInterval = null // 发送心跳定时器
    this.isWattingPlayVoice = false // 是否在等待播放
  }
  initDictParam() {
    return new Promise((resolve, reject) => {
      //已经有参数了 直接返回
      if(XFConfig.API_URL){
        this.setParams({
          speed: XFConfig.speed,
          volume: XFConfig.volume,
          pitch: XFConfig.pitch,
          text: undefined,
          voiceName: XFConfig.voiceName,
          tte:undefined
        })
        resolve(XFConfig)
      }else{
        store.dispatch('dict/getDict', ['xf_key', 'xf_set_tts_version', 'xf_set_tts_url', 'xf_set_tts_fadeout']).then(res => {
        
          // 访问tts的地址
          const tts_version_number = res[1]?.[0]?.value
          const tts_url = res[2].filter(item => item.orderNum == tts_version_number)?.[0]?.value
          XFConfig.API_URL = tts_url
          console.log(tts_version_number, res[2])

          // 淡出时间
          XFConfig.TTS_FADEOUT = res[3]?.[0]?.value

          // 其他参数
          const dictData = res[0]
          dictData.forEach(item => {
            const numberTypeKeys = ['speed', 'pitch', 'volume']
            const isTransToNumber = numberTypeKeys.includes(item.itemName)
            XFConfig[item.itemName] = isTransToNumber ? Number(item.itemValue) : item.itemValue
          })

          // 设置到class里
          this.setParams({
            speed: XFConfig.speed,
            volume: XFConfig.volume,
            pitch: XFConfig.pitch,
            text: undefined,
            voiceName: XFConfig.voiceName,
            tte:undefined
          })

          resolve(XFConfig)
        })
      }
    })
  }
  // 修改录音听写状态
  setStatus(status, params) {
    this.onWillStatusChange && this.onWillStatusChange(this.status, status, params)
    this.status = status
  }
  // 设置合成相关参数
  setParams({ speed, volume, pitch, text, voiceName, tte }) {
    speed !== undefined && (this.speed = speed)
    volume !== undefined && (this.volume = volume)
    pitch !== undefined && (this.pitch = pitch)
    text && (this.text = text)
    tte && (this.tte = tte)
    voiceName && (this.voiceName = voiceName)
    this.resetAudio()
  }
  // 连接websocket
  connectWebSocket(openCallback) {
    this.setStatus('ttsing')
    return getWebsocketUrl().then(url => {
      let ttsWS = null
      if ('WebSocket' in window) {
        this.wsStatus = 'building'
        ttsWS = new WebSocket(url)
      } else if ('MozWebSocket' in window) {
        /* eslint-disable no-undef */
        this.wsStatus = 'building'
        ttsWS = new MozWebSocket(url)
      } else {
        alert('浏览器不支持WebSocket')
        return
      }
      this.ttsWS = ttsWS
      ttsWS.onopen = e => {
        this.hasConneect = true
        this.wsStatus = 'builded'
        console.log('open');
        openCallback && openCallback()
        this.startHeartbeat() // 开始心跳
      }
      ttsWS.onmessage = e => {
        this.result(e.data)
      }
      ttsWS.onerror = e => {
        this.wsStatus = 'no'
        this.setStatus('errorTTS')
        alert('算法服务异常，请稍后重试')
        console.error(`详情查看：${encodeURI(url.replace('wss:', 'https:'))}`)
        this.stopHeartbeat()
      }
      ttsWS.onclose = e => {
        this.wsStatus = 'no'
        console.log('onclose', e);
        this.stopHeartbeat()
      }
    })
  }
  // 保持连接心跳
  startHeartbeat() {
    this.pingInterval = setInterval(() => {
      if (this.ttsWS) {
        this.ttsWS.send(JSON.stringify({ heartbeat: 'PING' }));  // 发送 Ping 消息
      }
      else {
        this.stopHeartbeat()
      }
    }, 10000);  // *秒发送一次 Ping
  }
  stopHeartbeat() {
    if (this.pingInterval) {
      clearInterval(this.pingInterval);
      this.pingInterval = null;
    }
  }
  // 处理音频数据
  transToAudioData(audioData) {}
  // websocket发送数据
  webSocketSend(text, index) {
    var params = {
      common: {
        app_id: this.appId ||  XFConfig.APPID, // APPID
      },
      business: {
        aue: 'raw',
        auf: this.auf,
        vcn: this.voiceName,
        speed: this.speed,
        volume: this.volume,
        pitch: this.pitch,
        bgs: 0,
        tte: this.tte,
      },
      data: {
        status: 2,
        index: index,
        text: this.encodeText(
          text || this.defaultText,
          this.tte === 'unicode' ? 'base64&utf16le' : ''
        ),
        originText: text || this.defaultText,
      },
    }
    // console.log('params', params, text, index);
    if (this.ttsWS) {
      this.ttsWS.send(JSON.stringify(params))
    }
  }
  encodeText (text, encoding) {
    switch (encoding) {
      case 'utf16le' : {
        let buf = new ArrayBuffer(text.length * 4)
        let bufView = new Uint16Array(buf)
        for (let i = 0, strlen = text.length; i < strlen; i++) {
          bufView[i] = text.charCodeAt(i)
        }
        return buf
      }
      case 'buffer2Base64': {
        let binary = ''
        let bytes = new Uint8Array(text)
        let len = bytes.byteLength
        for (let i = 0; i < len; i++) {
          binary += String.fromCharCode(bytes[i])
        }
        return window.btoa(binary)
      }
      case 'base64&utf16le' : {
        return this.encodeText(this.encodeText(text, 'utf16le'), 'buffer2Base64')
      }
      default : {
        return Base64.encode(text)
      }
    }
  }
  // websocket接收数据的处理
  result(resultData) {
    let jsonData = JSON.parse(resultData)
    // console.log('jsonData', jsonData, jsonData?.data?.index);
    // 合成失败
    if (jsonData.code !== 0) {
      alert(`算法合成失败: ${jsonData.code}:${jsonData.message}`)
      console.error(`${jsonData.code}:${jsonData.message}`)
      this.resetAudio()
      return
    }

    const audio = jsonData.data.audio
    const trans = transcodeWorker.transToAudioData(audio)
    if (!trans) {
      return
    }

    const chunkSize = 10000; // 每次处理一部分数据
    for (let i = 0; i < trans.data.length; i += chunkSize) {
      this.audioData.push(...trans.data.slice(i, i + chunkSize))
    }
    
    this.acceptVoiceIndex = jsonData.data.index
    // 记录每个分段音频的长度
    const isEndIndex = jsonData.data.index === -1 // 是否是接收的最后一个音频
    if (isEndIndex) {
      this.voiceSplitArr.push(trans.data.length)
    }
    else {
      this.voiceSplitArr.splice(jsonData.data.index, 0, trans.data.length)
    }

    //这是第一条包 允许播放
    if(this.playable){
      this.audioInit()
    }
    this.playable = false
    //从建立连接到等待获取第一个包的时间 status为ttsing
    //如果播完某段了 status为waitVoice

    // 首次播放
    if (this.status == 'ttsing') {
      if (this.isWattingPlayVoice) {
        return
      }

      // *秒后再开始播放，防止在首次播放时，后续的音频接口响应太久
      this.isWattingPlayVoice = true
      setTimeout(() => {
        this.audioPlay()
        this.isWattingPlayVoice = false
      }, 1000)
    }
    // 之后的播放
    else if (this.status == 'waitVoice') {
      this.audioPlay()
    }
  }
  // 重置音频数据
  resetAudio() {
    this.audioStop()
    this.setStatus('init')
    this.audioDataOffset = 0
    this.audioData = []
    this.playable = true
    this.ttsWS && this.ttsWS.close()
  }
  // 音频初始化
  audioInit() {
    let AudioContext = window.AudioContext || window.webkitAudioContext
    if (AudioContext) {
      this.audioContext = new AudioContext()
      this.audioContext.resume()
      this.audioDataOffset = 0
    } 
  }
  // 音频播放
  audioPlay() {
    this.setStatus('play')
    
    // 取出当前偏移位置后的音频数据
    const nextIndex = this.voiceIndex + 1
    let audioData = this.audioData.slice(this.audioDataOffset, this.audioDataOffset + this.voiceSplitArr[nextIndex])

    // 如果没有数据了，直接返回
    if (audioData.length === 0) {
      return
    }

    this.voiceIndex++

    // 更新偏移量
    this.audioDataOffset += audioData.length

    // 将音频数据填充到音频缓冲区
    let audioBuffer = this.audioContext.createBuffer(1, audioData.length, this.audioRate)
    let nowBuffering = audioBuffer.getChannelData(0)

    // 将音频数据拷贝到音频缓冲区
    for (let i = 0; i < audioData.length; i++) {
      nowBuffering[i] = audioData[i]
    }

    let bufferSource = this.bufferSource = this.audioContext.createBufferSource()
    bufferSource.buffer = audioBuffer
    
    // 创建 gainNode 进行音量控制
    let gainNode = this.audioContext.createGain()
    gainNode.gain.setValueAtTime(0, this.audioContext.currentTime) // 初始音量为 0
    gainNode.gain.linearRampToValueAtTime(1, this.audioContext.currentTime + 0.05) // 在 50 毫秒内逐渐增大音量
    
    // 连接音频节点
    bufferSource.connect(gainNode)
    gainNode.connect(this.audioContext.destination)

    let startTime = this.audioContext.currentTime;
    
    // 在播放结束前，淡出播放音量，以避免出现爆音
    const isOpenFadeout = XFConfig.TTS_FADEOUT == 1
    if (isOpenFadeout) {
      const timer = setInterval(() => {
        let bufferDuration = audioBuffer.duration; // 音频缓冲的时长
        let endTime = startTime + bufferDuration;
        let timeBeforeEnd = endTime - 0.2; // 结束前 1 秒
        if (this.audioContext.currentTime >= timeBeforeEnd) {
          console.log('淡出音频')
  
          gainNode.gain.setValueAtTime(1, this.audioContext.currentTime) // 初始音量为 0
          gainNode.gain.linearRampToValueAtTime(0, this.audioContext.currentTime + 0.05) // 在 50 毫秒内逐渐增大音量
  
          clearInterval(timer)
        }
      }, 100);
    } 


    // 开始播放
    bufferSource.start(startTime);

    bufferSource.onended = event => {
      if (this.status !== 'play' && this.status !== 'progress') {
        return
      }
      
      this.setStatus('waitVoice')
      //没播到最后一段继续播
      if (this.audioDataOffset < this.audioData.length) {
        this.audioPlay()
      } else if(this.acceptVoiceIndex == -1){
        this.audioStop()
      }
    }
  }
  // 音频播放结束
  audioStop() {
    this.setStatus('endPlay')
    this.ttsWS?.close()
    this.audioDataOffset = 0
    this.playable = true
    this.voiceIndex = -1
    this.acceptVoiceIndex = null
    this.audioData = []
    this.voiceSplitArr = []
    if (this.bufferSource) {
      try {
        this.bufferSource.stop()
      } catch (e) {
        console.log(e)
      }
    }
  }
  stop() {
    this.audioStop()
  }
}

export default TTSRecorder