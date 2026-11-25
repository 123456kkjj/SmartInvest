import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sse';
import { ElMessage } from 'element-plus';
let sse // sse对象
let processCb // 回调函数
let startCb // 回调函数
let endCb // 回调函数
let errorCb // 回调函数

export const getArticle = ({ onArticle, onStart, onEnd, onFormEmpty, onError }) => {
    const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
    if (Object.keys(aiDocForm)?.length == 0) {
        ElMessage.warning('请返回AI写作，生成文章信息')
        onFormEmpty()
        return
    }

    let param = {
        url: '/api/write/ai/article',
        method: 'post',
        body: aiDocForm
    }

    processCb = onArticle
    startCb = onStart
    endCb = onEnd
    errorCb = onError
    sse = new sseService(param, processData, openCallback, closeCallback, {}, errorCallback)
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
        errorCb && errorCb(data?.content)
    }
}

const openCallback = () => { }
const closeCallback = () => {
}
const errorCallback = () => {
    errorCb && errorCb({})
}