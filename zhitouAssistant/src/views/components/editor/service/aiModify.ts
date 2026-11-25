import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sse';
let sse // sse对象
let processCb // 回调函数
let startCb // 回调函数
let endCb // 回调函数

export const getAiModify = ({ data, onArticle, onStart, onEnd }) => {
    const param = {
        url: '/api/write/ai/modify',
        method: 'post',
        body: data
    }
    processCb = onArticle
    startCb = onStart
    endCb = onEnd
    sse = new sseService(param, processData, openCallback, closeCallback)
    sse.send()
}

const processData = (evt, customParams) => {
    if (!evt.data || !evt.event) {
        return
    }

    let data = null
    try {
        data = JSON.parse(evt.data)
    } catch (error) {
        console.log('error', error);
        return
    }

    // 开始推流
    if (evt.event === 'start') {
        startCb && startCb(data)
    }
    // 过程中
    else if (evt.event === 'message') {
        const content = data?.content
        if (content) {
            processCb && processCb(content)
        }
    }
    // 结束
    else if (evt.event === 'end') {
        endCb && endCb(data)
    }
    // 异常
    else if (evt.event === 'error') {
        processCb && processCb(data?.content)
    }
}
const openCallback = () => { }
const closeCallback = () => { }