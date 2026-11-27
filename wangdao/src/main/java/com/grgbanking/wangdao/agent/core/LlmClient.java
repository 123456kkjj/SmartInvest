package com.grgbanking.wangdao.agent.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.domain.model.LlmModelConfig;
import com.grgbanking.wangdao.service.system.ILlmModelConfigService;
import io.netty.channel.ChannelOption;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM 统一客户端(OpenAI 兼容 /chat/completions 流式协议)。
 * <p>启用中的数据库配置优先于 yml 全局通道；启用配置的模型名优先于应用级模型名。
 * 生成参数则由应用级配置优先，数据库启用配置兜底。</p>
 */
@Slf4j
@Component
public class LlmClient {

    private static final String DONE_FLAG = "[DONE]";
    private static final String CHAT_COMPLETIONS_URI = "/chat/completions";

    private final AgentProperties properties;
    private final ObjectMapper objectMapper;
    private final ILlmModelConfigService modelConfigService;
    private final Map<String, WebClient> webClients = new ConcurrentHashMap<>();
    private volatile String channelFingerprint = "";

    public LlmClient(AgentProperties properties, ObjectMapper objectMapper,
                     ILlmModelConfigService modelConfigService) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.modelConfigService = modelConfigService;
    }

    /**
     * 流式调用, 立即返回可取消句柄。
     *
     * @param request  请求参数
     * @param listener 流式回调
     * @return 取消句柄(用于停止生成)
     */
    public Disposable stream(LlmChatRequest request, LlmStreamListener listener) {
        LlmModelConfig enabledConfig = modelConfigService.getEnabledConfig();
        WebClient webClient = resolveWebClient(enabledConfig);
        return webClient.post()
                .uri(CHAT_COMPLETIONS_URI)
                .bodyValue(buildBody(request, enabledConfig))
                .retrieve()
                .bodyToFlux(String.class)
                .takeUntil(DONE_FLAG::equals)
                .filter(data -> !DONE_FLAG.equals(data))
                .subscribe(
                        data -> handleDataLine(data, listener),
                        listener::onError,
                        listener::onComplete);
    }

    /**
     * 通道优先级：数据库启用配置 > yml 全局配置。
     * WebClient 按通道指纹复用，切换或修改启用通道时清理旧实例。
     */
    private WebClient resolveWebClient(LlmModelConfig enabledConfig) {
        AgentProperties.Llm global = properties.getLlm();
        String baseUrl = enabledConfig != null ? enabledConfig.getBaseUrl() : global.getBaseUrl();
        String apiKey = enabledConfig != null ? enabledConfig.getApiKey() : global.getApiKey();
        if (!StringUtils.hasText(baseUrl)) {
            throw new IllegalStateException("LLM 接口地址未配置");
        }
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("LLM API Key 未配置");
        }
        String normalizedBaseUrl = normalizeBaseUrl(baseUrl);
        String fingerprint = normalizedBaseUrl + "\n" + apiKey;
        synchronized (this) {
            if (!fingerprint.equals(channelFingerprint)) {
                webClients.clear();
                channelFingerprint = fingerprint;
            }
            return webClients.computeIfAbsent(fingerprint,
                    key -> createWebClient(normalizedBaseUrl, apiKey));
        }
    }

    private WebClient createWebClient(String baseUrl, String apiKey) {
        AgentProperties.Llm llm = properties.getLlm();
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, llm.getConnectTimeoutMs())
                .responseTimeout(Duration.ofMillis(llm.getReadTimeoutMs()));
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    /**
     * 组装请求体。extra 只允许补充协议参数，不能覆盖 model/stream/messages 等核心字段。
     */
    private Map<String, Object> buildBody(LlmChatRequest request, LlmModelConfig enabledConfig) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (enabledConfig != null) {
            body.putAll(parseExtra(enabledConfig.getExtra()));
        }
        if (request.getExtraParams() != null && !request.getExtraParams().isEmpty()) {
            body.putAll(request.getExtraParams());
        }

        String model;
        if (enabledConfig != null && StringUtils.hasText(enabledConfig.getModel())) {
            model = enabledConfig.getModel();
        } else if (StringUtils.hasText(request.getModel())) {
            model = request.getModel();
        } else {
            model = properties.getLlm().getModel();
        }
        if (!StringUtils.hasText(model)) {
            throw new IllegalStateException("LLM 模型名未配置");
        }
        body.put("model", model);
        body.put("stream", true);

        Double temperature = request.getTemperature() != null ? request.getTemperature()
                : enabledConfig != null ? enabledConfig.getTemperature() : null;
        if (temperature != null) {
            body.put("temperature", temperature);
        }
        Integer maxTokens = request.getMaxTokens() != null ? request.getMaxTokens()
                : enabledConfig != null ? enabledConfig.getMaxTokens() : null;
        if (maxTokens != null) {
            body.put("max_tokens", maxTokens);
        }

        List<Map<String, String>> messages = new ArrayList<>();
        for (LlmMessage msg : request.getMessages()) {
            Map<String, String> message = new LinkedHashMap<>(2);
            message.put("role", msg.getRole());
            message.put("content", msg.getContent());
            messages.add(message);
        }
        body.put("messages", messages);
        return body;
    }

    private Map<String, Object> parseExtra(String extra) {
        if (!StringUtils.hasText(extra)) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(extra, new TypeReference<LinkedHashMap<String, Object>>() { });
        } catch (Exception e) {
            throw new IllegalStateException("启用模型配置的透传参数JSON解析失败", e);
        }
    }

    private String normalizeBaseUrl(String baseUrl) {
        String value = baseUrl.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    /**
     * 解析单条 SSE data: 只取 choices[0].delta.content；
     * 思考内容(delta.reasoning_content)与空块直接丢弃。
     */
    private void handleDataLine(String data, LlmStreamListener listener) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode choice = root.path("choices").path(0);
            if (choice.isMissingNode()) {
                return;
            }
            String token = choice.path("delta").path("content").asText("");
            if (!token.isEmpty()) {
                listener.onToken(token);
            }
        } catch (Exception e) {
            log.warn("LLM SSE data 解析失败, 跳过该行: {}", abbreviate(data), e);
        }
    }

    private String abbreviate(String data) {
        return data != null && data.length() > 200 ? data.substring(0, 200) + "..." : data;
    }
}
