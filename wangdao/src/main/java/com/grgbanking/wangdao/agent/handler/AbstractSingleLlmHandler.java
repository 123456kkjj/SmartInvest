package com.grgbanking.wangdao.agent.handler;

import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.agent.core.AgentTaskContext;
import com.grgbanking.wangdao.agent.core.LlmChatRequest;
import com.grgbanking.wangdao.agent.core.LlmClient;
import com.grgbanking.wangdao.agent.core.LlmMessage;
import com.grgbanking.wangdao.agent.core.LlmStreamListener;
import com.grgbanking.wangdao.agent.event.DifyEventPublisher;
import com.grgbanking.wangdao.agent.prompt.PromptStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.core.Disposable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 单 LLM 节点工作流的公共骨架
 * <p>
 * 对应 Dify 编排 "start → LLM → end" 结构(润色/关键信息提取/大纲/模板填充):
 * 渲染 prompt → 流式调用 LLM(逐 token 发 message 事件) → 汇总输出 workflow_finished。
 * 子类只需声明 name() 与 promptName()。
 * </p>
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractSingleLlmHandler implements AgentWorkflowHandler {

    @Autowired
    protected LlmClient llmClient;
    @Autowired
    protected PromptStore promptStore;

    /** prompt 模板名(默认与应用名一致) */
    protected String promptName() {
        return name();
    }

    @Override
    public void handle(AgentWorkflowContext context) {
        AgentTaskContext task = context.getTaskContext();
        DifyEventPublisher publisher = context.getPublisher();
        String workflowRunId = UUID.randomUUID().toString();
        publisher.workflowStarted(task.getTaskId(), workflowRunId);
        try {
            String template = promptStore.require(promptName());
            List<LlmMessage> messages = promptStore.render(template, templateVariables(context));
            String output = streamGenerate(context, messages);
            Map<String, Object> outputs = new LinkedHashMap<>();
            outputs.put(outputKey(context), output);
            String status = task.isStopRequested() ? "stopped" : "succeeded";
            publisher.workflowFinished(task.getTaskId(), workflowRunId, status, outputs, null);
        } catch (Exception e) {
            log.error("智能体 [{}] 执行失败: {}", name(), e.getMessage(), e);
            publisher.workflowFinished(task.getTaskId(), workflowRunId, "failed", null, e.getMessage());
        }
    }

    /**
     * prompt 变量: 默认取请求入参, 子类可规范化/截断后再渲染
     */
    protected Map<String, Object> templateVariables(AgentWorkflowContext context) {
        return context.getInputs();
    }

    /**
     * 流式生成并同步等待完成, 返回完整正文(供子类复用)
     */
    protected String streamGenerate(AgentWorkflowContext context, List<LlmMessage> messages) {
        AgentTaskContext task = context.getTaskContext();
        DifyEventPublisher publisher = context.getPublisher();
        StringBuilder buffer = new StringBuilder();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Disposable disposable = llmClient.stream(
                buildRequest(context, messages),
                new LlmStreamListener() {
                    @Override
                    public void onToken(String token) {
                        buffer.append(token);
                        publisher.textChunk(task.getTaskId(), token);
                    }

                    @Override
                    public void onComplete() {
                        latch.countDown();
                    }

                    @Override
                    public void onError(Throwable e) {
                        error.set(e);
                        latch.countDown();
                    }
                });
        task.bind(disposable);
        try {
            // 轮询等待: 停止(dispose)不会触发 onComplete, 需按停止标志退出, 避免线程挂起
            while (!latch.await(500, TimeUnit.MILLISECONDS)) {
                if (task.isStopRequested()) {
                    break;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("任务被中断", e);
        }
        if (error.get() != null) {
            throw new IllegalStateException("LLM 调用失败: " + error.get().getMessage(), error.get());
        }
        return buffer.toString();
    }

    /**
     * 组装 LLM 请求: 应用级 model 配置覆盖全局(供子类复用)
     */
    protected LlmChatRequest buildRequest(AgentWorkflowContext context, List<LlmMessage> messages) {
        AgentProperties.ModelConfig modelConfig = context.getAppConfig().getModel();
        return LlmChatRequest.builder()
                .model(modelConfig.getModel())
                .temperature(modelConfig.getTemperature())
                .maxTokens(modelConfig.getMaxTokens())
                .extraParams(modelConfig.getExtra())
                .messages(messages)
                .build();
    }

    /** 输出字段名(默认取应用配置 outputKey) */
    private String outputKey(AgentWorkflowContext context) {
        String key = context.getAppConfig().getOutputKey();
        return key == null || key.isEmpty() ? "text" : key;
    }
}
