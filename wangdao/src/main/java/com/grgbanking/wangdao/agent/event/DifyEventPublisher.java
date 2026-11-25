package com.grgbanking.wangdao.agent.event;

import java.util.Map;

/**
 * Dify 协议事件发布器: 将智能体执行过程转为前端已兼容的事件流
 * <p>事件契约与前端 utils/sse.ts + messages.js 对齐:
 * workflow_started / message / workflow_finished / error。</p>
 */
public interface DifyEventPublisher {

    /** 工作流开始 */
    void workflowStarted(String taskId, String workflowRunId);

    /**
     * 正文文本块
     * <p>以 Dify message 事件格式发布(前端 chatMessages 的 onPending 分支消费)。</p>
     */
    void textChunk(String taskId, String text);

    /**
     * 工作流结束
     *
     * @param status       succeeded / failed / stopped
     * @param outputs      输出变量(成功时非空)
     * @param errorMessage 失败原因(成功为 null)
     */
    void workflowFinished(String taskId, String workflowRunId, String status,
                          Map<String, Object> outputs, String errorMessage);

    /** 流级别错误事件(前端 error 分支消费) */
    void error(String taskId, String code, String message);

    /**
     * 消息结束(chat 模式): 回传 conversation_id 供前端续接多轮
     * <p>默认空实现, 不影响仅工作流模式(workflow)的发布器。</p>
     */
    default void messageEnd(String taskId, String conversationId) {
    }
}
