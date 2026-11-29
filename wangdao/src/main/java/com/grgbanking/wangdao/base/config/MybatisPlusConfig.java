package com.grgbanking.wangdao.base.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Configuration
public class MybatisPlusConfig {

    /** MYSQL / SQLITE，由 mybatis-plus.db-type 配置 */
    @Value("${mybatis-plus.db-type:MYSQL}")
    private String dbType;

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        // 分页插件：按实际数据库方言
        mybatisPlusInterceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.valueOf(dbType.trim().toUpperCase())));
        return mybatisPlusInterceptor;
    }
}
