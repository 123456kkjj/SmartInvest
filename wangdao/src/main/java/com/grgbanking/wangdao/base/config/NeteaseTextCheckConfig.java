package com.grgbanking.wangdao.base.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author hsheng
 * @description:
 * @date 2023/9/12 15:36
 */
@Component
@Getter
public class NeteaseTextCheckConfig {

    /**
     * 是否开启
     */
    @Value("${netease.content-detect.enabled}")
    private boolean enabled;

    /**
     * 产品密钥ID，产品标识
     */
    @Value("${netease.content-detect.secret-id}")
    private String secretId;

    /**
     * 产品私有密钥，服务端生成签名信息使用
     */
    @Value("${netease.content-detect.secret-key}")
    private String secretKey;

    /**
     * 业务ID，易盾根据产品业务特点分配
     */
    @Value("${netease.content-detect.business-id}")
    private String businessId;

    /**
     * 接口地址
     */
    @Value("${netease.content-detect.api-url}")
    private String apiUrl;

}
