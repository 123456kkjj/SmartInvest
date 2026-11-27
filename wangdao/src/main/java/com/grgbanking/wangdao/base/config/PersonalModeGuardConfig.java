package com.grgbanking.wangdao.base.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 注册个人版形态守卫拦截器。
 *
 * <p>使用 Spring MVC 拦截器而非 Servlet Filter，避免 Filter 被容器自动重复注册，
 * 同时保证请求已通过 Security 认证后再做形态判断。</p>
 */
@Configuration
@RequiredArgsConstructor
public class PersonalModeGuardConfig implements WebMvcConfigurer {

    private final PersonalModeGuardInterceptor personalModeGuardInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(personalModeGuardInterceptor).addPathPatterns("/**");
    }
}
