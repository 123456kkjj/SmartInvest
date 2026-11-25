package com.grgbanking.wangdao.agent.memory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 智能体会话过期清理任务
 * <p>每天凌晨按 agent.chat.retention-days 清理长期不活跃的会话及其消息。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConversationCleanupTask {

    private final ConversationMemoryService memoryService;

    @Scheduled(cron = "${agent.chat.clean-cron:0 30 3 * * ?}")
    public void cleanup() {
        try {
            memoryService.cleanupExpired();
        } catch (Exception e) {
            log.error("智能体会话清理任务执行失败: {}", e.getMessage(), e);
        }
    }
}
