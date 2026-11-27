package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 智能体大模型通道配置。
 */
@Data
@Accessors(chain = true)
@TableName("llm_model_config")
@ApiModel("大模型通道配置")
public class LlmModelConfig extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("配置名称")
    private String name;

    @ApiModelProperty("OpenAI兼容接口地址")
    private String baseUrl;

    @ApiModelProperty("API Key(AES加密存储)")
    private String apiKey;

    @ApiModelProperty("模型名")
    private String model;

    @ApiModelProperty("温度")
    private Double temperature;

    @ApiModelProperty("最大生成token数")
    private Integer maxTokens;

    @ApiModelProperty("其他透传参数(JSON)")
    private String extra;

    @ApiModelProperty("是否启用")
    private Boolean enabled;
}
