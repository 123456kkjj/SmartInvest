package com.grgbanking.wangdao.service.system;

import com.grgbanking.wangdao.domain.model.LlmModelConfig;
import com.grgbanking.wangdao.domain.param.model.LlmModelConfigResponse;
import com.grgbanking.wangdao.domain.param.model.SaveLlmModelConfigRequest;

import java.util.List;

public interface ILlmModelConfigService {

    List<LlmModelConfigResponse> listConfigs();

    LlmModelConfigResponse detail(Long id);

    void create(SaveLlmModelConfigRequest request);

    void updateById(Long id, SaveLlmModelConfigRequest request);

    void deleteById(Long id);

    void enable(Long id);

    void disable(Long id);

    void testConnection(Long id);

    /**
     * 获取当前启用配置并解密 API Key；无启用配置时返回 null。
     * 仅供智能体内部调用，禁止直接作为接口响应返回。
     */
    LlmModelConfig getEnabledConfig();
}
