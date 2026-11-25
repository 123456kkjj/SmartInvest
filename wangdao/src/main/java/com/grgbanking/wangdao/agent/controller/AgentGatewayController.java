package com.grgbanking.wangdao.agent.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.agent.core.AgentTaskContext;
import com.grgbanking.wangdao.agent.core.AgentTaskRegistry;
import com.grgbanking.wangdao.agent.event.BlockingDifyEventPublisher;
import com.grgbanking.wangdao.agent.event.SseDifyEventPublisher;
import com.grgbanking.wangdao.agent.handler.AgentWorkflowContext;
import com.grgbanking.wangdao.agent.handler.AgentWorkflowHandler;
import com.grgbanking.wangdao.agent.model.ChatMessageRequest;
import com.grgbanking.wangdao.agent.model.WorkflowsRunRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 智能体网关(Dify 协议兼容层)
 * <p>
 * 以代码实现替代 Dify 平台, 保持前端调用契约不变:
 * <ul>
 *   <li>POST /v1/workflows/run        — 执行工作流(streaming= SSE / blocking= JSON)</li>
 *   <li>POST /v1/chat-messages         — 多轮对话(SSE, 带 conversation_id 记忆)</li>
 *   <li>GET  /v1/info                  — 应用信息(前端取应用名作为 agentUser)</li>
 *   <li>POST /v1/chat-messages/{id}/stop        — 停止生成(前端 agentTask 使用)</li>
 *   <li>POST /v1/workflows/tasks/{id}/stop      — 停止生成(Dify workflow 官方路径)</li>
 * </ul>
 * 应用路由: Authorization(Bearer AppKey) → agent.apps.<name>.api-key → handler Bean。
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/v1")
public class AgentGatewayController {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String RESPONSE_MODE_BLOCKING = "blocking";

    private final AgentProperties properties;
    private final AgentTaskRegistry taskRegistry;
    private final ObjectMapper objectMapper;
    private final ThreadPoolTaskExecutor taskExecutor;
    private final List<AgentWorkflowHandler> handlerBeans;

    /** handler Bean 索引: name → handler */
    private final Map<String, AgentWorkflowHandler> handlers = new HashMap<>();
    /** AppKey 索引: apiKey(裸值) → 应用名 */
    private final Map<String, String> apiKeyIndex = new HashMap<>();

    public AgentGatewayController(AgentProperties properties,
                                  AgentTaskRegistry taskRegistry,
                                  ObjectMapper objectMapper,
                                  @Qualifier("agentTaskExecutor") ThreadPoolTaskExecutor taskExecutor,
                                  List<AgentWorkflowHandler> handlerBeans) {
        this.properties = properties;
        this.taskRegistry = taskRegistry;
        this.objectMapper = objectMapper;
        this.taskExecutor = taskExecutor;
        this.handlerBeans = handlerBeans;
    }

    @PostConstruct
    public void init() {
        for (AgentWorkflowHandler handler : handlerBeans) {
            handlers.put(handler.name(), handler);
        }
        properties.getApps().forEach((name, config) -> {
            if (config.getApiKey() != null && !config.getApiKey().isEmpty()) {
                apiKeyIndex.put(config.getApiKey(), name);
            }
        });
        log.info("Agent 网关初始化完成: 应用={} (已注册 handler={})", apiKeyIndex.size(), handlers.keySet());
        // 配置了应用但没有对应 handler 的, 启动即暴露(快速失败)
        for (String appName : properties.getApps().keySet()) {
            if (!handlers.containsKey(appName)) {
                log.warn("应用 [{}] 已配置但缺少对应 AgentWorkflowHandler", appName);
            }
        }
    }

    /**
     * 执行工作流
     */
    @PostMapping("/workflows/run")
    public Object runWorkflow(@RequestBody WorkflowsRunRequest body, HttpServletRequest request) {
        String appName = resolveAppName(request);
        AgentProperties.AppConfig appConfig = properties.getApps().get(appName);
        AgentWorkflowHandler handler = handlers.get(appName);
        if (appConfig == null || handler == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorBody("app_not_found", "未配置的智能体应用: " + appName));
        }
        if (body.getInputs() == null) {
            body.setInputs(Collections.emptyMap());
        }
        AgentTaskContext task = taskRegistry.register();
        AgentWorkflowContext context = new AgentWorkflowContext(
                body.getInputs(), appConfig, task, null);

        if (RESPONSE_MODE_BLOCKING.equalsIgnoreCase(body.getResponseMode())) {
            return runBlocking(handler, context, task);
        }
        return runStreaming(handler, context, task);
    }

    /**
     * 多轮对话(chat 模式): 强制流式返回, 结束时回传 conversation_id
     */
    @PostMapping("/chat-messages")
    public Object chatMessages(@RequestBody ChatMessageRequest body, HttpServletRequest request) {
        String appName = resolveAppName(request);
        AgentProperties.AppConfig appConfig = properties.getApps().get(appName);
        AgentWorkflowHandler handler = handlers.get(appName);
        if (appConfig == null || handler == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorBody("app_not_found", "未配置的智能体应用: " + appName));
        }
        Map<String, Object> inputs = new LinkedHashMap<>();
        if (body.getInputs() != null) {
            inputs.putAll(body.getInputs());
        }
        inputs.put("query", body.getQuery());
        inputs.put("conversation_id", body.getConversationId());
        inputs.put("user", body.getUser());
        // 文档边界: 会话按「用户 + 文档」隔离, 换文档重置(防串话)
        inputs.put("doc_id", body.getDocId());

        AgentTaskContext task = taskRegistry.register();
        AgentWorkflowContext context = new AgentWorkflowContext(inputs, appConfig, task, null);
        return runStreaming(handler, context, task);
    }

    /**
     * 应用信息(前端用作 agentUser 的应用名)
     */
    @GetMapping("/info")
    public Object appInfo(HttpServletRequest request) {
        String appName = resolveAppName(request);
        AgentProperties.AppConfig appConfig = properties.getApps().get(appName);
        if (appConfig == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorBody("app_not_found", "未配置的智能体应用: " + appName));
        }
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", appConfig.getName() != null ? appConfig.getName() : appName);
        info.put("description", "");
        return info;
    }

    /**
     * 停止生成(chat-messages 路径, 前端 agentTask 使用)
     */
    @PostMapping("/chat-messages/{taskId}/stop")
    public Map<String, String> stopChat(@PathVariable String taskId) {
        return stop(taskId);
    }

    /**
     * 停止生成(workflow 官方路径)
     */
    @PostMapping("/workflows/tasks/{taskId}/stop")
    public Map<String, String> stopWorkflow(@PathVariable String taskId) {
        return stop(taskId);
    }

    // ------------------------------------------------------------------
    // internal
    // ------------------------------------------------------------------

    private Object runStreaming(AgentWorkflowHandler handler, AgentWorkflowContext prototype,
                                AgentTaskContext task) {
        SseEmitter emitter = new SseEmitter(0L);
        SseDifyEventPublisher publisher = new SseDifyEventPublisher(emitter, objectMapper, task);
        AgentWorkflowContext context = new AgentWorkflowContext(
                prototype.getInputs(), prototype.getAppConfig(), task, publisher);
        taskExecutor.execute(() -> {
            try {
                handler.handle(context);
            } catch (Exception e) {
                log.error("智能体任务执行异常: {}", e.getMessage(), e);
                publisher.error(task.getTaskId(), "internal_error", e.getMessage());
            } finally {
                taskRegistry.unregister(task.getTaskId());
            }
        });
        return emitter;
    }

    private Object runBlocking(AgentWorkflowHandler handler, AgentWorkflowContext prototype,
                               AgentTaskContext task) {
        BlockingDifyEventPublisher publisher = new BlockingDifyEventPublisher();
        AgentWorkflowContext context = new AgentWorkflowContext(
                prototype.getInputs(), prototype.getAppConfig(), task, publisher);
        try {
            handler.handle(context);
        } finally {
            taskRegistry.unregister(task.getTaskId());
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", UUID.randomUUID().toString());
        data.put("workflow_id", task.getTaskId());
        data.put("status", publisher.getStatus());
        data.put("outputs", publisher.getOutputs());
        data.put("error", publisher.getErrorMessage());
        data.put("elapsed_time", 0);
        data.put("total_tokens", 0);
        data.put("created_at", System.currentTimeMillis() / 1000);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("workflow_run_id", UUID.randomUUID().toString());
        response.put("task_id", task.getTaskId());
        response.put("data", data);
        return response;
    }

    private Map<String, String> stop(String taskId) {
        boolean stopped = taskRegistry.stop(taskId);
        return Collections.singletonMap("result", stopped ? "success" : "not_found");
    }

    /**
     * Key 解析失败 → 401(前端 sse.ts 的 onopen 非 2xx 分支会触发 errorCallback)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(errorBody("unauthorized", e.getMessage()));
    }

    /**
     * 从 Authorization 头解析应用名(兼容 Bearer 前缀与裸 Key)
     */
    private String resolveAppName(HttpServletRequest request) {
        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth == null || auth.trim().isEmpty()) {
            throw new IllegalArgumentException("缺少 Authorization 头");
        }
        String key = auth.trim();
        if (key.startsWith(BEARER_PREFIX)) {
            key = key.substring(BEARER_PREFIX.length()).trim();
        }
        String appName = apiKeyIndex.get(key);
        if (appName == null) {
            throw new IllegalArgumentException("未知的 AppKey");
        }
        return appName;
    }

    private Map<String, Object> errorBody(String code, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("message", message);
        return body;
    }
}
