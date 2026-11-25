package com.grgbanking.wangdao.domain.param.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@ApiModel("悟道会话查询响应")
public class WDConversationListResp {

    @ApiModelProperty("用户id")
    @NotBlank(message = "用户id不能为空")
    private String conversationId; // 用户id

    @ApiModelProperty("会话名称")
    private String name;

    @ApiModelProperty("会话创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createTime;

    @ApiModelProperty("会话更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String updateTime;

}
