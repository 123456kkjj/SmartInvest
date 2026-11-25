package com.grgbanking.wangdao.agent.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

/**
 * Dify chat-messages 请求体(协议兼容)
 */
@Data
public class ChatMessageRequest {

    /** 应用入参(tender_content / doc_id 等) */
    private Map<String, Object> inputs;

    /** 用户问题 */
    private String query;

    /** 会话编号(空值表示新会话) */
    @JsonProperty("conversation_id")
    private String conversationId;

    /** 调用方用户标识 */
    private String user;

    /** 文档 ID: 会话归属校验, 换文档即重置会话(防串话) */
    @JsonProperty("doc_id")
    private String docId;
}
