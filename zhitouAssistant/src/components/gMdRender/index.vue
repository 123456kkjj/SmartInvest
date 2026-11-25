<!--
    需要高亮的文段，example: # hello world, ==此处是高亮内容==
    需要渲染echart图表，需isPrintEchart为true
-->
<template>
    <div class="markdown" :style="getRootLightStyle" ref="markdownRef" @click="handleClick">
        <template v-for="(block, i) in blockList" :key="i">
            <template v-if="block.type === 'html'">
                <div
                    v-for="(chunk, j) in getHtmlBlocks(block.content)"
                    :key="j"
                    :id="`math-chunk-${i}-${j}`"
                    data-math-chunk
                    v-html="chunk"
                />
            </template>
            <div v-else-if="block.type === 'echarts'" :id="block.id" class="w-full h-200 g-m-t-16 g-m-b-16 g-flex-center-center" ></div>
        </template>
    </div>
</template>
    
<script lang="ts">
import { defineComponent, ref, reactive, watch, nextTick, computed, toRefs, onBeforeUnmount, onMounted } from "vue"
import "highlight.js/styles/atom-one-dark.css"; // 代码高亮样式
import * as echarts from "echarts"
import { copyHandler, scrollToCenter, hexToRgba } from "@/utils"
import { decodeHTML, getBlocks, getChartOptions } from './utils'

export default defineComponent({
    props: {
        data: {
            type: String
        },
        highLightColor: {
            type: String,
            default: '#0068fb',
        },
        // 超过多少行自动隐藏
        clamp: {
            type: Number || String,
            default: 0,
        },
        padding: {
            type: String,
            default: '0',
        },
        overflowY: {
            type: String,
            default: 'auto',
        },
        isPrintEchart: {
            type: Boolean,
            default: true,
        },
    },
    setup(props) {
        const markdownRef = ref() // Markdown 渲染容器
        const chartInstances = new Map() // 图表实例
        const echartIdMap = new Map() // 缓存 ECharts 配置与其对应 ID
    
        const state = reactive({
            echartStartMark: '\\+\\+\\+echarts', // 图表开始标记
            echartEndMark: '\\+\\+\\+', // 图表结束标记
            blockList: [],
        })

        const chunkHashMap = new Map<string, string>()
        const chunkTimers = new Map()

        const hash = (str: string) => {
            let h = 0
            for (let i = 0; i < str.length; i++) {
                h = (Math.imul(31, h) + str.charCodeAt(i)) | 0
            }
            return h.toString()
        }

        // root样式
        const getRootLightStyle = computed(() => {
            const bgColor = hexToRgba(props.highLightColor, 0.15)
            const lineColor = props.highLightColor
            const style: Record<string, string> = {
                '--markdown-high-light-bg': bgColor,
                '--markdown-high-light-line': lineColor,
                'overflow-y': props.overflowY,
            }

            if (Number(props.clamp) > 0) {
                Object.assign(style, {
                    overflow: 'hidden',
                    'word-wrap': 'break-word',
                    'text-overflow': 'ellipsis',
                    '-webkit-line-clamp': '9',
                    '-webkit-box-orient': 'vertical',
                    display: '-webkit-box',
                })
            }
            return style
        })
        // 更新数据块数据（段落）
        const updateBlocks = () => {
            const blocks = getBlocks({
                rawText: props.data,
                startMark: state.echartStartMark,
                endMark: state.echartEndMark,
                echartIdMap: echartIdMap,
                lastBlockList: state.blockList,
            })
            
            nextTick(() => {
                state.blockList = blocks
            })
        }

        // 数据更新时
        watch(() => props.data, () => {
            if (!props.data) {
                state.blockList = []
                return
            }

            // 更新数据块数据（段落）
            updateBlocks()

            // 渲染图表，并滚动到高亮
            nextTick(() => {
                renderChart()

                setTimeout(() => {
                    renderMathJax()
                }, 0)
            })
        },{ immediate: true })


        // 重新渲染全文的数学公式
        const renderMathJax = () => {
            if (typeof window === 'undefined') return

            const mj = (window as any).MathJax
            const container = markdownRef.value
            if (!mj || !container) return

            const blocks = container.querySelectorAll('[data-math-chunk]')
            blocks.forEach((el: Element) => {
                const id = (el as HTMLElement).id
                const currentContent = el.innerHTML
                const newHash = hash(currentContent)

                // 若已有 hash 且未改变，则不触发定时器
                if (chunkHashMap.get(id) === newHash) return

                clearTimeout(chunkTimers.get(id))

                const timer = setTimeout(() => {
                    const latestContent = el.innerHTML
                    const latestHash = hash(latestContent)

                    if (chunkHashMap.get(id) !== latestHash) {
                        chunkHashMap.set(id, latestHash)
                        if (mj.typesetPromise) {
                            mj.typesetPromise([el])
                        } else if (mj.typeset) {
                            mj.typeset()
                        }
                    }
                }, 80)

                chunkTimers.set(id, timer)
            })
        }
        // 渲染图表，并滚动到高亮
        const renderChart = () => {
            state.blockList.forEach((block: any, i) => {
                if (block.type === 'echarts') {
                    if (block.diff) {
                        nextTick(() => {
                            renderEchart(block.id, block.content)
                        })
                    }
                }
            })

            nextTick(() => {
                scrollToHighLight()
            })
        }
        // 滚动至高亮
        const scrollToHighLight = () => {
            const el = markdownRef.value?.getElementsByTagName('mark')?.[0]
            if (el) scrollToCenter(markdownRef.value, el)
        }

        // 绘制echarts
        const renderEchart = (id: string, raw: string) => {
            const el = document.getElementById(id)
            if (!el) return

            const configStr = raw.replace(new RegExp(state.echartStartMark), '')
                .replace(new RegExp(state.echartEndMark), '')
                .trim()

            let option
            try {
                option = JSON.parse(configStr)
            } catch (e) {
                el.innerHTML = `<div style="color:red">图表配置错误</div>`
                return
            }

            if (chartInstances.has(id)) {
                chartInstances.get(id)!.dispose()
                chartInstances.delete(id)
            }

            const chart = echarts.init(el)
            const o = getChartOptions(option)

            chart.setOption(o)
            chartInstances.set(id, chart)
        }

        // 监听点击事件
        const handleClick = (event: MouseEvent) => {
            const copyBtn = (event.target as HTMLElement).closest('.copy-btn')
            if (copyBtn) {
                const code = decodeURIComponent(copyBtn.getAttribute('data-copy') || '')
                copyHandler(code)
                copyBtn.textContent = '✅ 已复制'
                setTimeout(() => (copyBtn.textContent = '复制'), 2000)
            }
        }

        // 解析 HTML 字符串为顶层元素 HTML 块
        const getHtmlBlocks = (html: string): string[] => {
            const container = document.createElement('div')
            container.innerHTML = decodeHTML(html)
            return Array.from(container.children).map(el => el.outerHTML)
        }
        // 监听组件卸载事件
        onBeforeUnmount(() => {
            // 释放图表实例
            chartInstances.forEach((chart) => chart.dispose())
            chartInstances.clear()
        })

        return {
            ...toRefs(state),
            markdownRef,
            getRootLightStyle,
            decodeHTML,
            handleClick,
            getHtmlBlocks,
        }
    },
})
</script>
    
<style lang="scss" scoped>
@import 'katex/dist/katex.min.css';
:deep(mark) {
    background-color: var(--markdown-high-light-bg) !important;
    text-decoration: underline 2px solid var(--markdown-high-light-line);
}
:deep .highlight-bg {
    background-color: var(--markdown-high-light-bg) !important;
    text-decoration: underline 2px solid var(--markdown-high-light-line);
}
:deep .hljs {
    border-radius: 0 0 6px 6px;
    padding: 12px;
    overflow-x: auto;
}
:deep .code-box {
    margin: 12px 0;
}
:deep .code-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 12px;
    height: 30px;
    background-color: #50505a;
    border-top-left-radius: 6px;
    border-top-right-radius: 6px;
    color: #fff;
    font-size: 15px;
    font-weight: 500;
}
:deep .copy-btn {
    cursor: pointer;
    transition: all 0.3s ease-in-out;
}
</style>