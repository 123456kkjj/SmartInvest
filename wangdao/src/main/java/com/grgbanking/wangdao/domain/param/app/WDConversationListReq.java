package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("悟道会话查询请求")
public class WDConversationListReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotNull(message = "配置ID不能为空")
    private Long configId;

    @ApiModelProperty(value = "请求数量，1-100，默认20")
    private Integer limit;

}
