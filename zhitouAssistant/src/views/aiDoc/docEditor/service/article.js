/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-07-21 14:09:28
 * @FilePath: \zhitouAssistant\src\views\aiDoc\docEditor\service\article.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sse';
import { ElMessage } from 'element-plus';
let sse // sse对象
let processCb // 回调函数
let startCb // 回调函数
let endCb // 回调函数
let errorCb // 回调函数

export const getArticle = ({ onArticle, onStart, onEnd, onFormEmpty, onError,config = {} }) => {
    const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
    if (Object.keys(aiDocForm)?.length == 0) {
        ElMessage.warning('请返回AI写作，生成文章信息')
        onFormEmpty()
        return
    }

    let param = {
        url: config.url || '/api/write/ai/article', // 使用config.url或默认值
        method: config.method || 'post', // 使用config.method或默认值
        body: config.body || aiDocForm // 使用config.body或默认aiDocForm
    }

    processCb = onArticle
    startCb = onStart
    endCb = onEnd
    errorCb = onError
    sse = new sseService(param, processData, openCallback, closeCallback, {}, errorCallback)
    sse.send()
}

const processData = (evt, customParams) => {
    const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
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
        const d = {
            ...data,
            title: aiDocForm.title,
        }
        startCb && startCb(d)
    }
    // 过程中
    else if (evt.event === 'message') {
        const content = data?.content
        if (content) {
            processCb && processCb(content)
        }
        if (data) {
            processCb && processCb(data)
        }
    }
    // 结束
    else if (evt.event === 'end') {
        endCb && endCb(data)
    }
    else if (evt.event === 'close') {
        endCb && endCb(data)
    }
    // 异常
    else if (evt.event === 'error') {
        errorCb && errorCb(data?.content)
    }
}

const openCallback = () => {
    startCb && startCb()
 }
const closeCallback = () => {
     endCb && endCb({})
}
const errorCallback = () => {
    errorCb && errorCb({})
}