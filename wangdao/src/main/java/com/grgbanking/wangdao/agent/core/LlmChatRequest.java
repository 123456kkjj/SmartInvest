package com.grgbanking.wangdao.agent.core;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * LLM 流式调用请求
 * <p>字段为空时不写入请求体, 由端点使用默认值。</p>
 */
@Data
@Builder
public class LlmChatRequest {

    /** 模型名(空则使用全局配置) */
    private String model;
    /** 温度 */
    private Double temperature;
    /** 最大生成 token 数 */
    private Integer maxTokens;
    /** 额外透传参数(思考型模型开关等, 原样并入请求体) */
    private Map<String, Object> extraParams;
    /** 对话消息 */
    private List<LlmMessage> messages;
}
