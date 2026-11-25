package com.grgbanking.wangdao.agent.core;

import com.grgbanking.wangdao.agent.config.AgentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 智能体任务注册表: taskId → 运行上下文
 * <p>支撑停止接口与过期清理(注册时懒清理, 避免引入定时任务)。</p>
 */
@Component
public class AgentTaskRegistry {

    private final Map<String, AgentTaskContext> tasks = new ConcurrentHashMap<>();
    private final long expireMillis;

    public AgentTaskRegistry(AgentProperties properties) {
        this.expireMillis = properties.getTask().getExpireSeconds() * 1000;
    }

    /** 注册新任务并顺带清理过期任务 */
    public AgentTaskContext register() {
        tasks.values().removeIf(ctx -> ctx.isExpired(expireMillis));
        AgentTaskContext context = new AgentTaskContext(UUID.randomUUID().toString(), System.currentTimeMillis());
        tasks.put(context.getTaskId(), context);
        return context;
    }

    /** 停止任务(幂等, 不存在返回 false) */
    public boolean stop(String taskId) {
        AgentTaskContext context = tasks.get(taskId);
        if (context == null) {
            return false;
        }
        context.requestStop();
        return true;
    }

    /** 注销任务 */
    public void unregister(String taskId) {
        if (taskId != null) {
            tasks.remove(taskId);
        }
    }
}
