/**
 * 在线语音转文本，算法部接口
 *
 */

// 1. websocket连接：判断浏览器是否兼容，获取websocket url并连接，这里为了方便本地生成websocket url
// 2. 获取浏览器录音权限：判断浏览器是否兼容，获取浏览器录音权限，
// 3. js获取浏览器录音数据
// 4. 将录音数据处理为文档要求的数据格式：采样率16k或8K、位长16bit、单声道；该操作属于纯数据处理，使用webWork处理
// 5. 根据要求（采用base64编码，每次发送音频间隔40ms，每次发送音频字节数1280B）将处理后的数据通过websocket传给服务器，
// 6. 实时接收websocket返回的数据并进行处理

// ps: 该示例用到了es6中的一些语法，建议在chrome下运行

import CryptoJS from 'crypto-js'
import transcodeWorker from './transcode.worker.js'
import store from '@/store'

//APPID，APISecret，APIKey在控制台-我的应用-语音听写（流式版）页面获取
let audioInt = true
const CONFIG = {
  APPID: '',
  API_KEY: '',
  API_SECRET: '',
  API_URL: '',
  RECORD_MAX_TIME: 60000, // 录音最长时长
}
store.dispatch('dict/getDict', ['xf_key', 'xf_set_asr_version', 'xf_set_asr_url']).then(res => {
  const dictData = res[0]
  dictData.forEach(item => {
    CONFIG[item.itemName] = item.itemValue
  })

  // 根据ASR使用的顺序号，获取相应顺序号的ASR服务地址
  const asr_version_number = res[1]?.[0]?.value
  const asr_url = res[2].filter(item => item.orderNum == asr_version_number)?.[0]?.value
  CONFIG.API_URL = asr_url
})

// 引入录音模块
// let recorder
//   recorder = new RecorderManager('./static/js/record')

/**
 * 获取websocket url
 * 该接口需要后端提供，这里为了方便前端处理
 */
function getWebSocketUrl() {
  return new Promise((resolve, reject) => {
    // 请求地址根据语种不同变化
    var url = CONFIG.API_URL
    var host = location.host
    var apiKey = CONFIG.API_KEY
    var apiSecret = CONFIG.API_SECRET
    var date = new Date().toGMTString()
    var algorithm = 'hmac-sha256'
    var headers = 'host date request-line'
    var signatureOrigin = `host: ${host}\ndate: ${date}\nGET /v2/iat HTTP/1.1`
    var signatureSha = CryptoJS.HmacSHA256(signatureOrigin, apiSecret)
    var signature = CryptoJS.enc.Base64.stringify(signatureSha)
    var authorizationOrigin = `api_key="${apiKey}", algorithm="${algorithm}", headers="${headers}", signature="${signature}"`
    var authorization = btoa(authorizationOrigin)
    // url = `${url}?authorization=${authorization}&date=${date}&host=${host}`
    url = `${url}`
    resolve(url)
  })
}
class IatRecorder {
  constructor({ language, accent, appId } = {}) {
    // let self = this
    this.status = 'null'
    this.language = language || 'zh'
    this.accent = accent || 'mandarin'
    this.appId = appId || CONFIG.APPID
    // 记录音频数据
    this.audioData = []
    // 记录听写结果
    this.resultText = ''
    // wpgs下的听写结果需要中间状态辅助记录
    this.resultTextTemp = ''
  }
  // 修改录音听写状态
  setStatus(status) {
    this.onWillStatusChange && this.status !== status && this.onWillStatusChange(this.status, status, this.resultText)
    this.status = status
  }
  setResultText({ resultText, resultTextTemp } = {}) {
    this.onTextChange && this.onTextChange(resultTextTemp || resultText || '', this.status)
    resultText !== undefined && (this.resultText = resultText)
    resultTextTemp !== undefined && (this.resultTextTemp = resultTextTemp)
  }
  // 修改听写参数
  setParams({ language, accent } = {}) {
    language && (this.language = language)
    accent && (this.accent = accent)
  }
  // 连接websocket
  connectWebSocket() {
    return getWebSocketUrl().then(url => {
      let iatWS
      if ('WebSocket' in window) {
        iatWS = new WebSocket(url)
      } else if ('MozWebSocket' in window) {
        /* eslint-disable no-undef */
        iatWS = new MozWebSocket(url)
      } else {
        alert('浏览器不支持WebSocket')
        return
      }
      this.webSocket = iatWS
      this.setStatus('init')
      iatWS.onopen = e => {
        this.setStatus('ing')
        // 重新开始录音
        setTimeout(() => {
          this.webSocketSend()
        }, 500)

        // 最长录音时间，自动停止
        setTimeout(() => {
          this.stop()
        }, CONFIG.RECORD_MAX_TIME)
      }
      iatWS.onmessage = e => {
        const receiveData = JSON.parse(e.data)
        // console.log('onmessage', receiveData)
        if (receiveData.Data?.Status === 2) {
          // this.onTextChange && this.onTextChange('', 'end')
          this.recorderStop()
        }
        this.result(e.data)
      }
      iatWS.onerror = e => {
        this.recorderStop()
        alert('服务异常，请稍后重试')
      }
      iatWS.onclose = e => {
        this.recorderStop()
      }
    })
  }
  // 初始化浏览器录音
  recorderInit() {
    navigator.getUserMedia =
      navigator.getUserMedia ||
      navigator.webkitGetUserMedia ||
      navigator.mozGetUserMedia ||
      navigator.msGetUserMedia
    
    // 创建音频环境
    try {
      this.audioContext = new (window.AudioContext || window.webkitAudioContext)()
      this.audioContext.resume()
      if (!this.audioContext) {
        alert('浏览器不支持webAudioApi相关接口')
        this.recorderStop()
        this.result()
        return
      }
    } catch (e) {
      if (!this.audioContext) {
        alert('浏览器不支持webAudioApi相关接口')
        this.recorderStop()
        this.result()
        return
      }
    }
    
    // 获取浏览器录音权限
    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
      navigator.mediaDevices
        .getUserMedia({
          audio: true,
          video: false,
        })
        .then(stream => {
          getMediaSuccess(stream)
        })
        .catch(e => {
          getMediaFail(e)
        })
    } else if (navigator.getUserMedia) {
      navigator.getUserMedia(
        {
          audio: true,
          video: false,
        },
        stream => {
          getMediaSuccess(stream)
        },
        function(e) {
          getMediaFail(e)
        }
      )
    } else {
      if (navigator.userAgent.toLowerCase().match(/chrome/) && location.origin.indexOf('https://') < 0) {
        alert('chrome下获取浏览器录音功能，因为安全性问题，需要在localhost或127.0.0.1或https下才能获取权限')
      } else {
        alert('无法获取浏览器录音功能，请升级浏览器或使用chrome')
      }
      this.recorderStop()
      this.result()

      this.audioContext && this.audioContext.close()
      return
    }
    // 获取浏览器录音权限成功的回调
    let getMediaSuccess = stream => {
      // 创建一个用于通过JavaScript直接处理音频
      this.scriptProcessor = this.audioContext.createScriptProcessor(0, 1, 1)
      this.scriptProcessor.onaudioprocess = e => {
        // 去处理音频数据
        if (this.status === 'ing') {
          const audio = e.inputBuffer.getChannelData(0)
          const trans = transcodeWorker.transcode(audio)
          this.audioData.push(...trans)
        }
      }
      // 创建一个新的MediaStreamAudioSourceNode 对象，使来自MediaStream的音频可以被播放和操作
      this.mediaSource = this.audioContext.createMediaStreamSource(stream)
      // 连接
      this.mediaSource.connect(this.scriptProcessor)
      this.scriptProcessor.connect(this.audioContext.destination)
      this.connectWebSocket()
    }

    let getMediaFail = (e) => {
      alert('请求麦克风失败')
      console.log(e,'---------')
      this.audioInt = false
      this.audioContext && this.audioContext.close()
      this.audioContext = undefined
      // 关闭websocket
      if (this.webSocket && this.webSocket.readyState === 1) {
        this.webSocket.close()
      }
      
      this.recorderStop()
      this.result()
    }
  }
  recorderStart() {
    // 传进来的录音，无需调用录音，直接开始链接解析
    // this.connectWebSocket()
    
    // 调原生浏览器麦克风录音
    if (!this.audioContext) {
      this.recorderInit()
    } else {
      this.audioContext.resume()
      this.connectWebSocket()
    }
  }
  // 暂停录音
  recorderStop() {
    // safari下suspend后再次resume录音内容将是空白，设置safari下不做suspend
    if (!(/Safari/.test(navigator.userAgent) && !/Chrome/.test(navigator.userAgen))){
      this.audioContext && this.audioContext.suspend()
    }
    this.setStatus('end')
    // 关闭录音
    // recorder.stop()
  }
  // 对处理后的音频数据进行base64编码，
  toBase64(buffer) {
    var binary = ''
    var bytes = new Uint8Array(buffer)
    var len = bytes.byteLength
    for (var i = 0; i < len; i++) {
      binary += String.fromCharCode(bytes[i])
    }
    return window.btoa(binary)
  }
  // 向webSocket发送数据
  webSocketSend() {
    if (this.webSocket.readyState !== 1) {
      return
    }

    // 初始时发送第一条数据
    let audioData = this.audioData.splice(0, 1280)
    var params = {
      Common: {
        App_id: this.appId,
      },
      Business: {
        LanguageType: this.language, //小语种可在控制台--语音听写（流式）--方言/语种处添加试用
        // domain: 'iat',
        // accent: this.accent, //中文方言可在控制台--语音听写（流式）--方言/语种处添加试用
        // vad_eos: 10000, // 最大值10000
        // dwa: 'wpgs', //为使该功能生效，需到控制台开通动态修正功能（该功能免费）
      },
      Data: {
        Status: 0,
        // format: 'audio/L16;rate=16000',
        // encoding: 'raw',
        Audio: this.toBase64(audioData),
      },
    }
    this.webSocket.send(JSON.stringify(params))

    // 初始完成后，打开录音
    // recorder.start({
    //   sampleRate: 16000,
    //   frameSize: 1280,
    // })
    // recorder.onFrameRecorded = ({ isLastFrame, frameBuffer }) => {
    //   console.log(frameBuffer)
    //   this.audioData.push(frameBuffer)
    //   if (isLastFrame) {
    //     this.setStatus('end')
    //   }
    // }

    this.handlerInterval = setInterval(() => {
      // websocket未连接
      if (this.webSocket.readyState !== 1) {
        this.audioData = []
        clearInterval(this.handlerInterval)
        return
      }
      if (this.audioData.length === 0) {
        if (this.status === 'end') {
          this.webSocket.send(
            JSON.stringify({
              Data: {
                Status: 2,
                // format: 'audio/L16;rate=16000',
                // encoding: 'raw',
                Audio: '',
              },
            })
          )
          this.audioData = []
          clearInterval(this.handlerInterval)
        }
        return false
      }
      audioData = this.audioData.splice(0, 1280)  // 如果调用原生录音，需要使用这行获取值
      // audioData = this.audioData.splice(0, 1)[0]
      // 中间帧
      this.webSocket.send(
        JSON.stringify({
          Data: {
            Status: 1,
            // format: 'audio/L16;rate=16000',
            // encoding: 'raw',
            Audio: this.toBase64(audioData),
          },
        })
      )
    }, 40)
  }
  result(resultData) {
    // 识别结束
    // console.log(resultData)
    let jsonData = JSON.parse(resultData)
    if (jsonData.Data && jsonData.Data?.OfflineText) {
      let str = jsonData.Data?.OfflineText
      if (str) {
        this.setResultText({
          resultText: this.resultText + str,
        })
      }
    }
    if (jsonData.Code === 0 && jsonData.Data?.Status === 2) {
      this.webSocket.close()
    }
    if (jsonData.Code !== 0) {
      this.webSocket.close()
      console.log(`${jsonData.Code}:${jsonData.Message}`)
    }
  }
  start() {
    this.recorderStart()
    this.setResultText({ resultText: '', resultTextTemp: '' })
  }
  stop() {
    this.recorderStop()
  }

}

export default IatRecorder
