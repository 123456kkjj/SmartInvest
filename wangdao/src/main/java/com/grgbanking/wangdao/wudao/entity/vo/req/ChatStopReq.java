package com.grgbanking.wangdao.wudao.entity.vo.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ChatListReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 15:37
 * @Version 1.0
 */

@Data
@ApiModel("会话停止请求参数")
public class ChatStopReq {

    @ApiModelProperty(value = "任务id", required = true)
    @NotBlank(message = "任务id不能为空")
    private String taskId;


    @ApiModelProperty(value = "用户id", required = true)
    @NotBlank(message = "用户id不能为空")
    private String userId; // 用户id


    @ApiModelProperty(value = "会话id", required = true)
    @NotBlank(message = "会话id不能为空")
    private String conversationId;

    @ApiModelProperty("应用id")
    private String appId;
}
