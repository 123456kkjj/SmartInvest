package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.EmbeddingModelConfig;
import com.grgbanking.wangdao.domain.param.model.EmbeddingModelConfigResponse;
import com.grgbanking.wangdao.domain.param.model.SaveEmbeddingModelConfigRequest;

import java.util.List;

public interface IEmbeddingModelConfigService extends IService<EmbeddingModelConfig> {

    List<EmbeddingModelConfigResponse> listConfigs();

    EmbeddingModelConfigResponse detail(Long id);

    void create(SaveEmbeddingModelConfigRequest request);

    void updateById(Long id, SaveEmbeddingModelConfigRequest request);

    void deleteById(Long id);

    void enable(Long id);

    void disable(Long id);

    void testConnection(Long id);

    EmbeddingModelConfig getEnabledConfig();
}
