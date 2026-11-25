package com.grgbanking.wangdao.base.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @author huangliwen
 * @date 2025/7/4 14:11
 * @description:
 */
@Configuration
public class TaskExecutorConfig {

    @Bean
    public ThreadPoolTaskExecutor articleImportTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8);         // 核心线程数
        executor.setMaxPoolSize(32);         // 最大线程数
        executor.setQueueCapacity(2000);     // 队列最大长度
        executor.setKeepAliveSeconds(60);    // 线程空闲时间
        executor.setThreadNamePrefix("async-article-import-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);            // 等待时间
        executor.initialize();
        return executor;
    }
}
