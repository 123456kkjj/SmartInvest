import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sse';
let sse // sse对象
let processCb // 回调函数
let startCb // 回调函数
let endCb // 回调函数
let errorCb // 回调函数

interface SendMessageParams {
    data: any
    onProgress: (data: any) => void
    onStart: (data: any) => void
    onEnd: (data: any) => void
    onError?: (data: any) => void // 可选属性
}
export const sendMessage = ({ data, onProgress, onStart, onEnd, onError }: SendMessageParams) => {
    const param = {
        url: process.env.VUE_APP_APIHOST + '/write/ai/ai-chat',
        method: 'post',
        body: data
    }
    processCb = onProgress
    startCb = onStart
    endCb = onEnd
    errorCb = onError
    sse = new sseService(param, processData, openCallback, closeCallback)
    sse.send()
}

const processData = (evt, customParams) => {
    // console.log(evt.event === 'start')
    // if(!evt.data){
    //     return
    // }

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
        return
    }
    // 过程中
    if (evt.event === 'message') {
        processCb && processCb(data)
        return
    }
    // 结束
    if (evt.event === 'end') {
        endCb && endCb(data)
        return
    }
    // ERROR
    if (evt.event === 'error') {
        errorCb && errorCb(data)
        return
    }

}
const openCallback = () => {}
const closeCallback = () => {}