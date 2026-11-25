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
}
store.dispatch('dict/getDict', ['xf_key', 'xf_set_tts_version', 'xf_set_tts_url']).then(res => {
  const dictData = res[0]
  dictData.forEach(item => {
    const isIntName = ['speed'].includes(item.itemName)
    XFConfig[item.itemName] = isIntName ? Number(item.itemValue) : item.itemValue
  })

  // 根据TTS使用的顺序号，获取相应顺序号的TTS服务地址
  const tts_version_number = res[1]?.[0]?.value
  const tts_url = res[2].filter(item => item.orderNum == tts_version_number)?.[0]?.value
  XFConfig.API_URL = tts_url
})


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
    voice = 50,
    pitch = 50,
    voiceName = XFConfig.voiceName,
    appId = XFConfig.APPID,
    text = '',
    tte = 'UTF8',
    defaultText = '无播报内容',
    pcmBit = 16, // pcm音频采样点 位数
    // rate = 16000, // 提交请求的采样率
    // audioRate = 22050, // 转成音频的采样率
    rate = 24000, // 提交请求的采样率
    audioRate = 34000, // 转成音频的采样率
  } = {}) {
    this.speed = speed
    this.voice = voice
    this.pitch = pitch
    this.voiceName = voiceName
    this.text = text
    this.tte = tte
    this.defaultText = defaultText
    this.appId = appId
    this.audioData = []
    this.rawAudioData = []
    this.audioDataOffset = 0
    this.status = 'init'
    this.pcmBit = pcmBit
    this.rate = rate
    this.audioRate = audioRate
    this.auf = `audio/L${pcmBit};rate=${rate}`
    // transWorker.onmessage = (e) => {
    //   this.audioData.push(...e.data.data)
    //   this.rawAudioData.push(...e.data.rawAudioData)
    // }
  }
  // 修改录音听写状态
  setStatus(status, params) {
    this.onWillStatusChange && this.onWillStatusChange(this.status, status, params)
    this.status = status
  }
  // 设置合成相关参数
  setParams({ speed, voice, pitch, text, voiceName, tte }) {
    speed !== undefined && (this.speed = speed)
    voice !== undefined && (this.voice = voice)
    pitch !== undefined && (this.pitch = pitch)
    text && (this.text = text)
    tte && (this.tte = tte)
    voiceName && (this.voiceName = voiceName)
    this.resetAudio()
  }
  // 连接websocket
  connectWebSocket() {
    this.setStatus('ttsing')
    return getWebsocketUrl().then(url => {
      let ttsWS
      if ('WebSocket' in window) {
        ttsWS = new WebSocket(url)
      } else if ('MozWebSocket' in window) {
        /* eslint-disable no-undef */
        ttsWS = new MozWebSocket(url)
      } else {
        alert('浏览器不支持WebSocket')
        return
      }
      this.ttsWS = ttsWS
      ttsWS.onopen = e => {
        this.webSocketSend()
        if (!this.playTimeout) {
          this.playTimeout = setTimeout(() => {
            this.audioPlay()
          }, 1000)
        }
      }
      ttsWS.onmessage = e => {
        this.result(e.data)
      }
      ttsWS.onerror = e => {
        clearTimeout(this.playTimeout)
        this.playTimeout = null
        this.setStatus('errorTTS')
        alert('算法服务异常，请稍后重试')
        console.error(`详情查看：${encodeURI(url.replace('wss:', 'https:'))}`)
      }
      ttsWS.onclose = e => {
      }
    })
  }
  // 处理音频数据
  transToAudioData(audioData) {}
  // websocket发送数据
  webSocketSend() {
    var params = {
      common: {
        app_id: this.appId, // APPID
      },
      business: {
        aue: 'raw',
        auf: this.auf,
        vcn: this.voiceName,
        speed: this.speed,
        volume: this.voice,
        pitch: this.pitch,
        bgs: 0,
        tte: this.tte,
      },
      data: {
        status: 2,
        text: this.encodeText(
          this.text || this.defaultText,
          this.tte === 'unicode' ? 'base64&utf16le' : ''
        )
      },
    }
    this.ttsWS.send(JSON.stringify(params))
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
    // 合成失败
    console.log(jsonData)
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
      this.rawAudioData.push(...trans.rawAudioData.slice(i, i + chunkSize))
    }

    if (jsonData.code === 0 && jsonData.data.status === 2) {
      this.ttsWS.close()
    }
  }
  // 重置音频数据
  resetAudio() {
    this.audioStop()
    this.setStatus('init')
    this.audioDataOffset = 0
    this.audioData = []
    this.rawAudioData = []
    this.ttsWS && this.ttsWS.close()
    clearTimeout(this.playTimeout)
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
    if (!this.audioData.length) {
      setTimeout(() => {
        this.audioPlay()
      }, 1000)
      return
    }

    console.log('audioPlay', this.text)
    this.setStatus('play')
    let audioData = this.audioData.slice(this.audioDataOffset)
    this.audioDataOffset += audioData.length
    let audioBuffer = this.audioContext.createBuffer(1, audioData.length, this.audioRate)
    let nowBuffering = audioBuffer.getChannelData(0)
    if (audioBuffer.copyToChannel) {
      audioBuffer.copyToChannel(new Float32Array(audioData), 0, 0)
    } else {
      for (let i = 0; i < audioData.length; i++) {
        nowBuffering[i] = audioData[i]
      }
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

    // 开始播放
    let startTime = this.audioContext.currentTime;
    bufferSource.start(startTime);

    // 定期检查播放进度
    if (!this.audioPlayLog) {
      this.audioPlayLog = setInterval(() => {
        const currentTime = this.audioContext.currentTime - startTime;
        const totalTime = this.calculateAudioLength()
        this.setStatus('progress', { currentTime, totalTime })
      }, 100); // 每秒打印一次
    }

    bufferSource.onended = event => {
      if (this.status !== 'play' && this.status !== 'progress') {
        return
      }
      if (this.audioDataOffset < this.audioData.length) {
        this.audioPlay()
      } else {
        this.audioStop()
      }
    }
  }
  calculateAudioLength () {
    const sampleRate = this.audioRate; // 假设采样率是 16000Hz
    const bytesPerSample = this.pcmBit / 8; // 每个采样点的字节数
    const ratio = bytesPerSample / 2 // 我也不知道为什么要计算/2，但算出来的数据是正确的....

    const totalBytes = this.audioData.length;
    const totalSamples = totalBytes / ratio;
    const durationInSeconds = (totalSamples / sampleRate) ;

    return durationInSeconds
  }
  // 音频播放结束
  audioStop() {
    this.setStatus('endPlay')
    clearTimeout(this.playTimeout)
    this.audioDataOffset = 0
    clearInterval(this.audioPlayLog)
    this.audioPlayLog = null
    if (this.bufferSource) {
      try {
        this.bufferSource.stop()
      } catch (e) {
        console.log(e)
      }
    }
  }
  start() {
    console.log('this.audioData', this.audioData)
    if(this.audioData.length) {
      this.audioPlay()
    } else {
      if (!this.audioContext) {
        this.audioInit()
      }
      if (!this.audioContext) {
        alert('该浏览器不支持webAudioApi相关接口')
        return
      }
      this.connectWebSocket()
    }
  }
  stop() {
    this.audioStop()
  }
}

export default TTSRecorder