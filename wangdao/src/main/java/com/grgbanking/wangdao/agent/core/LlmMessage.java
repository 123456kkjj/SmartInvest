package com.grgbanking.wangdao.agent.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * LLM 对话消息(OpenAI 兼容格式)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
public class LlmMessage {

    private String role;
    private String content;

    public static LlmMessage system(String content) {
        return of("system", content);
    }

    public static LlmMessage user(String content) {
        return of("user", content);
    }
}
