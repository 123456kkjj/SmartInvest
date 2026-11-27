package com.grgbanking.wangdao.base.license;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 未激活拦截器注册：只拦业务接口，放行激活/登录/机器码/静态资源等。
 */
@Configuration
@RequiredArgsConstructor
public class LicenseGuardConfig implements WebMvcConfigurer {

    private final LicenseGuardInterceptor licenseGuardInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(licenseGuardInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 错误页
                        "/error",
                        // 授权、机器码、应用形态
                        "/app/**",
                        // 登录相关
                        "/login", "/captcha", "/slide", "/appLogin", "/hubLogin", "/oaLogin", "/logout",
                        // 智能体网关（内部 AppKey 鉴权）
                        "/v1/**",
                        // 长连接
                        "/sse/**", "/ws/**", "/viewLog",
                        // 静态资源与公开资源
                        "/", "/*.html", "/**/*.html", "/**/*.css", "/**/*.js", "/*.ico",
                        "/profile/**", "/image/**", "/wx/**", "/minio/**",
                        "/dict/items", "/sys-config/items", "/parser/callback",
                        // 接口文档
                        "/swagger-ui.html", "/swagger-ui/**", "/doc.html",
                        "/swagger-resources/**", "/webjars/**", "/druid/**",
                        "/v2/api-docs", "/v3/api-docs"
                );
    }
}
