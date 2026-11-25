package com.grgbanking.wangdao.agent.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.core.AgentTaskContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * SSE 实现的事件发布器: 每个事件一行 data: {json}, 由 SseEmitter 推送
 * <p>发送失败(客户端断开)时请求停止任务, 避免无效生成。</p>
 */
@Slf4j
public class SseDifyEventPublisher implements DifyEventPublisher {

    private static final String EV_WORKFLOW_STARTED = "workflow_started";
    private static final String EV_MESSAGE = "message";
    private static final String EV_WORKFLOW_FINISHED = "workflow_finished";
    private static final String EV_MESSAGE_END = "message_end";
    private static final String EV_ERROR = "error";

    private final SseEmitter emitter;
    private final ObjectMapper objectMapper;
    private final AgentTaskContext taskContext;
    private volatile boolean completed;

    public SseDifyEventPublisher(SseEmitter emitter, ObjectMapper objectMapper, AgentTaskContext taskContext) {
        this.emitter = emitter;
        this.objectMapper = objectMapper;
        this.taskContext = taskContext;
    }

    @Override
    public void workflowStarted(String taskId, String workflowRunId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", workflowRunId);
        data.put("created_at", System.currentTimeMillis() / 1000);
        send(EV_WORKFLOW_STARTED, taskId, workflowRunId, data, null);
    }

    @Override
    public void textChunk(String taskId, String text) {
        // Dify 契约: message 事件的 answer 位于事件体顶层(非 data 内), 前端 processData 直接取 data.answer
        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("answer", text);
        extra.put("created_at", System.currentTimeMillis() / 1000);
        send(EV_MESSAGE, taskId, null, null, extra);
    }

    @Override
    public void workflowFinished(String taskId, String workflowRunId, String status,
                                 Map<String, Object> outputs, String errorMessage) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", workflowRunId);
        data.put("status", status);
        data.put("outputs", outputs);
        data.put("error", errorMessage);
        data.put("elapsed_time", 0);
        data.put("total_tokens", 0);
        data.put("created_at", System.currentTimeMillis() / 1000);
        send(EV_WORKFLOW_FINISHED, taskId, workflowRunId, data, null);
        complete();
    }

    @Override
    public void error(String taskId, String code, String message) {
        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("code", code);
        extra.put("message", message);
        send(EV_ERROR, taskId, null, null, extra);
        complete();
    }

    @Override
    public void messageEnd(String taskId, String conversationId) {
        // Dify 契约: message_end 的 conversation_id 位于事件体顶层, 前端据此续接多轮会话
        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("id", UUID.randomUUID().toString());
        extra.put("conversation_id", conversationId);
        extra.put("created_at", System.currentTimeMillis() / 1000);
        send(EV_MESSAGE_END, taskId, null, null, extra);
        complete();
    }

    /**
     * 统一发送: body = {event, task_id, workflow_run_id?, data?, ...extra}
     */
    private void send(String event, String taskId, String workflowRunId,
                      Map<String, Object> data, Map<String, Object> extra) {
        if (completed) {
            return;
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("event", event);
        body.put("task_id", taskId);
        if (workflowRunId != null) {
            body.put("workflow_run_id", workflowRunId);
        }
        if (data != null) {
            body.put("data", data);
        }
        if (extra != null) {
            body.putAll(extra);
        }
        try {
            emitter.send(SseEmitter.event().data(objectMapper.writeValueAsString(body)));
        } catch (IOException | IllegalStateException e) {
            // 客户端断开: 停止任务, 结束推送
            completed = true;
            if (taskContext != null) {
                taskContext.requestStop();
            }
            log.warn("SSE 发送失败(客户端可能已断开), 已停止任务 {}: {}", taskId, e.getMessage());
        }
    }

    private void complete() {
        if (!completed) {
            completed = true;
            emitter.complete();
        }
    }
}
