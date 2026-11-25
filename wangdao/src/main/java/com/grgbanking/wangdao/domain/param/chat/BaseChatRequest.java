package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Description 文字写作参数
 * @Author ranyao
 * @Date 2023-12-13 9:50
 */
@Data
@ApiModel("文字写作参数")
public class BaseChatRequest {

    @NotNull(message = "[助手主键]不能为空")
    @ApiModelProperty(value = "业务-助手主键", required = true)
    private Long modelId;

    @NotNull(message = "[流水号]不能为空")
    @ApiModelProperty(value = "业务-流水号")
    private String chatNo;
}
