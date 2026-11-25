package com.grgbanking.wangdao.server.sse;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author hsheng
 * @description: TODO
 * @date 2023/9/20 10:22
 */
@Component
@Slf4j
public class SseMonitorTask {

    // sse连接超时配置 默认20分钟
    @Value("${sse.connect.timeout:20}")
    private int connectTimeout;

    /**
     * initialDelay: 任务第一次执行延时时间(毫秒)
     * fixedDelay: 在上一次执行完之后等待时间(毫秒)， 不管上一个任务执行多长时间
     */
    //@Scheduled(cron = "0 0/5 * * * ?") // 5分钟间隔
    @Scheduled(initialDelay = 1000 * 10, fixedDelay = 1000 * 60 * 5)
    public void doSseMonitorTask() {
        SseServer.removeTimeout(connectTimeout);
    }
}
