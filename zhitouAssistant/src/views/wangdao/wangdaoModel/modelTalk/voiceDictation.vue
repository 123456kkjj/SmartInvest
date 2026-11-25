<template>
  <div class="container">
    <slot name="event" :start="start" :stop="stop" :tap="tap"></slot>
    <!-- <div>
      <el-button @click="start">语音识别</el-button>
      <el-button @click="stop">语音识别结束</el-button>
    </div> -->
  </div>
</template>
<script>
let pcmSocket // pcm音频
let pcmToTextSocket // pcm音频转文字
import voiceDictation from '@/utils/voiceDictation'
import voiceDictationV2 from '@/utils/voiceDictationV2'
import record from '@/utils/recorder.js'
import { toRefs, reactive, watch, onBeforeMount, onMounted, nextTick } from 'vue'
import store from '@/store'

export default {
  name: '',
  components: {
  },
  props: {
    step: {
      type: Number,
      dafault: -1
    },
  },
  setup(prop, {emit}) {
    const state = reactive({
      page: {
        pcmWsUrl: process.env.VUE_APP_STREAM_SOCKET, // 推流通讯地址
        voiceDictationing: false,
        isSpeechFinish: true, // 是否朗读完成
        isListen: false, // 是否开始检测音频
        voiceStep: -1,
      },
      isUseXF: false, // 是否使用讯飞asr
    })
    const tap = () => {
      console.log('tap')
    }
    const start = () => {
      if (state.page.isSpeechFinish) {    
        initASR()
        initXFDictation('start')
        // setTimeout(() => {
        //   startRecord()
        // }, 2000)
      } else {
        setTimeout(() => {
          start()
        }, 200)
      }
    }
    const listenEventbus = () => {
      this.$EventBus.$on('isSpeechFinish', (value)=>{
        state.page.isSpeechFinish = value
      })
      this.$EventBus.$on('stopListenXF', (value)=>{
        stop()
      })
      this.$EventBus.$on('isNeedMatch', ()=>{
        setTimeout(() => {
          start()
        }, 2000)
      })
    }
    const destroyEventbus = () => {
      this.$EventBus.$off('isSpeechFinish')
      this.$EventBus.$off('stopListenXF')
      this.$EventBus.$off('isNeedMatch')
    }
    const startRecord = () => {
      record.recOpen({
        onSuccess: () => {
          record.recStart()
        },
        onProcess: ({buffers,powerLevel,bufferDuration,bufferSampleRate,newBufferIdx,asyncEnd}) => {
          const data = buffers[newBufferIdx]
          const dataArray = Array.prototype.slice.call(new Uint8Array(data));
          // console.log(dataArray)
          console.log(pcmToTextSocket.audioData)
          try {
            pcmToTextSocket.audioData.push(...data)
          } catch (e) {
            // console.log(e)
          }
        },
      })
    }
    const stopRecord = () => {
      record.recStop()
    }
    // 拉取pcm音频
    const initStream = () => {
      if (pcmSocket) {
        return
      }

      const streamID = new Date().getTime().toString()
      const data = {
        requestID: streamID,
        command: 'sub_pcm'
      }
      pcmSocket = new WebSocket(state.page.pcmWsUrl);
      pcmSocket.binaryType = 'arraybuffer'
      pcmSocket.addEventListener('open', function (event) {
        pcmSocket.send(JSON.stringify(data));
      });

      pcmSocket.addEventListener('message', (evt) => {
        const dataType = typeof evt.data
        if (dataType === 'string') {
          const res = JSON.parse(evt.data)
          if (res.statusCode === 400) {
            setTimeout(() => {
              initStream()
            }, 500)
          }
        } else {
          const data = evt.data
          const dataArray = Array.prototype.slice.call(new Uint8Array(data));
          initXFDictation('continue', dataArray)
        }
      })
    }
    const initXFDictation = (type, dataArray) => {
      if (type === 'continue') {
        if (pcmToTextSocket) {
          if (state.page.voiceDictationing) {
            console.log("voiceDictation", dataArray)
            if (dataArray) {
              pcmToTextSocket.audioData.push(...dataArray)
            }
          }
        }
        return
      }

      pcmToTextSocket.onWillStatusChange = (oldStatus, status, resultText) => {
        console.log("status",status)
        console.log("resultText",resultText)
        switch (status) {
          case 'init':
            state.page.voiceDictationing = true;
            state.page.voiceStep = prop.step
            break;
          case 'end':
            state.page.voiceDictationing = false;
            break;
        }
      }
      // 监听识别结果的变化
      pcmToTextSocket.onTextChange = (text, status) => {
        console.log('识别结果：', text)
        emit('result', { text, status })
        if (state.page.isListen) {
          // this.$EventBus.$emit('voiceDictationResult', {
          //   status,
          //   text,
          //   step: state.page.voiceStep,
          // })
        }

        if (status === 'end') {
          stop()
        }
      }
      
      startXF()
    }
    const startXF = () => {
      pcmToTextSocket.start()
      state.page.isListen = true
    }
    const stop = () => {
      // stopRecord()
      if (pcmToTextSocket) {
        pcmToTextSocket.stop()
        pcmToTextSocket = null
      }

      if (pcmSocket) {
        pcmSocket.close()
        pcmSocket = null
      }
      state.page.isListen = false
    }
    const initASR = () => {
      if (state.isUseXF) {
        pcmToTextSocket = new voiceDictation()
        console.log('asr xf')
      } 
      else {
        pcmToTextSocket = new voiceDictationV2()
        console.log('asr v2')
      }
    }

    onMounted(() => {
    })
    onBeforeMount(async () => {
      await store.dispatch('dict/getDict', ['xf_set_asr_version']).then(res => {
        const isUseXF = res?.[0]?.[0]?.value == 1
        state.isUseXF = isUseXF
      })
    })

    return {
      ...toRefs(state),
      tap,
      start,
      stop,
    }
  }
}
</script>
