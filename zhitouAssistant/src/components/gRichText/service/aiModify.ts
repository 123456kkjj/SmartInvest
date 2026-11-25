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
    if(!evt.data){
        return
    }

    let data = null
    try {
        data = JSON.parse(evt.data)
    } catch (error) {
        console.log('error', error);
        return
    }

    const articleContent = data?.response
    // 开始推流
    if (data.code === 1) {
        startCb && startCb(data.params)
        return
    }
    // 过程中
    if (articleContent) {
        processCb && processCb(articleContent)
        return
    }
    // 结束
    if (data.code === 0) {
        endCb && endCb(data.params)
        return
    }
    // 结束
    if (data.code === 500) {
        processCb && processCb(articleContent)
        return
    }

}
const openCallback = () => {}
const closeCallback = () => {}