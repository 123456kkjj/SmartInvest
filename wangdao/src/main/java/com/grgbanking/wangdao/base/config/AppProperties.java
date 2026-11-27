package com.grgbanking.wangdao.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 应用部署形态配置（对应 yml 中 app.* 配置段）
 *
 * <pre>
 * app:
 *   mode: enterprise(默认, 企业版全功能) | personal(个人版, 仅业务功能与模型配置)
 * </pre>
 */
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /** 企业版 */
    public static final String MODE_ENTERPRISE = "enterprise";

    /** 个人版 */
    public static final String MODE_PERSONAL = "personal";

    /** 部署形态 */
    private String mode = MODE_ENTERPRISE;

    /** 个人版内置自动登录账号（需存在于数据库中） */
    private String personalUsername = "admin";

    /**
     * 是否为个人版形态
     */
    public boolean personalMode() {
        return MODE_PERSONAL.equalsIgnoreCase(mode);
    }

    /**
     * 当前形态启用的能力清单（轻量版：仅区分后台管理能力，后续可扩展为细粒度能力）。
     */
    public Set<String> capabilities() {
        Set<String> caps = new LinkedHashSet<>();
        if (!personalMode()) {
            caps.add("ADMIN");
        }
        return Collections.unmodifiableSet(caps);
    }
}
