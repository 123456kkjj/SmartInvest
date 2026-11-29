package com.grgbanking.wangdao.service.system;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.EmbeddingModelConfig;
import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用 OpenAI 兼容 Embedding 调用客户端。
 * <p>不在代码里绑定任何厂商，只读取当前启用的 Embedding 配置。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmbeddingClient {

    private static final int MAX_BATCH_SIZE = 16;
    private static final long READ_TIMEOUT_MS = 120_000L;

    private final IEmbeddingModelConfigService embeddingModelConfigService;
    private final AgentProperties agentProperties;
    private final ObjectMapper objectMapper;

    public boolean isConfigured() {
        return embeddingModelConfigService.getEnabledConfig() != null;
    }

    public EmbeddingModelConfig requireConfig() {
        EmbeddingModelConfig config = embeddingModelConfigService.getEnabledConfig();
        if (config == null) {
            throw new BaseException("请先在“模型设置 → Embedding 模型”中启用一个 Embedding 配置");
        }
        if (!StringUtils.hasText(config.getBaseUrl()) || !StringUtils.hasText(config.getModel())) {
            throw new BaseException("Embedding 配置不完整，请检查接口地址和模型名");
        }
        return config;
    }

    /**
     * 批量生成向量。返回顺序与输入顺序一致。
     */
    public List<float[]> embed(List<String> inputs) {
        if (inputs == null || inputs.isEmpty()) {
            return new ArrayList<>();
        }
        EmbeddingModelConfig config = requireConfig();
        if (inputs.size() > MAX_BATCH_SIZE) {
            throw new BaseException("Embedding 单次批量不能超过 " + MAX_BATCH_SIZE + " 条");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", config.getModel());
        body.put("input", inputs);
        if (config.getDimensions() != null && config.getDimensions() > 0) {
            body.put("dimensions", config.getDimensions());
        }

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, timeoutMs())
                .responseTimeout(Duration.ofMillis(READ_TIMEOUT_MS));
        WebClient webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();

        String endpoint = endpoint(config.getBaseUrl());
        try {
            String response = webClient.post()
                    .uri(endpoint)
                    .header("Authorization", "Bearer " + config.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .exchangeToMono(resp -> {
                        if (resp.statusCode().is2xxSuccessful()) {
                            return resp.bodyToMono(String.class);
                        }
                        return resp.bodyToMono(String.class).defaultIfEmpty("")
                                .flatMap(error -> Mono.error(new BaseException(
                                        "Embedding 调用失败，HTTP " + resp.statusCode().value()
                                                + "：" + safeMessage(error, config.getApiKey(), false))));
                    })
                    .block(Duration.ofMillis(READ_TIMEOUT_MS + timeoutMs()));
            JsonNode root = objectMapper.readTree(response == null ? "{}" : response);
            JsonNode data = root.path("data");
            if (!data.isArray() || data.size() != inputs.size()) {
                throw new BaseException("Embedding 返回数量异常：期望 " + inputs.size()
                        + " 条，实际 " + (data.isArray() ? data.size() : 0) + " 条");
            }
            List<float[]> result = new ArrayList<>(inputs.size());
            for (int i = 0; i < inputs.size(); i++) {
                JsonNode item = data.get(i);
                JsonNode embedding = item.path("embedding");
                if (!embedding.isArray() || embedding.size() == 0) {
                    throw new BaseException("Embedding 接口没有返回有效向量");
                }
                float[] vector = new float[embedding.size()];
                for (int j = 0; j < embedding.size(); j++) {
                    vector[j] = (float) embedding.get(j).asDouble();
                }
                result.add(vector);
            }
            return result;
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseException("Embedding 调用失败：" + safeMessage(e.getMessage(), config.getApiKey(), true), e);
        }
    }

    public float[] embedOne(String input) {
        List<float[]> vectors = embed(List.of(input));
        return vectors.get(0);
    }

    private int timeoutMs() {
        int configured = agentProperties.getModelAdmin().getTestConnectTimeoutMs();
        return Math.max(configured, 10_000);
    }

    private String endpoint(String baseUrl) {
        String normalized = baseUrl == null ? "" : baseUrl.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        try {
            URI.create(normalized);
        } catch (IllegalArgumentException e) {
            throw new BaseException("Embedding 接口地址格式不正确", e);
        }
        return normalized.endsWith("/embeddings") ? normalized : normalized + "/embeddings";
    }

    private String safeMessage(String message, String apiKey, boolean truncate) {
        String value = StringUtils.hasText(message) ? message : "未知错误";
        if (StringUtils.hasText(apiKey)) {
            value = value.replace(apiKey, "******");
        }
        if (truncate && value.length() > 300) {
            value = value.substring(0, 300) + "...";
        }
        return value;
    }
}
