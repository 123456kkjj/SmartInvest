/**
 *
 * 在线语音合成调用，使用讯飞tts接口
 *
 */

import TTSRecorder from '@/utils/ttsRecorder'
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
        ttsRecorders = [], // 语音播放集（数组）
        nextStepTTS = null, // 请下一步的实例化对象
        playingIndex = -1, // 播放中的下标
        nextPlayTimeGap = XFConfig.nextPlayTimeGap, // 提前播放下一段落的时间
    } = {}) {
        this.standing = standing
        this.req = req
        this.page = page
        this.ttsRecorders = ttsRecorders
        this.nextStepTTS = nextStepTTS
        this.playingIndex = playingIndex
        this.nextPlayTimeGap = nextPlayTimeGap
    }
    // 修改录音听写状态
    setStatus(status) {
      this.onWillStatusChange && this.onWillStatusChange(this.status, status)
      this.status = status
    }

    // 生成播放对象
    speak (text, endPlayCb, nextPlayCb) {
        const index = this.ttsRecorders.length
        let hasPlayNextPlay = false
        let isNeedPlayNext = false

        this.ttsRecorders[index] = new TTSRecorder()
        this.ttsRecorders[index].text = text
        const keys = Object.keys(this.req)
        keys.forEach(key => {
            this.ttsRecorders[index][key] = this.req[key]
        })
        this.ttsRecorders[index].onWillStatusChange = (oldStatus, status, params) => {
            switch (status) {
            case 'play':
                this.page.speeching = true
                break;
            case 'progress': 
                console.log('audio progress: ', params);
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
        this.nextStepStart()
    }
    nextTTS () {
        this.nextStepTTS = new TTSRecorder()
        this.nextStepTTS.speed = this.req.speed
        this.nextStepTTS.text = this.page.nextStepText
        this.nextStepTTS.onWillStatusChange = (oldStatus, status) => {
            switch (status) {
                case 'play':
                this.page.speeching = true
                break;
                case 'endPlay':
                this.page.speeching = false
                break;
            }
        }
    }
    nextStepStart () {
        // // 当前有播报时，等待完成后再进行下一条
        // if (this.page.speeching) {
        //     setTimeout(() => {
        //         this.nextStepStart()
        //     }, 1000)
        //     return
        // }
        
        const i = this.ttsRecorders.length - 1
        this.ttsRecorders[i].start()
        this.playingIndex = i
    }
    stopPlay () {
        this.ttsRecorders[this.playingIndex]?.stop()
        this.page.speeching = false
    }
}

export default TTS
