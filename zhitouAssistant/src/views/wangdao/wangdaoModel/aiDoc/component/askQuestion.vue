<template>
    <div class="container" :class="showContent && 'show'" contenteditable="false" id="askContainer">
        <div class="input-box" id="askInputBox" v-show="showInput">
            <img class="bot" src="@/assets/img/aiDoc/bot.png" alt="">
            <span class="say-hello">Hi !</span>
            <input type="text" class="text" placeholder="向AI助手提问你想了解的数据情况" v-model.trim="input" @keyup.enter="handleSend" />
            <img class="send" src="@/assets/img/aiDoc/send.png" alt="" @click="handleSend">
        </div>
        <div class="content-box" :class="contentLoading" v-show="showContent">
            <div id="content" class="content">{{ content }}</div>
            <div class="chart bar" id="askQChart" v-if="pieContent">
                <g-pie id="chart" :data="pieContent"></g-pie>
            </div>
            <div class="chart bar" id="askQChart" v-if="barContent">
                <g-bar id="chart" :data="barContent"></g-bar>
            </div>
            <!-- <div id="chart" class="chart" v-if="showChart"></div> -->
            <div class="btn-box">
                <button class="btn" @click="replaceT">替换</button>
                <button class="btn" @click="generate">重写</button>
                <button class="btn" type="primary" @click="insertText">插入</button>
                <div class="close" @click="destroy">
                    <img class="icon" src="@/assets/img/aiDoc/garbage.png" alt="">
                    <span>弃用</span>
                </div>
            </div>
        </div>
        <img class="ask-bg" v-if="showContent" src="@/assets/img/aiDoc/ask_bg.png" alt="">
    </div>
</template>

<script>
import { toRefs, reactive, watch, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts';
import store from '@/store'
import gPie from '@/components/statistics/pie/pie.vue' //饼形图
import gBar from '@/components/statistics/bar/bar.vue' //柱状图
import { ElMessage } from 'element-plus'
import { dataTransToPieData } from './service/editor'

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
            content: '',

            showContent: false,
            showChart: false,
            requesting: false,

            pieContent: null,
            barContent: null,
        })

        watch(() => store.getters.sseRequesting, (val) => {
            if (val) {
                state.content = 'AI生成中...'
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

                // 更新文本
                state.content = text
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
            const isCon = ['qa'].includes(props.AIType)
            return isCon
        })
        const contentLoading = computed(() => {
            const isShowLoading = state.requesting && showInput.value
            return isShowLoading && 'show-loading'
        })

        // 生成文本
        const generate = () => {
            state.content = ''
            state.showChart = false
            props.send(state.input)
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
        const insertText = () => {
            props.insert(state.id)
            destroy()
        }
        const replaceT = () => {
            props.replaceText(state.id, state.content)
            destroy()
        }

        const destroy = () => {
            // 移除选中的文本样式
            const chooseList = document.getElementsByClassName('choose-text')
            const chooseL = chooseList.length
            for (let i = 0; i < chooseL; i++) { 
                chooseList[i].classList.remove('choose-text')
            }

            // 回调
            props.destroyCallback && props.destroyCallback(state.id, state.content)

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
            handleSend,
            insertText,
            replaceT,
            generate,
            showInput,
            destroy,
            contentLoading,
            ...toRefs(state),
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
    margin-bottom: 24px;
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
.content-box {
    padding: 6px 16px 64px;
    flex: 1;
    overflow: hidden;
    min-height: 300px;

    transition: all 0.3s ease-in-out;
    z-index: 1;
    border: 2px solid #CAE7FF;
    border-radius: 16px;

    backdrop-filter: blur(6px);
    background-image: linear-gradient(180deg, rgba(255,255,255,0.5) 5%, rgba(255,255,255,0.325) 100%);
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
    .close {
        position: absolute;
        top: 0;
        right: 0;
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
</style>
