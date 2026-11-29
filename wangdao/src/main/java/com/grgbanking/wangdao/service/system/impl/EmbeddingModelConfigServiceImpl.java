package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.grgbanking.wangdao.agent.config.AgentProperties;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.EmbeddingModelConfig;
import com.grgbanking.wangdao.domain.param.model.EmbeddingModelConfigResponse;
import com.grgbanking.wangdao.domain.param.model.SaveEmbeddingModelConfigRequest;
import com.grgbanking.wangdao.mapper.EmbeddingModelConfigMapper;
import com.grgbanking.wangdao.service.system.IEmbeddingModelConfigService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmbeddingModelConfigServiceImpl
        extends ServiceImpl<EmbeddingModelConfigMapper, EmbeddingModelConfig>
        implements IEmbeddingModelConfigService {

    private final AgentProperties agentProperties;
    private final ObjectMapper objectMapper;

    @Override
    public List<EmbeddingModelConfigResponse> listConfigs() {
        List<EmbeddingModelConfig> entities = this.list(Wrappers.<EmbeddingModelConfig>lambdaQuery()
                .orderByDesc(EmbeddingModelConfig::getEnabled)
                .orderByDesc(EmbeddingModelConfig::getUpdateTime));
        List<EmbeddingModelConfigResponse> result = new ArrayList<>(entities.size());
        for (EmbeddingModelConfig entity : entities) {
            result.add(toResponse(entity));
        }
        return result;
    }

    @Override
    public EmbeddingModelConfigResponse detail(Long id) {
        return toResponse(getRequired(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SaveEmbeddingModelConfigRequest request) {
        validate(null, request);
        Assert.isTrue(StringUtils.hasText(request.getApiKey()), "API Key不能为空");
        EmbeddingModelConfig entity = new EmbeddingModelConfig();
        applyRequest(entity, request);
        entity.setApiKey(encrypt(request.getApiKey().trim()));
        entity.setEnabled(false);
        Assert.isTrue(this.save(entity), "保存Embedding配置失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long id, SaveEmbeddingModelConfigRequest request) {
        EmbeddingModelConfig entity = getRequired(id);
        validate(id, request);
        String originalApiKey = entity.getApiKey();
        Boolean originalEnabled = entity.getEnabled();
        applyRequest(entity, request);
        entity.setApiKey(StringUtils.hasText(request.getApiKey())
                ? encrypt(request.getApiKey().trim()) : originalApiKey);
        entity.setEnabled(originalEnabled);
        Assert.isTrue(this.updateById(entity), "修改Embedding配置失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        getRequired(id);
        Assert.isTrue(this.removeById(id), "删除Embedding配置失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enable(Long id) {
        EmbeddingModelConfig entity = getRequired(id);
        this.update(Wrappers.<EmbeddingModelConfig>lambdaUpdate()
                .set(EmbeddingModelConfig::getEnabled, false)
                .eq(EmbeddingModelConfig::getEnabled, true));
        entity.setEnabled(true);
        Assert.isTrue(this.updateById(entity), "启用Embedding配置失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(Long id) {
        EmbeddingModelConfig entity = getRequired(id);
        entity.setEnabled(false);
        Assert.isTrue(this.updateById(entity), "停用Embedding配置失败");
    }

    @Override
    public void testConnection(Long id) {
        EmbeddingModelConfig entity = getRequired(id);
        decryptApiKey(entity);
        int timeoutMs = agentProperties.getModelAdmin().getTestConnectTimeoutMs();
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, timeoutMs)
                .responseTimeout(Duration.ofMillis(timeoutMs));
        WebClient webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", entity.getModel());
        body.put("input", "ping");
        if (entity.getDimensions() != null && entity.getDimensions() > 0) {
            body.put("dimensions", entity.getDimensions());
        }
        String endpoint = embeddingEndpoint(entity.getBaseUrl());
        try {
            String result = webClient.post()
                    .uri(endpoint)
                    .header("Authorization", "Bearer " + entity.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .exchangeToMono(response -> {
                        if (response.statusCode().is2xxSuccessful()) {
                            return response.bodyToMono(String.class);
                        }
                        return response.bodyToMono(String.class).defaultIfEmpty("")
                                .flatMap(errorBody -> Mono.error(new BaseException(
                                        "Embedding连接失败，HTTP " + response.statusCode().value()
                                                + "：" + safeMessage(errorBody, entity.getApiKey(), false))));
                    })
                    .block(Duration.ofMillis(timeoutMs + 1000L));
            JsonNode root = objectMapper.readTree(result == null ? "{}" : result);
            JsonNode data = root.path("data");
            Assert.isTrue(data.isArray() && data.size() > 0 && data.get(0).path("embedding").isArray(),
                    "Embedding接口返回异常：未找到向量数据");
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseException("Embedding连接失败：" + safeMessage(e.getMessage(), entity.getApiKey(), true), e);
        }
    }

    @Override
    public EmbeddingModelConfig getEnabledConfig() {
        EmbeddingModelConfig config = this.getOne(Wrappers.<EmbeddingModelConfig>lambdaQuery()
                .eq(EmbeddingModelConfig::getEnabled, true).last("LIMIT 1"));
        if (config != null) {
            decryptApiKey(config);
        }
        return config;
    }

    private EmbeddingModelConfig getRequired(Long id) {
        EmbeddingModelConfig entity = super.getById(id);
        Assert.notNull(entity, "Embedding配置不存在");
        return entity;
    }

    private void validate(Long id, SaveEmbeddingModelConfigRequest request) {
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
        long sameNameCount = this.count(Wrappers.<EmbeddingModelConfig>lambdaQuery()
                .ne(id != null, EmbeddingModelConfig::getId, id)
                .eq(EmbeddingModelConfig::getName, request.getName()));
        Assert.isTrue(sameNameCount == 0, "已存在相同配置名称");
    }

    private void applyRequest(EmbeddingModelConfig entity, SaveEmbeddingModelConfigRequest request) {
        entity.setName(request.getName());
        entity.setBaseUrl(request.getBaseUrl());
        entity.setModel(request.getModel());
        entity.setDimensions(request.getDimensions());
    }

    private EmbeddingModelConfigResponse toResponse(EmbeddingModelConfig entity) {
        String plainApiKey = decrypt(entity.getApiKey());
        EmbeddingModelConfigResponse response = new EmbeddingModelConfigResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setBaseUrl(entity.getBaseUrl());
        response.setApiKey(maskApiKey(plainApiKey));
        response.setModel(entity.getModel());
        response.setDimensions(entity.getDimensions());
        response.setEnabled(entity.getEnabled());
        response.setCreateTime(entity.getCreateTime());
        response.setUpdateTime(entity.getUpdateTime());
        return response;
    }

    private String encrypt(String plainApiKey) {
        return AESUtils.encrypt(plainApiKey, aesSecret());
    }

    private String decrypt(String encryptedApiKey) {
        String value = AESUtils.decrypt(encryptedApiKey, aesSecret());
        Assert.notBlank(value, "API Key解密失败，请检查模型配置AES密钥");
        return value;
    }

    private void decryptApiKey(EmbeddingModelConfig entity) {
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

    private String embeddingEndpoint(String baseUrl) {
        String normalized = normalizeBaseUrl(baseUrl);
        return normalized.endsWith("/embeddings") ? normalized : normalized + "/embeddings";
    }

    private String safeMessage(String message, String apiKey, boolean fromException) {
        String value = StringUtils.hasText(message) ? message : "未知错误";
        if (StringUtils.hasText(apiKey)) {
            value = value.replace(apiKey, "******");
        }
        if (fromException && value.length() > 200) {
            value = value.substring(0, 200) + "...";
        }
        return value;
    }
}
