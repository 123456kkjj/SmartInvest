<template>
    <ul class="list">
        <li class="item" :class="!canClickPlay && 'disabled'" :disabled="!canClickPlay" @click="togglePlay" v-if="isShowPlay">
            <img class="icon-12 g-m-r-8" src="@/assets/img/wangdaomodel/stop.png" alt="" v-if="isPlay">
            <img class="icon-12 g-m-r-8" src="@/assets/img/wangdaomodel/play.png" alt="" v-else>
            <span>{{ isPlay ? '停止播报' : '开始播报' }}</span>
        </li>
    </ul>
</template>

<script>
import { toRefs, reactive, watch, provide, inject, onMounted, computed, nextTick, onBeforeMount, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import TTS from '../service/tts.js'
import TTSV2 from '../service/ttsV2.js'
import { throwError } from '@/api/com';
import store from '@/store'
import { ElMessage } from "element-plus"

export default {
    props: {
        chatData: {
            type: Array,
            default: () => [],
        },
        chatDataItem: {
            type: Object,
            default: () => {},
        },
        isLatest: {
            type: Boolean,
            default: false,
        },
        isChating: {
            type: Boolean,
        },
        autoPlay: {
            type: Boolean,
        },
        itemIndex: {
            type: Number,
        },
        stopAllSpeakIndex: {
            type: Number,
        },
        // 默认分割长度
        defaultSplit: {
            type: Number,
            default: 60,
        },
    },
    components: {},
    setup(prop, { emit }) {
        let tts = null
        const router = useRouter()
        const route = useRoute()
        const state = reactive({
            isPlay: false,
            isAutoPlayLoop: false, // 自动播放的段落切换中
            isLoadingLastAudio: false, // 自动播放时，正在加载最后一个音频
            autoplayList: [], // 分割的文本数组
            autoPlayIndex: 0,
            isSpliting: false, // 分割字符串完成
            needStop: false, // 需要停止
            splitTextNum: prop.defaultSplit, // 最小分割长度
            increasingSplitTextNum: 30, // 每次增加的分割长度
            XFConfig: {},

            allSplit: true, // 所有朗读文本都切割
            isUseXF: false, // 是否使用讯飞tts
        })

        // 检测到非本节点的关闭消息时，需要停止当前朗读
        watch(() => prop.stopAllSpeakIndex, (newVal, oldVal) => {
            if (newVal !== prop.itemIndex) {
                stop({ stopAllSpeak: true })
            }
        })

        watch(() => store.getters.stopTTSCount, (newVal) => {
            stop({ stopAllSpeak: true, noNext: true })
        })

        // 有新的回复时，停止当前朗读，播报最新的
        watch(() => prop.chatDataItem, (newVal, oldVal) => {
            // 最后一个回答节点，自动播报
            if (!prop.autoPlay) {
                return
            }
            emit('update:stopAllSpeakIndex', prop.itemIndex)
            if (prop.isLatest) {
                splitNewText()
            }
            else {
                stop()
            }
        }, { deep: true })
        // 当有分割文本时，播报第一个
        watch(() => state.autoplayList.length, (newVal, oldVal) => {
            if (!state.isPlay && newVal > 0) {
                play(state.autoplayList[0], true)
            }
        }, { deep: true })
        // 完成分割时，才把需要停止的值重置
        watch(() => state.isSpliting, (newVal, oldVal) => {
            if (newVal) {
                state.needStop = true
            }
            else {
                state.needStop = false
            }
        }, { deep: true })
        // 非最新的，停止朗读
        watch(() => prop.isLatest, (newVal, oldVal) => {
            // 有更新时，停止当前朗读
            if (!newVal) {
                stop()
            }
        }, { deep: true })
        // 更新外部播放状态
        watch(() => state.isPlay, (newVal, oldVal) => {
            // 非当前节点的播报状态变更，不提交到外面
            nextTick(() => {
                const notNowNode = prop.stopAllSpeakIndex !== prop.itemIndex
                if (notNowNode) {
                    return
                }
                emit('update:isPlay', newVal)
            })
            emit('update:isPlay', newVal)
        }, { deep: true })

        const canClickPlay = computed(() => {
            return prop.chatDataItem?.answer?.id || state.isPlay
        })
        const isShowPlay = computed(() => {
            const isBot = prop.chatDataItem?.type === 'bot'
            const text = prop.chatDataItem?.answer?.response?.[0]?.content
            return isBot && text
        })
        const clickPlayItem = () => {
            const isBot = prop.chatDataItem?.type === 'bot'
            const text = prop.chatDataItem?.answer?.response?.[0]?.content
            if (isBot && text) {
                if (state.isUseXF) {
                    play(text)
                }
                else {
                    splitNewText()
                }
            }
        }
        const play = (text, isAutoPlay = false) => {
            if (!state.isAutoPlayLoop && (state.isPlay || state.needStop)) {
                return
            }
            if (!text) {
                return
            }
            state.isPlay = true
            tts?.speak(
                // 朗读文本
                text,

                // 结束回调
                () => {
                    // 当知道当前是最后一个音频时，更改状态
                    if (state.isLoadingLastAudio) {
                        state.isLoadingLastAudio = false
                        state.isAutoPlayLoop = false
                        stop()
                        return
                    }
                    // 当前正在分段落自动播放时，段落中间的暂停不用标记为结束
                    if (state.isAutoPlayLoop) {
                        return
                    }
                    // 当前激活的音频组件，记录播放次数日志
                    calculateXFTimes()
                    state.isPlay = false
                    state.autoplayList = []
                    if (state.needStop) {
                        state.needStop = false
                        return
                    }
                },

                // 准备播放下一段落回调
                () => {
                    if (isAutoPlay) {
                        const hasMore = state.autoPlayIndex < (state.autoplayList.length - 1)
                        const isLastAudio = state.autoPlayIndex === (state.autoplayList.length - 1)
                        if (hasMore) {
                            state.isAutoPlayLoop = true
                            state.autoPlayIndex++
                            play(state.autoplayList[state.autoPlayIndex], isAutoPlay)
                        }
                        else if (isLastAudio) {
                            state.isLoadingLastAudio = true
                            state.autoPlayIndex = 0
                        }
                    }
                }
            )
        }
        const stop = (params) => {
            calculateXFTimes()
            const isStopAll = params?.stopAllSpeak
            const isNoNext = params?.noNext
            if (!isStopAll || isNoNext) {
                state.isAutoPlayLoop = false
            }
            if (state.isSpliting) {
                state.needStop = true
            }
            state.isPlay = false
            state.autoPlayIndex = 0
            state.splitTextNum = prop.defaultSplit
            tts?.stopPlay()
        }
        const calculateXFTimes = () => {
            // 当前激活的音频组件，记录播放次数日志
            if (state.isPlay) {
                const times = state.autoplayList.length || 1
                throwError({ times, XFConfig: state.XFConfig }, '讯飞语音合成调用记录')
            }
        }
        const togglePlay = () => {
            if (prop.isChating) {
                ElMessage.warning('正在对话中，请稍后操作')
                return
            }

            if (state.isPlay) {
                stop()
            }
            else {
                emit('update:stopAllSpeakIndex', prop.itemIndex)
                clickPlayItem()
            }
        }
        const splitNewText = () => {
            if (!state.allSplit) {
                if (!prop.isLatest) {
                    stop()
                    return
                }
            }
            const splitTextNum = state.splitTextNum
            const text = prop.chatDataItem?.answer?.response?.[0]?.content

            // 大模型已完成文本加载
            const isFinishLoadText = prop.chatDataItem?.answer?.id
            const tooShort = text?.length < splitTextNum
            // 未加载完成时，太短的文本不播放
            if (!isFinishLoadText && tooShort) {
                return
            }
            // 长度达到阈值，但未出现分割符号时（不能切分两段或以上，说明第一句的文字很长，后面朗读会漏掉），递增阈值
            const noMoreText = splitBySymbol(text).length <= 1
            if (noMoreText) {
                state.splitTextNum += state.increasingSplitTextNum
                return
            }
            state.isSpliting = true
            if (isFinishLoadText) {
                state.isSpliting = false
            }
            state.autoplayList = splitBySymbol(text)
        }

        // 以字符数量来切割
        const splitByLength = (str = '', length) => {
            var result = [];
            for (var i = 0; i < str.length; i += length) {
                result.push(str.slice(i, i + length));
            }
            return result;
        }
        // 以符号来切割
        const splitBySymbol = (str = '', symbol = /[，。]/) => {
            const result = str.split(symbol).filter(item => item.length > 0)
            console.log(result)
            return result;
        }

        onMounted(() => {
            store.dispatch('dict/getDict', ['xf_key']).then(res => {
                const dictData = res[0]
                const showKeys = ['APPID', 'voiceName', 'speed', 'nextPlayTimeGap']
                dictData.forEach(item => {
                    if (showKeys.includes(item.itemName)) {
                        state.XFConfig[item.itemName] = item.itemValue
                    }
                })
            })
        })
        onBeforeMount(async () => {
            await store.dispatch('dict/getDict', ['xf_set_tts_version']).then(res => {
                const isUseXF = res?.[0]?.[0]?.value == 1
                state.isUseXF = isUseXF

                if (isUseXF) {
                    tts = new TTS()
                    state.allSplit = false
                    console.log('tts xf')
                } 
                else {
                    tts = new TTSV2()
                    state.allSplit = true
                    console.log('tts v2')
                }
            })
        })
        onBeforeUnmount(() => {
            stop({ stopAllSpeak: true, noNext: true })
        })

        return {
            ...toRefs(state),
            play,
            clickPlayItem,
            isShowPlay,
            togglePlay,
            canClickPlay,
        }
    },
}
</script>

<style lang="scss" scoped>
.list {
    //margin-top: 14px;
    display: inline-flex;
    font-size: 13px;
    color: #384D6B;
    .item {
        display: flex;
        padding: 6px 12px;
        margin-right: 10px;
        background: #FFF;
        border-radius: 12px;
        cursor: pointer;
        &.disabled {
            cursor: not-allowed;
        }
    }
}
</style>