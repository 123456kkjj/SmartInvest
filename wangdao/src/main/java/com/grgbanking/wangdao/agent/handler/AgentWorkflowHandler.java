package com.grgbanking.wangdao.agent.handler;

/**
 * 智能体工作流处理器: 一个 Dify 编排应用对应一个实现
 * <p>
 * name() 与 yml 配置 agent.apps.&lt;name&gt; 的 key 对应, 网关按此路由。
 * handle() 在专用线程池中同步执行(内部可流式回调 publisher)。
 * </p>
 */
public interface AgentWorkflowHandler {

    /** 应用名(对应 agent.apps.<name> 配置 key) */
    String name();

    /** 执行工作流(同步阻塞直到完成, 过程通过 publisher 发事件) */
    void handle(AgentWorkflowContext context);
}
