package com.grgbanking.wangdao.domain.param.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Embedding 通道展示参数，API Key 仅返回脱敏值。
 */
@Data
@ApiModel("Embedding通道展示参数")
public class EmbeddingModelConfigResponse {

    private Long id;
    private String name;
    private String baseUrl;
    private String apiKey;
    private String model;
    private Integer dimensions;
    private Boolean enabled;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
