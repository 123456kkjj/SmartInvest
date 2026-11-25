package com.grgbanking.wangdao.agent.event;

import java.util.Map;

/**
 * 阻塞模式事件收集器: 不推送任何事件, 只记录最终结果
 * <p>用于 response_mode=blocking 的调用(workflows/run 直接返回 JSON)。</p>
 */
public class BlockingDifyEventPublisher implements DifyEventPublisher {

    private String status;
    private Map<String, Object> outputs;
    private String errorMessage;

    @Override
    public void workflowStarted(String taskId, String workflowRunId) {
        // 阻塞模式无需处理
    }

    @Override
    public void textChunk(String taskId, String text) {
        // 阻塞模式无需处理
    }

    @Override
    public void workflowFinished(String taskId, String workflowRunId, String status,
                                 Map<String, Object> outputs, String errorMessage) {
        this.status = status;
        this.outputs = outputs;
        this.errorMessage = errorMessage;
    }

    @Override
    public void error(String taskId, String code, String message) {
        this.status = "failed";
        this.errorMessage = message;
    }

    public String getStatus() {
        return status;
    }

    public Map<String, Object> getOutputs() {
        return outputs;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
