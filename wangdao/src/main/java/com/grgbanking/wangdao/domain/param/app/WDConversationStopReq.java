package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel("会话停止请求参数")
public class WDConversationStopReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotNull(message = "配置id不能为空")
    private Long configId;

    @ApiModelProperty(value = "任务id", required = true)
    @NotBlank(message = "任务id不能为空")
    private String taskId;
}
