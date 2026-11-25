package com.grgbanking.wangdao.agent.core;

import reactor.core.Disposable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 一次智能体任务的运行上下文: 支持停止(取消 LLM 订阅)与过期清理
 */
public class AgentTaskContext {

    private final String taskId;
    private final long createdAt;
    /** 停止标志: stop 接口置位, 流式回调链每步检查 */
    private volatile boolean stopRequested;
    /** 任务持有的可取消订阅(LLM 流), 停止时统一取消 */
    private final List<Disposable> subscriptions = new CopyOnWriteArrayList<>();

    public AgentTaskContext(String taskId, long createdAt) {
        this.taskId = taskId;
        this.createdAt = createdAt;
    }

    public String getTaskId() {
        return taskId;
    }

    public boolean isStopRequested() {
        return stopRequested;
    }

    public boolean isExpired(long expireMillis) {
        return System.currentTimeMillis() - createdAt > expireMillis;
    }

    /** 绑定可取消订阅(如 LLM 流), 绑定后若已请求停止则立即取消 */
    public void bind(Disposable disposable) {
        if (disposable == null) {
            return;
        }
        subscriptions.add(disposable);
        if (stopRequested && !disposable.isDisposed()) {
            disposable.dispose();
        }
    }

    /** 请求停止并取消所有订阅 */
    public void requestStop() {
        stopRequested = true;
        for (Disposable d : subscriptions) {
            if (!d.isDisposed()) {
                d.dispose();
            }
        }
        subscriptions.clear();
    }
}
