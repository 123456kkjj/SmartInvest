package com.grgbanking.wangdao.agent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 智能体任务线程池(承载流式工作流执行)
 * <p>池参数由 yml agent.executor.* 控制。</p>
 */
@Configuration
public class AgentExecutorConfig {

    @Bean("agentTaskExecutor")
    public ThreadPoolTaskExecutor agentTaskExecutor(AgentProperties properties) {
        AgentProperties.Executor cfg = properties.getExecutor();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(cfg.getCoreSize());
        executor.setMaxPoolSize(cfg.getMaxSize());
        executor.setQueueCapacity(cfg.getQueueCapacity());
        executor.setKeepAliveSeconds(cfg.getKeepAliveSeconds());
        executor.setThreadNamePrefix("agent-task-");
        executor.initialize();
        return executor;
    }
}
