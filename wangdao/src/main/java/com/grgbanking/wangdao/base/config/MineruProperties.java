package com.grgbanking.wangdao.base.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * MinerU 官方云 API 配置
 * <p>
 * 文档地址：https://mineru.net/apiManage/docs
 * Token 必须通过环境变量 MINERU_TOKEN 注入，禁止写入代码或提交到仓库。
 */
@Component
@Getter
public class MineruProperties {

    /**
     * MinerU 云 API 地址
     */
    @Value("${mineru.api-url:https://mineru.net}")
    private String apiUrl;

    /**
     * API Token（Bearer）
     */
    @Value("${mineru.token:}")
    private String token;

    /**
     * 模型版本：pipeline（默认）/ vlm / MinerU-HTML
     */
    @Value("${mineru.model-version:pipeline}")
    private String modelVersion;

    /**
     * 单次请求超时（毫秒）
     */
    @Value("${mineru.timeout:600000}")
    private int timeout;
}
