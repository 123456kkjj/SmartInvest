package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lijiheng
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "GetChatModelListResponse", description = "模型列表查询结果")
public class GetChatModelListResponse {

    @ApiModelProperty(value = "模型主键")
    private Long id;

    @ApiModelProperty("模型名称")
    private String modelName;

    @ApiModelProperty("模型编码")
    private String modelCode;
}
