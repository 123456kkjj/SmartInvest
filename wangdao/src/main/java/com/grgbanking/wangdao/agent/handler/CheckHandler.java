package com.grgbanking.wangdao.agent.handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.core.AgentTaskContext;
import com.grgbanking.wangdao.agent.core.LlmMessage;
import com.grgbanking.wangdao.agent.event.DifyEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * AI 校对智能体
 * <p>
 * 复刻原 Dify 工作流行为:
 * <ul>
 *   <li>类型=1 的校对项(意识形态/敏感信息/个人信息): 按配置关键词精确匹配, 建议替换为 ***;</li>
 *   <li>类型=0 的校对项(错别字/语句不通): 交由 LLM 识别并给出修正建议。</li>
 * </ul>
 * 输出: {"answer":"{\"element_data\":[{\"type\",\"origin_text\",\"update_text\",\"check_id\"}]}"}
 * </p>
 */
@Slf4j
@Component
public class CheckHandler extends AbstractSingleLlmHandler {

    /** 送 LLM 的正文上限, 超出按首尾截断 */
    private static final int MAX_TEXT_CHARS = 30000;
    /** 关键词命中后的建议修改内容 */
    private static final String MASK = "***";

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public String name() {
        return "check";
    }

    @Override
    public void handle(AgentWorkflowContext context) {
        AgentTaskContext task = context.getTaskContext();
        DifyEventPublisher publisher = context.getPublisher();
        String workflowRunId = UUID.randomUUID().toString();
        publisher.workflowStarted(task.getTaskId(), workflowRunId);
        try {
            String text = context.inputAsString("text");
            text = text == null ? "" : text;

            List<Map<String, Object>> elements = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            List<String> aiTypes = new ArrayList<>();
            collectCheckList(context, text, elements, seen, aiTypes);
            if (!aiTypes.isEmpty() && !text.trim().isEmpty()) {
                for (Map<String, Object> item : runLlmCheck(context, text, aiTypes)) {
                    String type = str(item.get("type"));
                    String origin = str(item.get("origin_text"));
                    if (type.isEmpty() || origin.isEmpty() || !text.contains(origin)) {
                        continue;
                    }
                    if (seen.add(type + "|" + origin)) {
                        elements.add(item);
                    }
                }
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("element_data", elements);
            Map<String, Object> outputs = new LinkedHashMap<>();
            outputs.put("answer", objectMapper.writeValueAsString(result));
            String status = task.isStopRequested() ? "stopped" : "succeeded";
            publisher.workflowFinished(task.getTaskId(), workflowRunId, status, outputs, null);
        } catch (Exception e) {
            log.error("智能体 [check] 执行失败: {}", e.getMessage(), e);
            publisher.workflowFinished(task.getTaskId(), workflowRunId, "failed", null, e.getMessage());
        }
    }

    /**
     * 解析校对项: 类型=1 直接做关键词匹配, 类型=0 收集起来交给 LLM
     */
    private void collectCheckList(AgentWorkflowContext context, String text,
                                  List<Map<String, Object>> elements, Set<String> seen, List<String> aiTypes) {
        String raw = context.inputAsString("check_list");
        if (raw == null || raw.trim().isEmpty()) {
            return;
        }
        try {
            JsonNode list = objectMapper.readTree(raw);
            if (!list.isArray()) {
                return;
            }
            for (JsonNode item : list) {
                String name = item.path("name").asText("");
                String type = item.path("type").asText("");
                if ("1".equals(type)) {
                    for (String keyword : keywordsOf(item.path("keyword_list"))) {
                        if (text.contains(keyword) && seen.add(name + "|" + keyword)) {
                            elements.add(element(name, keyword, MASK));
                        }
                    }
                } else {
                    aiTypes.add(name);
                }
            }
        } catch (Exception e) {
            log.warn("校对项解析失败: {}", e.getMessage());
        }
    }

    /**
     * 错别字/语句不交通道: LLM 只返回问题片段, 不返回全文
     */
    private List<Map<String, Object>> runLlmCheck(AgentWorkflowContext context, String text, List<String> aiTypes) {
        String output;
        try {
            Map<String, Object> vars = new HashMap<>();
            vars.put("types", String.join("、", aiTypes));
            // 编辑器正文为 HTML, 送模型前去掉标签与多余空白, 节省上下文
            vars.put("text", truncate(stripHtml(text), MAX_TEXT_CHARS));
            List<LlmMessage> messages = promptStore.render(promptStore.require("check"), vars);
            output = streamGenerate(context, messages);
        } catch (Exception e) {
            // LLM 异常不阻塞关键词结果
            log.warn("校对 LLM 调用失败, 仅返回关键词校对结果: {}", e.getMessage());
            return Collections.emptyList();
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (JsonNode node : parseArray(output)) {
            String type = node.path("type").asText("");
            String origin = node.path("origin_text").asText("");
            String update = node.path("update_text").asText("");
            if (type.isEmpty() || origin.isEmpty() || update.isEmpty() || !aiTypes.contains(type)) {
                continue;
            }
            list.add(element(type, origin, update));
        }
        return list;
    }

    private Map<String, Object> element(String type, String origin, String update) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("type", type);
        item.put("origin_text", origin);
        item.put("update_text", update);
        item.put("check_id", UUID.randomUUID().toString());
        return item;
    }

    private JsonNode parseArray(String output) {
        String text = stripFence(output);
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start < 0 || end <= start) {
            return objectMapper.createArrayNode();
        }
        try {
            return objectMapper.readTree(text.substring(start, end + 1));
        } catch (Exception e) {
            log.warn("校对结果解析失败: {}", e.getMessage());
            return objectMapper.createArrayNode();
        }
    }

    private String stripFence(String output) {
        return output == null ? "" : output.replaceAll("```(?:json)?", "").trim();
    }

    /**
     * 关键词字段兼容两种形态: 数组(接口返回 keyword_list 集合) 或 逗号分隔字符串
     */
    private List<String> keywordsOf(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return Collections.emptyList();
        }
        List<String> list = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode kw : node) {
                addKeyword(list, kw.asText(""));
            }
            return list;
        }
        for (String keyword : node.asText("").split("[,，、;；\\s]+")) {
            addKeyword(list, keyword);
        }
        return list;
    }

    private void addKeyword(List<String> list, String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        if (!kw.isEmpty() && !list.contains(kw)) {
            list.add(kw);
        }
    }

    private String stripHtml(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")
                .replaceAll("[ \\t\\x0B\\f\\r]+", " ");
    }

    private String truncate(String text, int max) {
        if (text == null || text.length() <= max) {
            return text == null ? "" : text;
        }
        int head = (int) (max * 0.7);
        int tail = max - head;
        return text.substring(0, head) + "\n……(中间内容已省略)……\n" + text.substring(text.length() - tail);
    }

    private String str(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
