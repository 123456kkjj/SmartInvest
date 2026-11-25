package com.grgbanking.wangdao.agent.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 标书智写(write)
 * <p>
 * 前端以两种入参调用同一应用, 统一在本节点渲染:
 * <ul>
 *   <li>workflows/run — 单章节生成: title + outline + tender + knowledge + length</li>
 *   <li>chat-messages — 全文生成: frame + project_name(按框架撰写全文)</li>
 * </ul>
 * 输出为 HTML 片段(workflow_finished.outputs.answer), 前端按章节层级回填正文。
 * </p>
 */
@Slf4j
@Component
public class WriteHandler extends AbstractSingleLlmHandler {

    /** 应用名(对应 agent.apps.write) */
    public static final String APP_NAME = "write";

    /** 招标文件正文最大字符数(超出截断, 避免超出模型上下文) */
    private static final int MAX_TENDER_CHARS = 30000;

    private static final String UNLIMITED_LENGTH = "不限";
    private static final String NO_KNOWLEDGE = "（无）";

    @Override
    public String name() {
        return APP_NAME;
    }

    @Override
    protected Map<String, Object> templateVariables(AgentWorkflowContext context) {
        Map<String, Object> variables = new LinkedHashMap<>(context.getInputs());
        variables.put("tender", truncate(context.inputAsString("tender")));
        variables.put("knowledge", normalizeKnowledge(context.inputAsString("knowledge")));
        variables.put("length", StringUtils.hasText(context.inputAsString("length"))
                ? context.inputAsString("length").trim() : UNLIMITED_LENGTH);
        return variables;
    }

    private String truncate(String tender) {
        if (tender == null || tender.length() <= MAX_TENDER_CHARS) {
            return tender;
        }
        log.info("标书智写: 招标文件正文超长({}字符), 截断至{}字符", tender.length(), MAX_TENDER_CHARS);
        return tender.substring(0, MAX_TENDER_CHARS);
    }

    private String normalizeKnowledge(String knowledge) {
        if (!StringUtils.hasText(knowledge) || "null".equalsIgnoreCase(knowledge.trim())) {
            return NO_KNOWLEDGE;
        }
        return knowledge;
    }
}
