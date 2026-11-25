package com.grgbanking.wangdao.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "system.user")
public class SystemUserConfig {
    /**
     * 管理员用户名
     */
    private String adminUser;

    private String adminRole;

}
