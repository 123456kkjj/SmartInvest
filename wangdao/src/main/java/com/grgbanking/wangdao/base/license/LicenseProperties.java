package com.grgbanking.wangdao.base.license;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 授权配置（{@code app.license.*}）。
 *
 * <p>默认 {@code enabled=false}：企业版/开发环境不受影响；单机版安装器设
 * {@code LICENSE_ENABLED=true} 并内置公钥。</p>
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.license")
public class LicenseProperties {

    /** 是否启用授权校验 */
    private boolean enabled = false;

    /** 公钥位置（支持 classpath:/file:） */
    private String publicKey = "classpath:license/license-public.pem";

    /** 授权文件目录 */
    private String dataDir = System.getProperty("user.home") + "/.wangdao/license";

    /** 试用天数 */
    private int trialDays = 7;
}
