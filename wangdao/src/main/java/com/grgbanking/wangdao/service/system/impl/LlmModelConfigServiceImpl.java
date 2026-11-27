package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.LlmModelConfig;
import com.grgbanking.wangdao.domain.param.model.LlmModelConfigResponse;
import com.grgbanking.wangdao.domain.param.model.SaveLlmModelConfigRequest;
import com.grgbanking.wangdao.mapper.LlmModelConfigMapper;
import com.grgbanking.wangdao.service.system.ILlmModelConfigService;
import com.grgbanking.wangdao.utils.AESUtils;
import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LlmModelConfigServiceImpl extends ServiceImpl<LlmModelConfigMapper, LlmModelConfig>
        implements ILlmModelConfigService {

    private final AgentProperties agentProperties;
    private final ObjectMapper objectMapper;
    private volatile EnabledCache enabledCache;

    @Override
    public List<LlmModelConfigResponse> listConfigs() {
        List<LlmModelConfig> entities = this.list(Wrappers.<LlmModelConfig>lambdaQuery()
                .orderByDesc(LlmModelConfig::getEnabled)
                .orderByDesc(LlmModelConfig::getUpdateTime));
        List<LlmModelConfigResponse> result = new ArrayList<>(entities.size());
        for (LlmModelConfig entity : entities) {
            result.add(toResponse(entity));
        }
        return result;
    }

    @Override
    public LlmModelConfigResponse detail(Long id) {
        return toResponse(getRequired(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SaveLlmModelConfigRequest request) {
        validate(null, request);
        Assert.isTrue(StringUtils.hasText(request.getApiKey()), "API Key不能为空");
        LlmModelConfig entity = new LlmModelConfig();
        applyRequest(entity, request);
        entity.setApiKey(encrypt(request.getApiKey().trim()));
        entity.setEnabled(false);
        Assert.isTrue(this.save(entity), "保存模型配置失败");
        invalidateEnabledCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long id, SaveLlmModelConfigRequest request) {
        LlmModelConfig entity = getRequired(id);
        validate(id, request);
        String originalApiKey = entity.getApiKey();
        Boolean originalEnabled = entity.getEnabled();
        applyRequest(entity, request);
        entity.setApiKey(StringUtils.hasText(request.getApiKey())
                ? encrypt(request.getApiKey().trim()) : originalApiKey);
        entity.setEnabled(originalEnabled);
        Assert.isTrue(this.updateById(entity), "修改模型配置失败");
        invalidateEnabledCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        getRequired(id);
        Assert.isTrue(this.removeById(id), "删除模型配置失败");
        invalidateEnabledCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enable(Long id) {
        LlmModelConfig entity = getRequired(id);
        this.update(Wrappers.<LlmModelConfig>lambdaUpdate()
                .set(LlmModelConfig::getEnabled, false)
                .eq(LlmModelConfig::getEnabled, true));
        entity.setEnabled(true);
        Assert.isTrue(this.updateById(entity), "启用模型配置失败");
        invalidateEnabledCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(Long id) {
        LlmModelConfig entity = getRequired(id);
        entity.setEnabled(false);
        Assert.isTrue(this.updateById(entity), "停用模型配置失败");
        invalidateEnabledCache();
    }

    @Override
    public void testConnection(Long id) {
        LlmModelConfig entity = getRequired(id);
        decryptApiKey(entity);
        int timeoutMs = agentProperties.getModelAdmin().getTestConnectTimeoutMs();
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, timeoutMs)
                .responseTimeout(Duration.ofMillis(timeoutMs));
        WebClient webClient = WebClient.builder()
                .baseUrl(normalizeBaseUrl(entity.getBaseUrl()))
                .defaultHeader("Authorization", "Bearer " + entity.getApiKey())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", entity.getModel());
        body.put("stream", false);
        body.put("max_tokens", 1);
        Map<String, String> message = new LinkedHashMap<>();
        message.put("role", "user");
        message.put("content", "ping");
        body.put("messages", Collections.singletonList(message));
        try {
            webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(body)
                    .exchangeToMono(response -> {
                        if (response.statusCode().is2xxSuccessful()) {
                            return response.bodyToMono(String.class);
                        }
                        return response.bodyToMono(String.class).defaultIfEmpty("")
                                .flatMap(errorBody -> Mono.error(new BaseException(
                                        "模型连接失败，HTTP " + response.statusCode().value()
                                                + "：" + errorMessage(errorBody, entity.getApiKey()))));
                    })
                    .block(Duration.ofMillis(timeoutMs + 1000L));
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseException("模型连接失败：" + safeMessage(e, entity.getApiKey()), e);
        }
    }

    @Override
    public LlmModelConfig getEnabledConfig() {
        long ttlMs = agentProperties.getModelAdmin().getEnabledCacheTtlMs();
        long now = System.currentTimeMillis();
        EnabledCache snapshot = enabledCache;
        if (ttlMs > 0 && snapshot != null && now < snapshot.expireAt) {
            return snapshot.config;
        }
        synchronized (this) {
            snapshot = enabledCache;
            now = System.currentTimeMillis();
            if (ttlMs > 0 && snapshot != null && now < snapshot.expireAt) {
                return snapshot.config;
            }
            LlmModelConfig config = this.getOne(Wrappers.<LlmModelConfig>lambdaQuery()
                    .eq(LlmModelConfig::getEnabled, true).last("LIMIT 1"));
            if (config != null) {
                decryptApiKey(config);
            }
            enabledCache = new EnabledCache(config, now + Math.max(ttlMs, 0));
            return config;
        }
    }

    private LlmModelConfig getRequired(Long id) {
        LlmModelConfig entity = super.getById(id);
        Assert.notNull(entity, "模型配置不存在");
        return entity;
    }

    private void validate(Long id, SaveLlmModelConfigRequest request) {
        request.setName(request.getName().trim());
        request.setBaseUrl(normalizeBaseUrl(request.getBaseUrl()));
        request.setModel(request.getModel().trim());
        try {
            URI uri = URI.create(request.getBaseUrl());
            Assert.isTrue(("http".equalsIgnoreCase(uri.getScheme())
                            || "https".equalsIgnoreCase(uri.getScheme()))
                            && StringUtils.hasText(uri.getHost()),
                    "接口地址必须是有效的HTTP/HTTPS地址");
        } catch (IllegalArgumentException e) {
            throw new BaseException("接口地址格式不正确", e);
        }
        long sameNameCount = this.count(Wrappers.<LlmModelConfig>lambdaQuery()
                .ne(id != null, LlmModelConfig::getId, id)
                .eq(LlmModelConfig::getName, request.getName()));
        Assert.isTrue(sameNameCount == 0, "已存在相同配置名称");
    }

    private void applyRequest(LlmModelConfig entity, SaveLlmModelConfigRequest request) {
        entity.setName(request.getName());
        entity.setBaseUrl(request.getBaseUrl());
        entity.setModel(request.getModel());
        entity.setTemperature(request.getTemperature());
        entity.setMaxTokens(request.getMaxTokens());
        try {
            entity.setExtra(request.getExtra() == null || request.getExtra().isEmpty()
                    ? null : objectMapper.writeValueAsString(request.getExtra()));
        } catch (Exception e) {
            throw new BaseException("透传参数不是有效的JSON对象", e);
        }
    }

    private LlmModelConfigResponse toResponse(LlmModelConfig entity) {
        String plainApiKey = decrypt(entity.getApiKey());
        LlmModelConfigResponse response = new LlmModelConfigResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setBaseUrl(entity.getBaseUrl());
        response.setApiKey(maskApiKey(plainApiKey));
        response.setModel(entity.getModel());
        response.setTemperature(entity.getTemperature());
        response.setMaxTokens(entity.getMaxTokens());
        response.setExtra(parseExtra(entity.getExtra()));
        response.setEnabled(entity.getEnabled());
        response.setCreateTime(entity.getCreateTime());
        response.setUpdateTime(entity.getUpdateTime());
        return response;
    }

    private Map<String, Object> parseExtra(String extra) {
        if (!StringUtils.hasText(extra)) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(extra, new TypeReference<LinkedHashMap<String, Object>>() { });
        } catch (Exception e) {
            throw new BaseException("模型配置的透传参数JSON解析失败", e);
        }
    }

    private String encrypt(String plainApiKey) {
        return AESUtils.encrypt(plainApiKey, aesSecret());
    }

    private String decrypt(String encryptedApiKey) {
        String value = AESUtils.decrypt(encryptedApiKey, aesSecret());
        Assert.notBlank(value, "API Key解密失败，请检查模型配置AES密钥");
        return value;
    }

    private void decryptApiKey(LlmModelConfig entity) {
        entity.setApiKey(decrypt(entity.getApiKey()));
    }

    private String aesSecret() {
        String secret = agentProperties.getModelAdmin().getApiKeySecret();
        Assert.isTrue(secret != null && secret.length() == 16, "模型配置AES密钥必须为16位");
        return secret;
    }

    private String maskApiKey(String apiKey) {
        if (!StringUtils.hasText(apiKey)) {
            return "";
        }
        String suffix = apiKey.length() <= 4 ? "" : apiKey.substring(apiKey.length() - 4);
        return (apiKey.startsWith("sk-") ? "sk-" : "") + "****" + suffix;
    }

    private String normalizeBaseUrl(String baseUrl) {
        String value = baseUrl == null ? "" : baseUrl.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private String errorMessage(String errorBody, String apiKey) {
        String message = errorBody;
        try {
            JsonNode root = objectMapper.readTree(errorBody);
            String apiMessage = root.path("error").path("message").asText("");
            if (StringUtils.hasText(apiMessage)) {
                message = apiMessage;
            }
        } catch (Exception ignored) {
            // 非 JSON 错误响应直接返回脱敏后的简要内容。
        }
        return abbreviate(sanitize(message, apiKey));
    }

    private String safeMessage(Exception e, String apiKey) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String message = StringUtils.hasText(cause.getMessage()) ? cause.getMessage() : cause.getClass().getSimpleName();
        return abbreviate(sanitize(message, apiKey));
    }

    private String sanitize(String message, String apiKey) {
        if (message == null) {
            return "未知错误";
        }
        return StringUtils.hasText(apiKey) ? message.replace(apiKey, "******") : message;
    }

    private String abbreviate(String value) {
        return value.length() > 200 ? value.substring(0, 200) + "..." : value;
    }

    private void invalidateEnabledCache() {
        enabledCache = null;
    }

    private static class EnabledCache {
        private final LlmModelConfig config;
        private final long expireAt;

        private EnabledCache(LlmModelConfig config, long expireAt) {
            this.config = config;
            this.expireAt = expireAt;
        }
    }
}
