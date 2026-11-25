package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("会话创建请求参数")
public class WDConversationCreateReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotNull(message = "配置ID不能为空")
    private Long configId;

    @ApiModelProperty(value = "会话名称", required = true)
    @NotBlank(message = "会话名称不能为空")
    private String name;
}
