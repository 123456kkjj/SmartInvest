package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Embedding 通道保存参数。只保留市面 OpenAI 兼容服务的最小通用字段。
 */
@Data
@ApiModel("Embedding通道保存参数")
public class SaveEmbeddingModelConfigRequest {

    @NotBlank(message = "[配置名称]不能为空")
    @Size(max = 100, message = "[配置名称]长度不能超过100")
    private String name;

    @NotBlank(message = "[接口地址]不能为空")
    @Size(max = 500, message = "[接口地址]长度不能超过500")
    private String baseUrl;

    @Size(max = 512, message = "[API Key]长度不能超过512")
    @ApiModelProperty("API Key；编辑时留空表示不修改")
    private String apiKey;

    @NotBlank(message = "[模型名]不能为空")
    @Size(max = 200, message = "[模型名]长度不能超过200")
    private String model;

    @Min(value = 1, message = "[向量维度]必须大于0")
    @ApiModelProperty("可选；不填使用服务默认维度")
    private Integer dimensions;
}
