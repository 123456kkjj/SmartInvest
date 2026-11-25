<template>
    <div class="container" :class="showContent && 'show'" contenteditable="false" id="askContainer">
        <div class="filter-box" :class="showContent && 'show'">
            <!-- 对话内容 -->
            <div class="content-box g-m-b-24" :class="contentLoading" v-show="showContent">
                <div class="header rowFlexBetween">
                    <div class="g-flex">
                        <img class="icon-32" src="@/assets/img/aiDoc/bot.png" alt="">
                        <span class="question g-m-l-12">{{ page.history?.[page?.activeHistoryIndex]?.question }}</span>
                    </div>
                    <div class="g-flex" v-if="page.history?.length > 0">
                        <el-icon class="icon-16 pointer" @click="viewHistory"><Clock /></el-icon>
                        <el-icon class="g-m-l-16 pointer" @click="toggleHistory('minus')"><ArrowLeft /></el-icon>
                        <div class="page g-flex g-m-l-4 g-m-r-4">
                            <span class="col-primary">{{ page?.activeHistoryIndex + 1 }}</span>
                            <span>/{{ page.history?.length }}</span>
                        </div>
                        <el-icon class="pointer" @click="toggleHistory('plus')"><ArrowRight /></el-icon>
                    </div>
                </div>

                <el-divider class="g-m-t-12 g-m-b-12" v-show="showContent" />

                <div id="content" class="content">{{ page.history?.[page?.activeHistoryIndex]?.answer }}</div>
                <div class="chart bar" id="askQChart" v-if="pieContent">
                    <g-pie id="chart" :data="pieContent"></g-pie>
                </div>
                <div class="chart bar" id="askQChart" v-if="barContent">
                    <g-bar id="chart" :data="barContent"></g-bar>
                </div>
            </div>

            <el-divider class="g-m-t-12 g-m-b-12" v-show="showContent" />
    
            <!-- 输入栏 -->
            <div class="g-flex input-container">
                <div class="input-box" :class="[showContent && 'is-show-content']" id="askInputBox" v-show="showInput">
                    <img class="bot" src="@/assets/img/aiDoc/bot.png" alt="">
                    <span class="say-hello">Hi !</span>
                    <input type="text" class="text" placeholder="向AI助手提问" v-model.trim="input" @keyup.enter="handleSend" />
                    <img class="send" src="@/assets/img/aiDoc/send.png" alt="" @click="handleSend">
                </div>
                
                <div class="g-m-l-16 g-flex" v-if="showContent">
                    <el-dropdown>
                        <el-button class="btn">调整<el-icon class="g-m-l-6"><ArrowDown /></el-icon></el-button>
                        <template #dropdown>
                            <el-cascader-panel :props="{ emitPath: false, checkStrictly: false, }" v-model="page.adjust" :options="page.adjustOptions" @change="changeAdjust" />
                        </template>
                    </el-dropdown>
    
                    <el-button class="btn g-m-l-12" type="primary" plain  @click="reWrite">重写</el-button>
    
                    <el-divider class="g-m-l-12 g-m-r-12" direction="vertical" />
    
                    <el-button class="btn" type="primary" @click="insertText">插入</el-button>
                    <el-button class="btn" type="primary" plain @click="replaceT">替换</el-button>
    
    
                    <div class="close g-flex g-m-l-24" @click="destroy">
                        <img class="icon" src="@/assets/img/aiDoc/garbage.png" alt="">
                        <span>弃用</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- 背景 -->
        <img class="ask-bg" v-if="showContent" src="@/assets/img/aiDoc/ask_bg.png" alt="">
    </div>
</template>

<script>
import { toRefs, reactive, watch, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts';
import store from '@/store'
import gPie from '@/components/statistics/pie/pie.vue' //饼形图
import gBar from '@/components/statistics/bar/bar.vue' //柱状图
import { ElMessage } from 'element-plus'
import { dataTransToPieData } from './service/editor'
import modal from "@/utils/modal"

export default {
    props: {
        AIType: {
            type: String,
        },
        replaceText: {
            type: Function,
        },
        insert: {
            type: Function,
        },
        send: {
            type: Function,
        },
        destroyCallback: {
            type: Function,
        },
    },
    components:{
        gPie,
        gBar,
    },
    setup(props, {emit}){
        const router = useRouter()
        const state = reactive({
            input: '',
            id: '',
            // content: '',

            showContent: false,
            showChart: false,
            requesting: false,

            pieContent: null,
            barContent: null,

            page: {
                adjust: '',
                adjustOptions: [
                    { label: '续写', value: '续写' },
                    { label: '缩短篇幅', value: '缩短篇幅' },
                    { label: '扩写篇幅', value: '扩写篇幅' },
                    {
                        label: '润色',
                        value: '润色',
                        children: [
                            { label: '口语化', value: '口语化' },
                            { label: '更活泼', value: '更活泼' },
                            { label: '更正式', value: '更正式' },
                            { label: '党政风', value: '党政风' },
                        ]
                    },
                ],
                activeHistoryIndex: 0,
                history: [
                    // { question: '', answer: '' },
                ]
            }
        })

        watch(() => store.getters.sseRequesting, (val) => {
            if (val) {
                // state.content = 'AI生成中...'
                state.pieContent = null
                state.barContent = null
            }
            state.requesting = store.getters.sseRequesting
        })

        watch(() => store.getters.askQContent, (val) => {
            if (val) {
                const res = store.getters.askQContent?.response
                const text = res?.content || res
                const graph = res?.graph
                const isPie = res?.graph?.type === 'pie'
                const isBar = res?.graph?.type === 'bar'

                const index = state.page.history?.length - 1

                // 更新文本
                // state.content = text
                state.page.history[index].answer = text
                state.id = res?.id
                // 更新图形
                if (isPie) {
                    state.pieContent = {
                        ...dataTransToPieData(graph),
                    }
                }
                if (isBar) {
                    state.barContent = {
                        ...graph,
                        barWidth: graph.x.length > 4 ? null : 80,
                    }
                }
            }
        })

        const showInput = computed(() => {
            const isCon = ['cus'].includes(props.AIType)
            return isCon
        })
        const contentLoading = computed(() => {
            const isShowLoading = state.requesting && showInput.value
            return isShowLoading && 'show-loading'
        })

        // 重写
        const reWrite = () => {
            const q = state.page.history[state.page.activeHistoryIndex]?.question
            generate(q)
        }
        // 生成文本
        const generate = (question = state.input) => {
            // state.content = ''
            state.showChart = false
            const history = state.page.history.map(item => {
                return [item.question, item.answer]
            })
            props.send(question, history)

            // 生成历史数据
            const data = {
                question: question,
                answer: 'AI生成中...',
            }
            state.page.history.push(data)
            
            nextTick(() => {
                state.page.activeHistoryIndex = state.page.history?.length > 0 ? state.page.history?.length - 1 : 0
                state.input = ''
            })
        }

        // 切换历史
        const toggleHistory = (type) => {
            if (type === 'minus') {
                if (state.page.activeHistoryIndex > 0) {
                    state.page.activeHistoryIndex -= 1
                }
            }
            else if (type === 'plus') {
                if (state.page.activeHistoryIndex < (state.page.history?.length - 1)) {
                    state.page.activeHistoryIndex += 1
                }
            }
        }
        const viewHistory = () => {
            modal({
                data: state.page.history,
                component: () => import('./historyList.vue'),
            })
        }
        const handleSend = () => {
            if (state.requesting) {
                ElMessage('AI生成中，请稍后')
                return
            }
            const noQuestion = showInput.value && !state.input
            if (noQuestion) {
                ElMessage('请输入问题')
                return
            }
            state.showContent = true
            generate()
        }
        const changeAdjust = (value) => {
            state.input = value

            nextTick(() => {
                handleSend()
                state.page.adjust = undefined
            })
        }
        const insertText = () => {
            const answer = state.page.history[state.page.activeHistoryIndex].answer
            props.insert(state.id, answer)
            destroy()
        }
        const replaceT = () => {
            const answer = state.page.history[state.page.activeHistoryIndex].answer
            props.replaceText(state.id, answer)
            destroy()
        }

        const destroy = () => {
            // 移除选中的文本样式
            const answer = state.page.history[state.page.activeHistoryIndex].answer
            const chooseList = document.getElementsByClassName('choose-text')
            const chooseL = chooseList.length
            for (let i = 0; i < chooseL; i++) { 
                chooseList[i].classList.remove('choose-text')
            }

            // 回调
            props.destroyCallback && props.destroyCallback(state.id, answer)

            // 移除dom
            const dom = document.getElementById('askQuestion')
            dom?.remove()
        }

        const init = () => {
            const isDirectRequest = !showInput.value
            if (isDirectRequest) {
                handleSend()
            }
        }

        onMounted(() => {
            init()
        })

        return {
            ...toRefs(state),
            handleSend,
            insertText,
            replaceT,
            generate,
            showInput,
            destroy,
            contentLoading,
            changeAdjust,
            toggleHistory,
            reWrite,
            viewHistory,
        }
    }
}
</script>

<style lang="scss" scoped>
.container {
    position: relative;
    width: 100%;
    display: flex;
    flex-direction: column;
    
    transition: all 0.3s ease-in-out;
    pointer-events: auto;
    user-select:none;

    border-radius: 16px;
    background-clip: padding-box, border-box;
    background-origin: padding-box, border-box;
    background-image: linear-gradient(to right, #FFF, #FFF), linear-gradient(169deg, rgba(255, 222.27875500917435, 255, 1), rgba(178.42223793268204, 177.14602321386337, 255, 1), rgba(137.09741860628128, 220.2231565117836, 226.16071790456772, 1));
    &.show {
        padding: 16px;
        overflow: hidden;
        border: 4px solid transparent;
    }
    .ask-bg {
        position: absolute;
        left: 0;
        bottom: 0;
        width: 100%;
        object-fit: cover;
        z-index: 0;
    }
}
.input-box {
    position: relative;
    padding: 8px 16px;
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;

    z-index: 1;
    box-sizing: border-box;
    border: 1px solid transparent;

    background-clip: padding-box, border-box;
    background-origin: padding-box, border-box;
    background-image: linear-gradient(260deg, rgba(221,245,253,1) 5%, rgba(210,245,249,1) 32%, rgba(218,241,252,1) 53%, rgba(218,241,252,1) 82%, rgba(123,182,248,1) 100%), linear-gradient(8deg, rgba(136.52655243873596, 184.70573276281357, 255, 1), rgba(245.48450499773026, 203.09733867645264, 255, 1), rgba(173.00000488758087, 160.00000566244125, 255, 0.25999999046325684));
    border-radius: 16px;
    :deep .input {
        background-color: transparent;
        .el-input__wrapper {
            background-color: transparent;
            box-shadow: unset;
        }
    }
    &.is-show-content {
        padding: 0 16px 0 0;
        background: #FFF;
        border: 1px solid #94C0FF;
        .bot,
        .say-hello {
            display: none !important;
        }
    }
    .bot {
        width: 42px;
        height: 42px;
        object-fit: cover;
    }
    .send {
        width: 26px;
        height: 26px;
        object-fit: cover;
        cursor: pointer;
    }
    .say-hello {
        position: absolute;
        top: -10px;
        left: 54px;
        padding: 0 8px;
        height: 20px;
        color: #FFF;
        line-height: 20px;
        border-radius: 8px 8px 8px 0;
        background: linear-gradient(206deg, #0168FB 36%, #0168FB 45%, rgba(1,172,251,0.3372) 71%, rgba(168,1,251,0.35) 97%);
    }
    .text {
        width: 100%;
        height: 100%;
        border: 0;
        outline: none;
        resize: none;
        background-color: transparent;
        font-size: 16px;
        line-height: 26px;
        padding: 10px;
        box-sizing: border-box;
        border: 0;
        outline: none;
    }
}
.filter-box.show {
    padding: 16px 26px 16px;
    flex: 1;
    overflow: hidden;

    transition: all 0.3s ease-in-out;
    z-index: 1;
    border: 2px solid #CAE7FF;
    border-radius: 16px;

    backdrop-filter: blur(6px);
    background-image: linear-gradient(180deg, rgba(255,255,255,0.5) 5%, rgba(255,255,255,0.325) 100%);
}
.content-box {
    // padding: 6px 16px 64px;
    flex: 1;
    overflow: hidden;
    min-height: 300px;

    transition: all 0.3s ease-in-out;
    z-index: 1;

    .content {
        margin-bottom: 6px;
        width: 100%;
        line-height: 28px;
        resize: none;
        border: unset;
        font-size: 16px;
        color: rgba(78, 90, 106, 1);
    }
    .btn-box {
        position: absolute;
        bottom: 34px;
        width: calc(100% - 32px);
        text-align: center;
    }
    .btn {
        min-width: 68px;
        padding: 0 8px;
        color: rgba(1, 104, 251, 1);
        line-height: 28px;
        background: transparent;
        border-radius: 4px;
        border: 1px solid rgba(1, 104, 251, 1);
        font-size: 16px;
        cursor: pointer;
        & +.btn {
            margin-left: 24px;
        }
        &[type="primary"] {
            color: #FFF;
            background: rgba(1, 104, 251, 1);
        }
    }
}
.close {
    // position: absolute;
    // top: 0;
    // right: 0;
    width: max-content;
    color: rgba(78, 90, 106, 1);
    font-size: 16px;
    line-height: 30px;
    cursor: pointer;
    .icon {
        margin-right: 4px;
        width: 16px;
        height: 16px;
        min-width: unset;
        min-height: unset;
        vertical-align: middle;
    }
    span {
        vertical-align: middle;
    }
}
.show-loading {
    &::after {
        content: "";
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0,0,0, 0.2);
        background-image: url('@/assets/img/aiDoc/loading.svg');
        background-repeat: no-repeat;
        background-size: 80px 80px;
        background-position: center;
        z-index: 11;
    }
}
.chart {
    margin-top: 30px;
    width: 100%;
    height: 300px;
    &.bar {
        height: 500px;
    }
}
.btn {
    width: 76px;
}
.input-container {
    z-index: 1;
}
.question {
    flex: 1;
    overflow: hidden;
    font-size: 16px;
    color: #1D212A;
    line-height: 28px;
}
.page {
    padding: 4px 10px;
    box-sizing: border-box;
    background: rgba(138, 141, 143, 0.1);
    border-radius: 4px;
    font-size: 16px;
    color: #4E5A6A;
}
</style>
