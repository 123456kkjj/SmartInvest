package com.grgbanking.wangdao.agent.prompt;

import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.agent.core.LlmMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prompt 模板仓库
 * <p>
 * 加载优先级: 外部目录(agent.prompts-dir, 支持热更) &gt; classpath:agent/prompts/*.txt
 * <br>模板格式: 以 "### role: system/user/assistant" 分段, 未分段时整体作为 user 消息;
 * 变量占位 {{var}} 渲染时替换, 未提供的变量替换为空串。
 * </p>
 */
@Slf4j
@Component
public class PromptStore {

    private static final Pattern ROLE_LINE = Pattern.compile("^###\\s*role:\\s*(\\w+)\\s*$");
    private static final Pattern VARIABLE = Pattern.compile("\\{\\{([a-zA-Z0-9_]+)\\}\\}");

    private final AgentProperties properties;
    /** name(不含扩展名) → 模板原文 */
    private final Map<String, String> templates = new ConcurrentHashMap<>();

    public PromptStore(AgentProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void init() throws IOException {
        loadFromClasspath();
        overrideFromExternalDir();
        log.info("PromptStore 初始化完成, 已加载模板: {}", templates.keySet());
    }

    /**
     * 获取模板(不存在时抛异常, 快速暴露配置错误)
     */
    public String require(String name) {
        String template = templates.get(name);
        if (template == null) {
            throw new IllegalStateException("Prompt 模板不存在: " + name + ", 已加载: " + templates.keySet());
        }
        return template;
    }

    /**
     * 渲染模板为对话消息列表(按 role 分段, 变量替换)
     */
    public List<LlmMessage> render(String template, Map<String, Object> variables) {
        List<LlmMessage> messages = new ArrayList<>();
        String currentRole = null;
        StringBuilder current = new StringBuilder();
        for (String line : template.split("\n", -1)) {
            Matcher m = ROLE_LINE.matcher(line.trim());
            if (m.matches()) {
                addMessage(messages, currentRole, current);
                currentRole = m.group(1);
                current.setLength(0);
            } else {
                current.append(line).append('\n');
            }
        }
        addMessage(messages, currentRole, current);
        if (messages.isEmpty()) {
            return Collections.singletonList(LlmMessage.user(replaceVariables(template, variables)));
        }
        // 逐条渲染变量
        List<LlmMessage> rendered = new ArrayList<>(messages.size());
        for (LlmMessage msg : messages) {
            rendered.add(LlmMessage.of(msg.getRole(), replaceVariables(msg.getContent(), variables)));
        }
        return rendered;
    }

    private void addMessage(List<LlmMessage> messages, String role, StringBuilder content) {
        String text = content.toString().trim();
        if (text.isEmpty()) {
            return;
        }
        messages.add(LlmMessage.of(role != null ? role : "user", text));
    }

    /**
     * 变量替换: 未提供的变量替换为空串(与 Dify 宽容行为一致)
     */
    private String replaceVariables(String text, Map<String, Object> variables) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        Matcher m = VARIABLE.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            Object value = variables != null ? variables.get(m.group(1)) : null;
            m.appendReplacement(sb, Matcher.quoteReplacement(value == null ? "" : String.valueOf(value)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private void loadFromClasspath() throws IOException {
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath:agent/prompts/*.txt");
        for (Resource resource : resources) {
            String filename = resource.getFilename();
            if (filename == null) {
                continue;
            }
            String name = filename.substring(0, filename.length() - ".txt".length());
            templates.put(name, new String(FileCopyUtils.copyToByteArray(resource.getInputStream()), StandardCharsets.UTF_8));
        }
    }

    private void overrideFromExternalDir() throws IOException {
        String dir = properties.getPromptsDir();
        if (!StringUtils.hasText(dir)) {
            return;
        }
        File folder = new File(dir);
        File[] files = folder.listFiles((d, name) -> name.endsWith(".txt"));
        if (files == null) {
            return;
        }
        for (File file : files) {
            String name = file.getName().substring(0, file.getName().length() - ".txt".length());
            templates.put(name, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            log.info("Prompt 模板 [{}] 已被外部目录覆盖: {}", name, file.getAbsolutePath());
        }
    }
}
