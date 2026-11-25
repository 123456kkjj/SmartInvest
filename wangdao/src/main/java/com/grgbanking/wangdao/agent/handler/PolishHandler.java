package com.grgbanking.wangdao.agent.handler;

import org.springframework.stereotype.Component;

/**
 * AI 润色智能体(续写/缩写/扩写/润色/自定义)
 * <p>入参: text, pre_text, next_text, type, add_on; 输出: text</p>
 */
@Component
public class PolishHandler extends AbstractSingleLlmHandler {

    @Override
    public String name() {
        return "polish";
    }
}
