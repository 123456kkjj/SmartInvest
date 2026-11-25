package com.grgbanking.wangdao.agent.handler;

import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.agent.core.AgentTaskContext;
import com.grgbanking.wangdao.agent.event.DifyEventPublisher;

import java.util.Map;

/**
 * 智能体工作流执行上下文(单次请求)
 */
public class AgentWorkflowContext {

    /** 应用入参(workflows/run 的 inputs) */
    private final Map<String, Object> inputs;
    /** 应用配置(yml agent.apps.<name>) */
    private final AgentProperties.AppConfig appConfig;
    /** 任务上下文(停止/过期) */
    private final AgentTaskContext taskContext;
    /** 事件发布器(SSE 流式 或 阻塞收集) */
    private final DifyEventPublisher publisher;

    public AgentWorkflowContext(Map<String, Object> inputs, AgentProperties.AppConfig appConfig,
                                AgentTaskContext taskContext, DifyEventPublisher publisher) {
        this.inputs = inputs;
        this.appConfig = appConfig;
        this.taskContext = taskContext;
        this.publisher = publisher;
    }

    public Map<String, Object> getInputs() {
        return inputs;
    }

    public String inputAsString(String key) {
        Object value = inputs == null ? null : inputs.get(key);
        return value == null ? null : String.valueOf(value);
    }

    public AgentProperties.AppConfig getAppConfig() {
        return appConfig;
    }

    public AgentTaskContext getTaskContext() {
        return taskContext;
    }

    public DifyEventPublisher getPublisher() {
        return publisher;
    }
}
