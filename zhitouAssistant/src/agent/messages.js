/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-08-05 15:33:41
 * @FilePath: \zhitouAssistant\src\views\aiDoc\docEditor\service\article.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import { sseService, setErrorMessage, setTiper, clearTiper } from '@/utils/sse';
import { registerAgentTask, unregisterAgentTask } from './task';
import { ElMessage } from 'element-plus';
let sse // sse对象
let processCb // 回调函数
let startCb // 回调函数
let endCb // 回调函数
let closeCb // 回调函数
let errorCb // 回调函数
let currentConfig = {} // 当前请求配置（停止响应时取 user/header/url）
let currentTaskId = '' // 当前流式任务 ID
let settled = false // 本轮是否已收到结束/错误/关闭，避免重复回调

export const chatMessages = ({ onPending, onStart, onEnd, onClose, onError,config = {} }) => {
    // const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
    // if (Object.keys(aiDocForm)?.length == 0) {
    //     ElMessage.warning('请返回AI写作，生成文章信息')
    //     onFormEmpty()
    //     return
    // }
    currentConfig = config
    currentTaskId = ''
    settled = false
    let param = {
        header:config.header,
        url: config.url , // 使用config.url或默认值
        method: config.method || 'post', // 使用config.method或默认值
        body: config.body //|| aiDocForm // 使用config.body或默认aiDocForm
    }

    processCb = onPending
    startCb = onStart
    endCb = onEnd
    closeCb = onClose
    errorCb = onError
    sse = new sseService(param, processData, openCallback, closeCallback, {}, errorCallback)
    sse.send()
}

const processData = (evt, customParams) => {
    // console.log('evt--',evt);
    if (!evt.data ) {
        return
    }
    /**
     * workflow_started :工作流开始执行
     * node_started:节点开始执行
     * node_finished:节点执行结束
     * message:LLM 返回文本块事件
     * agent_message:Agent 模式下 LLM 返回文本块事件（与 message 同等处理）
     * agent_thought:Agent 思考内容事件（不展示，直接忽略）
     * workflow_finished:工作流执行结束
     * message_end:消息结束事件收到此事件则代表流式返回结束。
     * error:错误
     * ping：每 10s 一次的 ping 事件，保持连接存活。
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
        // 过程中：message = LLM 文本块（chatbot/workflow）；agent_message = Agent 模式回答文本块
        else if (data.event === 'message' || data.event === 'agent_message') {
            const content = data
            if (content) {
                processCb && processCb(content)
            }
        }
        // agent_thought（Agent 思考内容）等其余事件不进入回答流，无需处理
        // 工作流结束
        else if (data.event === 'workflow_finished') {
            settled = true
            unregisterAgentTask(data.task_id || currentTaskId)
            endCb && endCb(data)
        }
        // 关闭
        else if (data.event === 'message_end') {
            settled = true
            unregisterAgentTask(data.task_id || currentTaskId)
            closeCb && closeCb(data)
        }
        // 异常
        else if (data.event === 'error') {
            settled = true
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
    // 连接已关闭但未收到结束/错误事件时，通知页面清理“生成中”状态
    if (!settled) {
        settled = true
        closeCb && closeCb({ closed: true })
    }
}
const errorCallback = (err) => {
    unregisterAgentTask(currentTaskId)
    errorCb && errorCb(err || {})
}