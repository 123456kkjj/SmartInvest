package com.grgbanking.wangdao.agent.core;

/**
 * LLM 流式回调
 * <p>回调在 reactor 线程上执行, 实现方需保证线程安全。</p>
 */
public interface LlmStreamListener {

    /**
     * 收到正文 token(思考内容 reasoning_content 已被 LlmClient 过滤, 不会回调)
     */
    void onToken(String token);

    /**
     * 流结束(正常完成或被取消)
     */
    void onComplete();

    /**
     * 调用失败
     */
    void onError(Throwable error);
}
