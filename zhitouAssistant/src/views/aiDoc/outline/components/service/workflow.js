/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-07-28 15:37:25
 * @FilePath: \zhitouAssistant\src\views\aiDoc\docEditor\service\article.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sse';
import { registerAgentTask, unregisterAgentTask } from '@/utils/agentTask';
import { ElMessage } from 'element-plus';
let sse // sse对象
let processCb // 回调函数
let startCb // 回调函数
let endCb // 回调函数
let errorCb // 回调函数
let currentConfig = {} // 当前请求配置（停止响应时取 user/header/url）
let currentTaskId = '' // 当前流式任务 ID

export const getOutLineWorkFlow = ({ onPending, onStart, onEnd, onFormEmpty, onError,config = {} }) => {
    // const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
    // if (Object.keys(aiDocForm)?.length == 0) {
    //     ElMessage.warning('请返回AI写作，生成文章信息')
    //     onFormEmpty()
    //     return
    // }
    currentConfig = config
    currentTaskId = ''
    let param = {
        header:config.header,
        url: config.url , // 使用config.url或默认值
        method: config.method || 'post', // 使用config.method或默认值
        body: config.body //|| aiDocForm // 使用config.body或默认aiDocForm
    }

    processCb = onPending
    startCb = onStart
    endCb = onEnd
    errorCb = onError
    sse = new sseService(param, processData, openCallback, closeCallback, {}, errorCallback)
    sse.send()
}

const processData = (evt, customParams) => {
    if (!evt.data ) {
        return
    }
    /**
     * workflow_started :工作流开始执行
     * node_started:节点开始执行
     * node_finished:节点执行结束
     * text_chunk:文本片段
     * workflow_finished:工作流执行结束
     */
    let data = null
    try {
        data = JSON.parse(evt.data)
        //  console.log('-----》',data);
        // 首个含 task_id 的分块到达时登记任务，供页面刷新/路由返回时停止响应
        if (data.task_id) {
            currentTaskId = data.task_id
            registerAgentTask(data.task_id, {
                user: currentConfig.body?.user || '',
                header: currentConfig.header || '',
                requestUrl: currentConfig.url || '',
                abort: () => sse && sse.abort(true), // 静默中断，不触发"网络繁忙"提示
            })
        }
        // 开始推流
        if (data.event === 'workflow_started') {
            const d = {
                ...data,
            }
            startCb && startCb(d)
        }
        // 过程中
        else if (data.event === 'text_chunk') {
            const content = data
            if (content) {
                processCb && processCb(content)
            }
            if (data) {
                processCb && processCb(data)
            }
        }
        
        // else if (data.event === 'node_finished') {
        //     endCb && endCb(data)
        // }
        // 结束
        else if (data.event === 'workflow_finished') {
            unregisterAgentTask(data.task_id || currentTaskId)
            endCb && endCb(data)
        }
        // 异常
        else if (data.event === 'error') {
            unregisterAgentTask(data.task_id || currentTaskId)
            errorCb && errorCb(data)
        }
    } catch (error) {
        console.log('error', error);
        return
    }
    
}

const openCallback = () => {
    // startCb && startCb()
 }
const closeCallback = () => {
    // 流关闭（含主动中断）：注销任务，避免误停止已完成的响应
    unregisterAgentTask(currentTaskId)
}
const errorCallback = () => {
    unregisterAgentTask(currentTaskId)
    errorCb && errorCb({})
}