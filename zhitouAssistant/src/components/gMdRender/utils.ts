import he from "he"
import { copyHandler, scrollToCenter, hexToRgba } from "@/utils"
import hljs from "highlight.js";
import MarkdownIt from "markdown-it"
import Mark from "markdown-it-mark"
import markdownItAttrs from 'markdown-it-attrs'
import markdownTexmath from "markdown-it-texmath"
import barOptions from '@/components/statistics/bar/barOptions'
import pieOptions from '@/components/statistics/pie/pieOptions'
import areaLineOptions from '@/components/statistics/areaLine/areaLineOptions'

const markdown = new MarkdownIt({
    highlight: (str, lang) => transferToDom(str, lang),
}).use(Mark).use(markdownItAttrs)


export const decodeHTML = (html: string) => he.decode(html)
export const transferToDom = (str: string, lang: string) => {
    const encode = encodeURIComponent(str)
    return `<div class="code-box"><div class="code-header"><span>${lang || 'Code'}</span><span class="copy-btn" data-copy="${encode}">复制</span></div><pre class="hljs"><code class="code">${transferToCode(str, lang)}</code></pre></div>`
}

export const transferToCode = (str: string, lang: string) => {
    try {
        return hljs.highlight(str, { language: lang }).value
    } catch {
        return markdown.utils.escapeHtml(str)
    }
}

// 切分mardown中echart的内容
export const splitMarkdown = (startMark, endMark, raw: string) => {
    const reg = new RegExp(`(${startMark}[\\s\\S]*?${endMark})`, 'g')
    return raw.split(reg).filter(Boolean)
}

// 生成唯一 ID 的函数
export const generateUniqueId = () => {
    return 'echart-' + Date.now() + '-' + Math.random().toString(36).substr(2, 8)
}

// 获取内容切分的文本块
export const getBlocks = ({ rawText, startMark, endMark, echartIdMap, lastBlockList }) => {
    const raw = rawText
    const blocks = splitMarkdown(startMark, endMark, raw)
    const results = []

    blocks.map((block, index) => {
        const isEchart = block.match(new RegExp(startMark))
        let isJSON = false
        try {
            JSON.parse(block.trim())
            isJSON = true
        } catch (e) {
            isJSON = false
        }

        // echart
        if (isEchart) {
            const jsonPart = block
                .replace(new RegExp(startMark), '')
                .replace(new RegExp(endMark), '')
                .trim()

            let isValidJson = false
            try {
                JSON.parse(jsonPart)
                isValidJson = true
            } catch (e) {
                isValidJson = false
            }

            if (isValidJson) {
                // 如果之前已经为相同的内容分配过 id，就复用
                let id = echartIdMap.get(jsonPart)
                if (!id) {
                    id = generateUniqueId()
                    echartIdMap.set(jsonPart, id)
                }
                const diff = block !== lastBlockList[index]?.content
                results.push({ type: 'echarts', content: block, id, diff })
            } else {
                results.push({ type: 'html', content: markdown.render(block) })
            }
        }
        // json
        else if (isJSON) {
            results.push({
                type: 'html',
                content: transferToDom(block.trim(), 'JSON')
            })
        }
        else {
            results.push({ type: 'html', content: markdown.render(block) })
        }
    })

    return results
}

export const getChartOptions = (option) => {
    const isBar = option.series?.[0]?.type === 'bar'
    const isPie = option.series?.[0]?.type === 'pie'
    const isAreaLine = option.series?.[0]?.type === 'line'

    // 柱状图
    if (isBar) {
        const o = {
            // 配置默认值
            ...barOptions,

            title: {
                ...barOptions.title,
                ...option.title,
            },
            series: [
                {
                    ...barOptions.series[0],
                    data: option.series[0].data,
                    name: option.series[0].name,
                }
            ],
            xAxis: {
                ...barOptions.xAxis,
                data: option.xAxis.data,
            },
        }
        return o
    }
    // 饼图
    else if (isPie) {
        const o = {
            // 配置默认值
            ...pieOptions,

            title: {
                ...barOptions.title,
                ...option.title,
            },
            series: [
                {
                    ...pieOptions.series[0],
                    data: option.series[0].data,
                    name: option.series[0].name,
                }
            ],
        }
        return o
    }
    // 折线图
    else if (isAreaLine) {
        const o = {
            // 配置默认值
            ...areaLineOptions,
    
            title: {
                ...barOptions.title,
                ...option.title,
            },
            series: [
                {
                    ...areaLineOptions.series[0],
                    data: option.series[0].data,
                    name: option.series[0].name,
                }
            ],
            xAxis: [
                {
                    ...areaLineOptions.xAxis,
                    data: option.xAxis?.data,
                }
            ],
        }
        return o
    }
    // 无指定类型的，返回原始数据
    else {
        return option
    }
}
