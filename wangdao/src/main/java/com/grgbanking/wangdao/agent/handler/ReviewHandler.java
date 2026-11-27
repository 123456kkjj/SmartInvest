package com.grgbanking.wangdao.agent.handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.core.AgentTaskContext;
import com.grgbanking.wangdao.agent.core.LlmMessage;
import com.grgbanking.wangdao.agent.event.DifyEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 标书审查 / 得分预估智能体
 * <p>
 * 复刻原 Dify 工作流:
 * <ul>
 *   <li>dimensions 非空: 审查模式, 输出 review_result(质检维度+检查项明细);</li>
 *   <li>dimensions 为空: 得分预估模式, 输出 scoring_result(总分/分组得分/投标建议)。</li>
 * </ul>
 * 两个结果都以 JSON 字符串形式放入 outputs, 前端分别解析。
 * </p>
 */
@Slf4j
@Component
public class ReviewHandler extends AbstractSingleLlmHandler {

    /** 单份文件送 LLM 的字符上限(招标+投标合计约 5 万字) */
    private static final int MAX_FILE_CHARS = 25000;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public String name() {
        return "review";
    }

    @Override
    public void handle(AgentWorkflowContext context) {
        AgentTaskContext task = context.getTaskContext();
        DifyEventPublisher publisher = context.getPublisher();
        String workflowRunId = UUID.randomUUID().toString();
        publisher.workflowStarted(task.getTaskId(), workflowRunId);
        try {
            boolean scoringMode = isBlank(context.inputAsString("dimensions"))
                    || "[]".equals(context.inputAsString("dimensions").trim());

            Map<String, Object> vars = new HashMap<>();
            vars.put("task", scoringMode ? "得分预估" : "审查");
            vars.put("dimensions", dimensionsText(context.inputAsString("dimensions")));
            vars.put("tender", truncate(context.inputAsString("tender_file"), MAX_FILE_CHARS));
            vars.put("bid", truncate(context.inputAsString("bid_file"), MAX_FILE_CHARS));
            vars.put("my_price", nullToEmpty(context.inputAsString("my_price")));
            vars.put("other_price", nullToEmpty(context.inputAsString("other_price")));
            vars.put("basis_price", nullToEmpty(context.inputAsString("basis_price")));

            List<LlmMessage> messages = promptStore.render(promptStore.require("review"), vars);
            String output = streamGenerate(context, messages);
            JsonNode root = parseObject(output);

            Map<String, Object> outputs = new LinkedHashMap<>();
            if (scoringMode) {
                JsonNode scoring = root.path("scoring_result");
                if (scoring.isMissingNode() || scoring.isNull()) {
                    scoring = root.has("score_groups") || root.has("total_predicted") ? root : null;
                }
                if (scoring == null || scoring.isNull()) {
                    throw new IllegalStateException("未返回得分预估结果");
                }
                outputs.put("scoring_result", objectMapper.writeValueAsString(scoring));
            } else {
                JsonNode review = root.path("review_result");
                if (review.isMissingNode() || review.isNull()) {
                    review = root.has("dimensions") || root.has("overview") ? root : null;
                }
                if (review == null || review.isNull()) {
                    throw new IllegalStateException("未返回审查结果");
                }
                outputs.put("review_result", objectMapper.writeValueAsString(review));
            }

            String status = task.isStopRequested() ? "stopped" : "succeeded";
            publisher.workflowFinished(task.getTaskId(), workflowRunId, status, outputs, null);
        } catch (Exception e) {
            log.error("智能体 [review] 执行失败: {}", e.getMessage(), e);
            publisher.workflowFinished(task.getTaskId(), workflowRunId, "failed", null, e.getMessage());
        }
    }

    /**
     * 把 dimensions(JSON 数组 {@code [{title,desc}]}) 转成提示词里的条目文本
     */
    private String dimensionsText(String raw) {
        if (isBlank(raw) || "[]".equals(raw.trim())) {
            return "资质文件检查（资质完整性、有效性）、报价合规检查（报价合理性、一致性）、"
                    + "技术方案检查（技术响应度、方案可行性）、格式规范检查（格式、错别字、语病）";
        }
        StringBuilder sb = new StringBuilder();
        try {
            JsonNode list = objectMapper.readTree(raw);
            if (list.isArray()) {
                for (JsonNode item : list) {
                    String title = item.path("title").asText("");
                    String desc = item.path("desc").asText("");
                    if (title.isEmpty()) {
                        continue;
                    }
                    sb.append("- ").append(title);
                    if (!desc.isEmpty()) {
                        sb.append("：").append(desc);
                    }
                    sb.append('\n');
                }
            } else if (list.isTextual()) {
                // 前端可能传逗号分隔的维度字符串(JSON 化后是带引号的文本)
                for (String title : list.asText("").split("[,，、;；]+")) {
                    if (!title.trim().isEmpty()) {
                        sb.append("- ").append(title.trim()).append('\n');
                    }
                }
            }
        } catch (Exception e) {
            // 非 JSON 时按逗号分隔文本处理
            log.warn("质检维度解析失败, 按分隔文本处理: {}", e.getMessage());
            for (String title : raw.split("[,，、;；]+")) {
                if (!title.trim().isEmpty()) {
                    sb.append("- ").append(title.trim()).append('\n');
                }
            }
        }
        return sb.length() == 0 ? "默认全部维度：资质文件检查、报价合规检查、技术方案检查、格式规范检查" : sb.toString();
    }

    private JsonNode parseObject(String output) throws Exception {
        String text = output == null ? "" : output.replaceAll("```(?:json)?", "").trim();
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IllegalStateException("智能体返回内容不是有效 JSON");
        }
        return objectMapper.readTree(text.substring(start, end + 1));
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        // MinerU 输出的图片语法会占用大量无关字符, 先去掉
        String cleaned = text.replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", "");
        if (cleaned.length() <= max) {
            return cleaned;
        }
        int head = (int) (max * 0.7);
        int tail = max - head;
        return cleaned.substring(0, head) + "\n……(中间内容已省略)……\n" + cleaned.substring(cleaned.length() - tail);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
