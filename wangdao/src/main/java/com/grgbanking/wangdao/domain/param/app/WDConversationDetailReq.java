package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel("悟道会话详情请求参数")
public class WDConversationDetailReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotNull(message = "配置ID不能为空")
    private Long configId;

    @ApiModelProperty(value = "会话ID", required = true)
    @NotBlank(message = "会话ID不能为空")
    private String conversationId;

    @ApiModelProperty(value = "请求数量，1-100，默认20")
    private Integer limit;
}
