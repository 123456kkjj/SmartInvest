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
 * 通用 Embedding 模型通道配置（OpenAI 兼容）。
 */
@Data
@Accessors(chain = true)
@TableName("embedding_model_config")
@ApiModel("Embedding 模型通道配置")
public class EmbeddingModelConfig extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("配置名称")
    private String name;

    @ApiModelProperty("OpenAI兼容接口地址，例如 https://api.openai.com/v1")
    private String baseUrl;

    @ApiModelProperty("API Key(AES加密存储)")
    private String apiKey;

    @ApiModelProperty("Embedding模型名")
    private String model;

    @ApiModelProperty("向量维度，可选")
    private Integer dimensions;

    @ApiModelProperty("是否启用")
    private Boolean enabled;
}
