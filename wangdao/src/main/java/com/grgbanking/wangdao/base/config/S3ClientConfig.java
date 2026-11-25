package com.grgbanking.wangdao.base.config;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 覆盖 spring-cloud-aws 自动配置的 S3 客户端：
 * 强制 path 风格寻址，避免容器内 virtual-host 风格拼接出无法解析的 <bucket>.<host> 域名
 */
@Configuration
public class S3ClientConfig {

    @Bean
    public AmazonS3 amazonS3(MinioPropertiesConfig config) {
        return AmazonS3ClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(
                        new BasicAWSCredentials(config.getAccessKey(), config.getSecretKey())))
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(
                        config.getEndpoint(), "us-east-1"))
                .withPathStyleAccessEnabled(true)
                .build();
    }
}