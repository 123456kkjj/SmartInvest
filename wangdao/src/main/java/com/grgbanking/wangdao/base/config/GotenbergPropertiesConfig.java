package com.grgbanking.wangdao.base.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Gotenberg 文件转 PDF 服务配置
 *以及它的直接上级分组节点（group）：编号+标题；
 * @author qoder
 */
@Component
@Getter
public class GotenbergPropertiesConfig {

    /**
     * Gotenberg API 地址
     */
    @Value("${gotenberg.api-url}")
    private String apiUrl;

    /**
     * LibreOffice 文档转换接口地址
     */
    @Value("${gotenberg.libreoffice-convert-url}")
    private String libreofficeConvertUrl;

    /**
     * 请求超时时间（毫秒）
     */
    @Value("${gotenberg.timeout}")
    private int timeout;

}