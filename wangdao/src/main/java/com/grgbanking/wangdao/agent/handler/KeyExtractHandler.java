package com.grgbanking.wangdao.agent.handler;

import org.springframework.stereotype.Component;

/**
 * 关键信息提取智能体
 * <p>入参: text_input(招标文件全文); 输出: text(结构化 JSON 字符串)</p>
 */
@Component
public class KeyExtractHandler extends AbstractSingleLlmHandler {

    @Override
    public String name() {
        return "key-extract";
    }
}
