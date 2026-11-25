package com.grgbanking.wangdao.agent.handler;

import org.springframework.stereotype.Component;

/**
 * 大纲生成智能体
 * <p>入参: text_input(关键信息提取结果); 输出: text(目录+响应依据 JSON)</p>
 */
@Component
public class OutlineHandler extends AbstractSingleLlmHandler {

    @Override
    public String name() {
        return "outline";
    }
}
