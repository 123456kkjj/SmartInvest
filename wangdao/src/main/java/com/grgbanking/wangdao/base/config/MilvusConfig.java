package com.grgbanking.wangdao.base.config;

import cn.hutool.core.util.StrUtil;
import io.milvus.client.MilvusClient;
import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.service.collection.request.HasCollectionReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PreDestroy;

/**
 * @author huangliwen
 * @date 2025/6/11 16:42
 * @description:
 */

@Configuration
@EnableConfigurationProperties(MilvusProperties.class)
@Slf4j
public class MilvusConfig {

    public static final String DEFAULT_DB_NAME = "default";


    private MilvusClientV2 milvusClient;

    @Bean
    public MilvusClientV2  milvusClient(MilvusProperties properties) {
        if (!properties.isEnabled()) {
            log.info("[Milvus] 已禁用（milvus.enabled=false），跳过连接");
            return null;
        }
        ConnectConfig.ConnectConfigBuilder configer = ConnectConfig.builder()
                .uri(properties.getUri());
        if(StrUtil.isNotEmpty(properties.getUsername()) && StrUtil.isNotEmpty(properties.getPassword())){
            configer.username(properties.getUsername());
            configer.password(properties.getPassword());
        }
        configer.dbName(DEFAULT_DB_NAME);
        ConnectConfig connectConfig = configer.build();
        try {
            this.milvusClient = new MilvusClientV2(connectConfig);
        } catch (Exception e) {
            log.error("[Milvus] 连接失败，{}", properties.getUri(), e);
        }
        return this.milvusClient;
    }



}
