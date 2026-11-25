package com.grgbanking.wangdao.tenant.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.grgbanking.wangdao.tenant.TenantContextWebFilter;
import com.grgbanking.wangdao.tenant.TenantDatabaseInterceptor;
import com.grgbanking.wangdao.tenant.TenantUtils;
import com.grgbanking.wangdao.tenant.aop.TenantIgnoreAspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author hsheng
 * @description: TODO
 * @date 2025/2/8 9:25
 */
@Configuration
@ConditionalOnProperty(prefix = "ai.tenant", value = "enable", matchIfMissing = false) // 允许使用 ai.tenant.enable=true 开启多租户，默认关闭
@EnableConfigurationProperties(TenantProperties.class)
public class TenantAutoConfiguration {

    @Bean
    public TenantIgnoreAspect tenantIgnoreAspect() {
        return new TenantIgnoreAspect();
    }

    /*@Bean
    public TenantLineInnerInterceptor tenantLineInnerInterceptor(TenantProperties properties,
                                                                 MybatisPlusInterceptor interceptor) {
        TenantLineInnerInterceptor inner = new TenantLineInnerInterceptor(new TenantDatabaseInterceptor(properties));
        // 添加到 interceptor 中
        // 需要加在首个，主要是为了在分页插件前面。这个是 MyBatis Plus 的规定
        MyBatisUtils.addInterceptor(interceptor, inner, 0);
        return inner;
    }*/

    @Bean
    public MybatisPlusInterceptor tenantLineInnerInterceptor(TenantProperties properties) {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantDatabaseInterceptor(properties)));
        return interceptor;
    }

    /**
     * 租户过滤器配置
     * @return
     */
    @Bean
    public FilterRegistrationBean<TenantContextWebFilter> tenantContextWebFilter() {
        FilterRegistrationBean<TenantContextWebFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TenantContextWebFilter());
        registrationBean.setOrder(TenantUtils.TENANT_CONTEXT_FILTER);
        return registrationBean;
    }
}
