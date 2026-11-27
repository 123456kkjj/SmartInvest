package com.grgbanking.wangdao.domain.param.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 大模型通道展示参数，API Key 仅返回脱敏值。
 */
@Data
@ApiModel("大模型通道展示参数")
public class LlmModelConfigResponse {

    private Long id;
    private String name;
    private String baseUrl;
    private String apiKey;
    private String model;
    private Double temperature;
    private Integer maxTokens;
    private Map<String, Object> extra;
    private Boolean enabled;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
