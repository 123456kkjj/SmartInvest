/*
 * 智能体流式任务注册表
 * Dify 流式请求（workflows/run、chat-messages）在收到首个含 task_id 的分块时登记，
 * 页面刷新/关闭或路由切换（返回）时统一调用 Dify 停止接口并中断本地流，避免智能体继续生成。
 * 停止接口：POST /v1/workflows/tasks/:task_id/stop（工作流）、POST /v1/chat-messages/:task_id/stop（对话），
 * body 传 { user }，必须与发起请求时的 user 保持一致。
 */
import { axiosWithHeaders } from '@/utils/header'

export interface AgentTask {
    taskId: string
    user: string // 用户标识，须与发起请求时的 user 一致
    header: string // Dify 应用 ApiKey（Bearer xxx）
    stopUrl: string
    abort?: () => void // 本地 SSE 流中断
}

// 进行中的任务：taskId → 停止所需信息
const activeTasks = new Map<string, AgentTask>()

// 由请求地址推导停止接口：工作流 → workflows/tasks/:task_id/stop；对话 → chat-messages/:task_id/stop
const buildStopUrl = (requestUrl = '', taskId: string) => {
    if (requestUrl.includes('workflows/run')) return `v1/workflows/tasks/${taskId}/stop`
    return `v1/chat-messages/${taskId}/stop`
}

// 登记任务（流式分块中拿到 task_id 后调用，幂等）
export const registerAgentTask = (taskId: string, options: { user?: string; header?: string; requestUrl?: string; abort?: () => void }) => {
    if (!taskId || activeTasks.has(taskId)) return
    activeTasks.set(taskId, {
        taskId,
        user: options.user || '',
        header: options.header || '',
        stopUrl: buildStopUrl(options.requestUrl, taskId),
        abort: options.abort,
    })
}

// 注销任务（流正常结束/出错时调用，避免误停止已完成的响应）
export const unregisterAgentTask = (taskId?: string) => {
    if (taskId) activeTasks.delete(taskId)
}

// 停止单个任务：keepalive 场景（页面卸载中）用 fetch keepalive 保证请求发出，常规场景走 axios
const stopTask = (task: AgentTask, keepalive = false) => {
    const body = JSON.stringify({ user: task.user })
    if (keepalive) {
        fetch(task.stopUrl, {
            method: 'POST',
            keepalive: true,
            headers: { Authorization: task.header, 'Content-Type': 'application/json' },
            body,
        }).catch(() => {})
    } else {
        axiosWithHeaders({
            headers: { Authorization: task.header, 'Content-Type': 'application/json' },
            url: task.stopUrl,
            method: 'post',
            data: { user: task.user },
        }).catch(() => {})
    }
}

// 停止全部进行中任务（路由切换/页面刷新时调用）：通知 Dify 停止 + 中断本地 SSE 流
export const stopAllAgentTasks = (options: { keepalive?: boolean } = {}) => {
    if (!activeTasks.size) return
    activeTasks.forEach((task) => {
        stopTask(task, options.keepalive)
        task.abort?.()
    })
    activeTasks.clear()
}

// 页面刷新/关闭：keepalive 保证卸载过程中请求仍能发出（两个事件都会触发，第二次为空操作）
window.addEventListener('pagehide', () => stopAllAgentTasks({ keepalive: true }))
window.addEventListener('beforeunload', () => stopAllAgentTasks({ keepalive: true }))
