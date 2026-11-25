package com.grgbanking.wangdao.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author huangliwen
 * @date 2025/6/12 11:30
 * @description:
 */

@Component
@ConfigurationProperties(prefix = "wudao.model")
@Data
public class ModelConfig {

    /**
     * 基础地址
     */
    private String baseUrl;

    /**
     * 嵌入地址
     */
    private String embeddingUrl;

    /**
     * 重排地址
     */
    private String rerankUrl;

    /**
     * 嵌入模型
     */
    private String embeddingModel;

    /**
     * 重排模型
     */
    private String rerankModel;


}
