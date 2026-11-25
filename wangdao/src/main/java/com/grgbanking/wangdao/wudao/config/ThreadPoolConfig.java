package com.grgbanking.wangdao.wudao.config;

import com.grgbanking.wangdao.wudao.constant.CommonConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * Copyright (C), 2010-2023, 广州广电运通智能科技有限公司 <br>
 * FileName:     ThreadPoolConfig <br>
 * Author:       qiujiabao <br>
 * Date:         2024/1/25 15:54 <br>
 * Description:  线程池配置 <br>
 */
@Slf4j
@Data
@EnableAsync
@Configuration
public class ThreadPoolConfig {

    /**
     * IO线程池
     * @return
     */
    @Bean(name = CommonConstants.CPU_TASK_THREAD_POOL)
    public ThreadPoolTaskExecutor ioThreadPool(@Value("${cpu.threadPool.corePoolSize:20}") int corePoolSize,
                                               @Value("${cpu.threadPool.maxPoolSize:50}") int maxPoolSize,
                                               @Value("${cpu.threadPool.queueCapacity:100}") int queueCapacity,
                                               @Value("${cpu.threadPool.namePrefix:CPUThreadPool-}") String namePrefix,
                                               @Value("${cpu.threadPool.keepAliveSeconds:300}") int keepAliveSeconds,
                                               @Value("${cpu.threadPool.awaitTerminationSeconds:10}") int awaitTerminationSeconds) {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(corePoolSize);
        taskExecutor.setMaxPoolSize(maxPoolSize);
        taskExecutor.setQueueCapacity(queueCapacity);
        taskExecutor.setThreadNamePrefix(namePrefix);
        taskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        taskExecutor.setKeepAliveSeconds(keepAliveSeconds);
        taskExecutor.setAwaitTerminationSeconds(awaitTerminationSeconds);
        taskExecutor.setWaitForTasksToCompleteOnShutdown(true);
        return taskExecutor;
    }
}