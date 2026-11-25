package com.grgbanking.wangdao.agent.handler;

import org.springframework.stereotype.Component;

/**
 * 模板填充智能体(按招标要求填充投标文件模板)
 * <p>入参: template(模板 HTML), ocr(素材/OCR/知识库检索结果), tender_data(招标数据);
 * 输出: text(填充后的完整模板)</p>
 */
@Component
public class TemplateFillHandler extends AbstractSingleLlmHandler {

    @Override
    public String name() {
        return "template-fill";
    }
}
