package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 大模型通道保存参数。
 */
@Data
@ApiModel("大模型通道保存参数")
public class SaveLlmModelConfigRequest {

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

    @DecimalMin(value = "0.0", message = "[温度]不能小于0")
    @DecimalMax(value = "2.0", message = "[温度]不能大于2")
    private Double temperature;

    @Min(value = 1, message = "[最大token数]必须大于0")
    private Integer maxTokens;

    @ApiModelProperty("其他OpenAI兼容协议透传参数")
    private Map<String, Object> extra = new LinkedHashMap<>();
}
