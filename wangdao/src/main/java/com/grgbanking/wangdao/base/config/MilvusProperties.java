package com.grgbanking.wangdao.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author huangliwen
 * @date 2025/6/12 10:17
 * @description: mivul配置属性
 */

@Data
@ConfigurationProperties(prefix = "milvus")
public class MilvusProperties {


    /**
     * Milvus 服务 URI
     */
    private String uri;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;
}
