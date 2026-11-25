package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;

/**
 *  模型列表入参
 */
@Data
@ApiModel("问答模型列表查询入参")
public class ChatBotListRequest {

    @ApiModelProperty("问答模型是否展示")
    @NotNull(message = "未选择是否展示")
    private Boolean showKey;

}
