package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author futikang
 * @version 1.0
 * @date 2025-06-04
 * @description 悟道推荐问题请求
 */
@Data
@ApiModel("悟道推荐问题请求参数")
public class WDRecommendQuestionReq {

    @ApiModelProperty(value = "配置id", required = true)
    private Long configId;

    @ApiModelProperty(value = "会话id", required = true)
    @NotBlank(message = "会话id不能为空")
    private String conversationId;

    @ApiModelProperty(value = "问题", required = true)
    @NotBlank(message = "问题不能为空")
    private String question;

    @ApiModelProperty(value = "消息id", required = true)
    @NotBlank(message = "消息id不能为空")
    private String messageId;

    @ApiModelProperty(value = "用户id", required = true)
    @NotBlank(message = "用户id不能为空")
    private String userId;
}
