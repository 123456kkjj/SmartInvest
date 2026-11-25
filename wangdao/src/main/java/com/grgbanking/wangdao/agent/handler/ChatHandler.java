package com.grgbanking.wangdao.agent.handler;

import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.agent.core.AgentTaskContext;
import com.grgbanking.wangdao.agent.core.LlmMessage;
import com.grgbanking.wangdao.agent.event.DifyEventPublisher;
import com.grgbanking.wangdao.agent.memory.ConversationMemoryService;
import com.grgbanking.wangdao.agent.memory.entity.AgentConversation;
import com.grgbanking.wangdao.agent.memory.entity.AgentMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 智投聊天助手(chat 模式)
 * <p>
 * 与单轮工作流的差异在于上下文: 标书正文以会话快照托管(变化才覆盖),
 * 历史按窗口拼入消息列表, 回答结束后落库并回传 conversation_id 供前端续接。
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatHandler extends AbstractSingleLlmHandler {

    /** 应用名(对应 agent.apps.chat) */
    public static final String APP_NAME = "chat";

    private static final String EMPTY_TENDER_TIP = "（当前标书暂无内容）";

    private final ConversationMemoryService memoryService;
    private final AgentProperties properties;

    @Override
    public String name() {
        return APP_NAME;
    }

    @Override
    public void handle(AgentWorkflowContext context) {
        AgentTaskContext task = context.getTaskContext();
        DifyEventPublisher publisher = context.getPublisher();
        String taskId = task.getTaskId();
        publisher.workflowStarted(taskId, UUID.randomUUID().toString());

        String query = trimToNull(context.inputAsString("query"));
        if (query == null) {
            publisher.error(taskId, "invalid_param", "query 不能为空");
            return;
        }
        String userId = defaultIfBlank(context.inputAsString("user"), "anonymous");
        String docId = trimToNull(context.inputAsString("doc_id"));
        String conversationId = trimToNull(context.inputAsString("conversation_id"));
        String tenderContent = context.inputAsString("tender_content");

        AgentConversation conversation = memoryService.resolve(userId, docId, conversationId);
        String lockToken = memoryService.tryLock(conversation.getConversationNo());
        if (lockToken == null) {
            publisher.error(taskId, "busy", "上一条消息正在生成中，请稍后再试");
            return;
        }

        String answer = "";
        try {
            memoryService.syncTenderSnapshot(conversation, tenderContent);
            answer = streamGenerate(context, buildMessages(conversation, query));
            memoryService.appendTurn(conversation, query, answer);
        } catch (Exception e) {
            log.error("智能问答执行失败: {}", e.getMessage(), e);
            // 已生成内容尽量落库, 避免用户刷新后丢失
            if (StringUtils.hasText(answer)) {
                safeAppendTurn(conversation, query, answer);
            }
            publisher.error(taskId, "internal_error", e.getMessage());
            return;
        } finally {
            memoryService.unlock(conversation.getConversationNo(), lockToken);
        }

        publisher.messageEnd(taskId, conversation.getConversationNo());
    }

    /**
     * 组装消息: system(含标书快照) + 历史窗口 + 本轮问题
     */
    private List<LlmMessage> buildMessages(AgentConversation conversation, String query) {
        Map<String, Object> variables = new HashMap<>(2);
        variables.put("tender_content", StringUtils.hasText(conversation.getTenderSnapshot())
                ? conversation.getTenderSnapshot() : EMPTY_TENDER_TIP);

        List<LlmMessage> messages = new ArrayList<>(promptStore.render(promptStore.require(promptName()), variables));

        int limit = Math.max(properties.getChat().getHistoryTurns(), 0) * 2;
        List<AgentMessage> history = memoryService.loadHistory(conversation.getConversationNo(), limit);
        // 窗口可能从一轮的中间截断, 跳过开头的 assistant 消息, 保证历史以 user 起始
        int start = 0;
        while (start < history.size() && !AgentMessage.ROLE_USER.equals(history.get(start).getRole())) {
            start++;
        }
        for (int i = start; i < history.size(); i++) {
            AgentMessage item = history.get(i);
            messages.add(LlmMessage.of(item.getRole(), item.getContent()));
        }
        messages.add(LlmMessage.user(query));
        return messages;
    }

    private void safeAppendTurn(AgentConversation conversation, String query, String answer) {
        try {
            memoryService.appendTurn(conversation, query, answer);
        } catch (Exception e) {
            log.warn("问答内容补录失败: {}", e.getMessage());
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }
}
