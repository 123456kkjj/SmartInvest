package com.grgbanking.wangdao.agent.memory;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.agent.memory.entity.AgentConversation;
import com.grgbanking.wangdao.agent.memory.entity.AgentMessage;
import com.grgbanking.wangdao.agent.memory.mapper.AgentConversationMapper;
import com.grgbanking.wangdao.agent.memory.mapper.AgentMessageMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * 对话记忆服务: 会话解析、标书快照托管、历史窗口、消息落库与过期清理
 * <p>
 * 存储分层: MySQL 为真源(持久、可追溯), Redis 仅缓存最近窗口消息(降读放大);
 * Redis 不可用时自动退化为直读 MySQL, 不影响主流程。
 * </p>
 */
@Slf4j
@Service
public class ConversationMemoryService {

    private static final String WINDOW_KEY_PREFIX = "agent:chat:win:";
    private static final String LOCK_KEY_PREFIX = "agent:chat:lock:";
    private static final String TRUNCATED_MARK = "\n……(标书内容过长，中间部分已省略)\n";

    private final AgentProperties properties;
    private final AgentConversationMapper conversationMapper;
    private final AgentMessageMapper messageMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public ConversationMemoryService(AgentProperties properties,
                                     AgentConversationMapper conversationMapper,
                                     AgentMessageMapper messageMapper,
                                     StringRedisTemplate redisTemplate,
                                     ObjectMapper objectMapper) {
        this.properties = properties;
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 解析会话: 同用户同文档复用, 换文档或会话不存在则新建
     */
    @Transactional(rollbackFor = Exception.class)
    public AgentConversation resolve(String userId, String docId, String conversationNo) {
        if (StringUtils.hasText(conversationNo)) {
            AgentConversation existing = conversationMapper.selectByNo(conversationNo);
            if (existing != null && userId.equals(existing.getUserId())
                    && sameDoc(existing.getDocId(), docId)) {
                return existing;
            }
        }
        AgentConversation conversation = new AgentConversation();
        conversation.setConversationNo(UUID.randomUUID().toString().replace("-", ""));
        conversation.setUserId(userId);
        conversation.setDocId(docId);
        conversation.setLastActiveTime(LocalDateTime.now());
        conversationMapper.insert(conversation);
        return conversation;
    }

    /**
     * 同步标书快照: 内容有变化才覆盖(变化不重置会话, 仅更新快照)
     */
    public void syncTenderSnapshot(AgentConversation conversation, String tenderContent) {
        if (!StringUtils.hasText(tenderContent)) {
            return;
        }
        String snapshot = truncateTender(tenderContent);
        String hash = DigestUtils.md5DigestAsHex(snapshot.getBytes(StandardCharsets.UTF_8));
        if (hash.equals(conversation.getTenderHash())) {
            return;
        }
        conversationMapper.updateSnapshot(conversation.getId(), snapshot, hash);
        conversation.setTenderSnapshot(snapshot);
        conversation.setTenderHash(hash);
    }

    /**
     * 标书超长时按首尾比例截断(保留开头章节结构与结尾结论/落款)
     */
    public String truncateTender(String content) {
        if (content == null) {
            return "";
        }
        AgentProperties.Chat cfg = properties.getChat();
        int max = cfg.getTenderMaxChars();
        if (max <= 0 || content.length() <= max) {
            return content;
        }
        int head = max * Math.max(cfg.getTenderHeadPercent(), 0) / 100;
        int tail = max * Math.max(cfg.getTenderTailPercent(), 0) / 100;
        if (head + tail >= content.length()) {
            return content;
        }
        return content.substring(0, head) + TRUNCATED_MARK + content.substring(content.length() - tail);
    }

    /**
     * 读取最近历史消息(时间正序)
     */
    public List<AgentMessage> loadHistory(String conversationNo, int limit) {
        List<CachedMessage> cached = readWindowCache(conversationNo);
        if (cached != null) {
            return toMessages(conversationNo, trim(cached, limit));
        }
        List<AgentMessage> recent = messageMapper.selectRecent(conversationNo, limit);
        List<AgentMessage> ordered = new ArrayList<>(recent);
        Collections.reverse(ordered);
        writeWindowCache(conversationNo, toCached(ordered));
        return ordered;
    }

    /**
     * 追加一轮问答并刷新活跃时间
     */
    @Transactional(rollbackFor = Exception.class)
    public void appendTurn(AgentConversation conversation, String question, String answer) {
        String conversationNo = conversation.getConversationNo();
        int order = messageMapper.selectMaxOrder(conversationNo);
        List<AgentMessage> saved = new ArrayList<>(2);
        if (StringUtils.hasText(question)) {
            saved.add(newMessage(conversationNo, AgentMessage.ROLE_USER, question, ++order));
        }
        if (StringUtils.hasText(answer)) {
            saved.add(newMessage(conversationNo, AgentMessage.ROLE_ASSISTANT, answer, ++order));
        }
        for (AgentMessage message : saved) {
            messageMapper.insert(message);
        }
        conversationMapper.touchActive(conversationNo, LocalDateTime.now());
        appendWindowCache(conversationNo, toCached(saved));
    }

    /**
     * 清理过期会话(消息级联删除)
     *
     * @return 清理的会话数
     */
    @Transactional(rollbackFor = Exception.class)
    public int cleanupExpired() {
        int retentionDays = Math.max(properties.getChat().getRetentionDays(), 0);
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        List<AgentConversation> expired = conversationMapper.selectList(
                Wrappers.<AgentConversation>lambdaQuery()
                        .select(AgentConversation::getId, AgentConversation::getConversationNo)
                        .lt(AgentConversation::getLastActiveTime, cutoff));
        if (expired.isEmpty()) {
            return 0;
        }
        List<Long> ids = new ArrayList<>(expired.size());
        List<String> conversationNos = new ArrayList<>(expired.size());
        for (AgentConversation conversation : expired) {
            ids.add(conversation.getId());
            conversationNos.add(conversation.getConversationNo());
            evictWindowCache(conversation.getConversationNo());
        }
        messageMapper.delete(Wrappers.<AgentMessage>lambdaQuery()
                .in(AgentMessage::getConversationNo, conversationNos));
        conversationMapper.deleteBatchIds(ids);
        log.info("智能体会话清理完成: 删除 {} 个过期会话(保留 {} 天)", ids.size(), retentionDays);
        return ids.size();
    }

    // ------------------------------------------------------------------
    // 互斥锁: 防止多标签页并发提问打乱消息顺序
    // ------------------------------------------------------------------

    /**
     * 尝试获取会话生成锁
     *
     * @return 锁标识, 获取失败返回 null; Redis 不可用时降级为"总是成功"(返回空串)
     */
    public String tryLock(String conversationNo) {
        String token = UUID.randomUUID().toString();
        try {
            Boolean ok = redisTemplate.opsForValue().setIfAbsent(
                    LOCK_KEY_PREFIX + conversationNo, token,
                    Duration.ofSeconds(Math.max(properties.getChat().getLockSeconds(), 1)));
            return Boolean.TRUE.equals(ok) ? token : null;
        } catch (Exception e) {
            log.warn("会话锁不可用, 降级执行: {}", e.getMessage());
            return "";
        }
    }

    /** 释放会话锁 */
    public void unlock(String conversationNo, String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        try {
            redisTemplate.delete(LOCK_KEY_PREFIX + conversationNo);
        } catch (Exception e) {
            log.warn("会话锁释放失败: {}", e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // internal
    // ------------------------------------------------------------------

    private boolean sameDoc(String conversationDocId, String requestDocId) {
        // 任一方未知时不判定为换文档, 避免前端漏传导致会话被误重置
        return !StringUtils.hasText(conversationDocId) || !StringUtils.hasText(requestDocId)
                || conversationDocId.equals(requestDocId);
    }

    private AgentMessage newMessage(String conversationNo, String role, String content, int order) {
        AgentMessage message = new AgentMessage();
        message.setConversationNo(conversationNo);
        message.setRole(role);
        message.setContent(content);
        message.setMsgOrder(order);
        return message;
    }

    private List<CachedMessage> trim(List<CachedMessage> messages, int limit) {
        if (limit <= 0 || messages.size() <= limit) {
            return messages;
        }
        return new ArrayList<>(messages.subList(messages.size() - limit, messages.size()));
    }

    private List<AgentMessage> toMessages(String conversationNo, List<CachedMessage> cached) {
        List<AgentMessage> messages = new ArrayList<>(cached.size());
        for (CachedMessage item : cached) {
            AgentMessage message = new AgentMessage();
            message.setConversationNo(conversationNo);
            message.setRole(item.getRole());
            message.setContent(item.getContent());
            messages.add(message);
        }
        return messages;
    }

    private List<CachedMessage> toCached(List<AgentMessage> messages) {
        List<CachedMessage> cached = new ArrayList<>(messages.size());
        for (AgentMessage message : messages) {
            cached.add(new CachedMessage(message.getRole(), message.getContent()));
        }
        return cached;
    }

    private List<CachedMessage> readWindowCache(String conversationNo) {
        if (!cacheEnabled()) {
            return null;
        }
        try {
            String json = redisTemplate.opsForValue().get(WINDOW_KEY_PREFIX + conversationNo);
            if (!StringUtils.hasText(json)) {
                return null;
            }
            return objectMapper.readValue(json, new TypeReference<List<CachedMessage>>() {
            });
        } catch (Exception e) {
            log.warn("读取会话热窗口缓存失败, 回落 MySQL: {}", e.getMessage());
            return null;
        }
    }

    private void writeWindowCache(String conversationNo, List<CachedMessage> messages) {
        if (!cacheEnabled() || messages == null || messages.isEmpty()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(WINDOW_KEY_PREFIX + conversationNo,
                    objectMapper.writeValueAsString(messages), cacheTtl());
        } catch (Exception e) {
            log.warn("写入会话热窗口缓存失败: {}", e.getMessage());
        }
    }

    /**
     * 仅当缓存已存在时追加(冷会话不主动写缓存, 避免污染内存)
     */
    private void appendWindowCache(String conversationNo, List<CachedMessage> appended) {
        if (!cacheEnabled() || appended.isEmpty()) {
            return;
        }
        try {
            List<CachedMessage> cached = readWindowCache(conversationNo);
            if (cached == null) {
                return;
            }
            cached.addAll(appended);
            int limit = historyMessageLimit();
            writeWindowCache(conversationNo, trim(cached, limit));
        } catch (Exception e) {
            log.warn("追加会话热窗口缓存失败: {}", e.getMessage());
        }
    }

    private void evictWindowCache(String conversationNo) {
        if (!cacheEnabled()) {
            return;
        }
        try {
            redisTemplate.delete(WINDOW_KEY_PREFIX + conversationNo);
        } catch (Exception e) {
            log.warn("清理会话热窗口缓存失败: {}", e.getMessage());
        }
    }

    private boolean cacheEnabled() {
        return properties.getChat().getCacheTtlMinutes() > 0;
    }

    private Duration cacheTtl() {
        return Duration.ofMinutes(properties.getChat().getCacheTtlMinutes());
    }

    private int historyMessageLimit() {
        return Math.max(properties.getChat().getHistoryTurns(), 0) * 2;
    }

    /**
     * 缓存条目(仅角色与内容, 避免序列化时间字段带来的兼容问题)
     */
    public static class CachedMessage {
        private String role;
        private String content;

        public CachedMessage() {
        }

        public CachedMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}
