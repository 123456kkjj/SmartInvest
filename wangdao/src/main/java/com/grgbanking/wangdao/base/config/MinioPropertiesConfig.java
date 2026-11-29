package com.grgbanking.wangdao.base.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author ranyao
 * @date 2022/12/06 10:14
 */
@Component
@Getter
public class MinioPropertiesConfig {

    /**
     * 服务器 URL
     */
    @Value("${cloud.aws.s3.endpoint}")
    private String endpoint;

    /**
     * Access key
     */
    @Value("${cloud.aws.credentials.access-key}")
    private String accessKey;

    /**
     * Secret key
     */
    @Value("${cloud.aws.credentials.secret-key}")
    private String secretKey;

    /**
     * 默认的 bucket 名称
     */
    @Value("${cloud.aws.s3.bucketName}")
    private String bucketName;

    @Value("${cloud.aws.s3.type}")
    private String type;

    /**
     * 本地存储根目录（为空时默认 %LOCALAPPDATA%/XingeSingle/files）
     */
    @Value("${cloud.aws.s3.localPath:}")
    private String localPath;

}
