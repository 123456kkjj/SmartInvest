package com.grgbanking.wangdao.agent.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.config.AgentProperties;
import io.netty.channel.ChannelOption;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * LLM 统一客户端(OpenAI 兼容 /chat/completions 流式协议)
 * <p>
 * 职责:
 * <ul>
 *   <li>屏蔽各端点差异: 全局 baseUrl/apiKey/model 来自 yml, 请求级参数可覆盖</li>
 *   <li>流式解析 SSE data 行, 过滤思考内容(delta.reasoning_content), 仅回调正文 token</li>
 * </ul>
 */
@Slf4j
@Component
public class LlmClient {

    private static final String DONE_FLAG = "[DONE]";
    private static final String CHAT_COMPLETIONS_URI = "/chat/completions";

    private final AgentProperties properties;
    private final ObjectMapper objectMapper;
    private final WebClient webClient;

    public LlmClient(AgentProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        AgentProperties.Llm llm = properties.getLlm();
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, llm.getConnectTimeoutMs())
                .responseTimeout(Duration.ofMillis(llm.getReadTimeoutMs()));
        this.webClient = WebClient.builder()
                .baseUrl(llm.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + llm.getApiKey())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    /**
     * 流式调用, 立即返回可取消句柄
     *
     * @param request  请求参数(model 为空时使用全局配置)
     * @param listener 流式回调
     * @return 取消句柄(用于停止生成)
     */
    public Disposable stream(LlmChatRequest request, LlmStreamListener listener) {
        return webClient.post()
                .uri(CHAT_COMPLETIONS_URI)
                .bodyValue(buildBody(request))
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
     * 组装请求体: 参数为空不下发, 由端点取默认值; extraParams 原样并入
     */
    private Map<String, Object> buildBody(LlmChatRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        String model = request.getModel() != null ? request.getModel() : properties.getLlm().getModel();
        body.put("model", model);
        body.put("stream", true);
        if (request.getTemperature() != null) {
            body.put("temperature", request.getTemperature());
        }
        if (request.getMaxTokens() != null) {
            body.put("max_tokens", request.getMaxTokens());
        }
        if (request.getExtraParams() != null && !request.getExtraParams().isEmpty()) {
            body.putAll(request.getExtraParams());
        }
        List<Map<String, String>> messages = new ArrayList<>();
        for (LlmMessage msg : request.getMessages()) {
            Map<String, String> m = new LinkedHashMap<>(2);
            m.put("role", msg.getRole());
            m.put("content", msg.getContent());
            messages.add(m);
        }
        body.put("messages", messages);
        return body;
    }

    /**
     * 解析单条 SSE data: 只取 choices[0].delta.content;
     * 思考内容(delta.reasoning_content)与空块直接丢弃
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
            // 单行解析失败不中断整体流, 记录后跳过
            log.warn("LLM SSE data 解析失败, 跳过该行: {}", abbreviate(data), e);
        }
    }

    private String abbreviate(String s) {
        return s != null && s.length() > 200 ? s.substring(0, 200) + "..." : s;
    }
}
