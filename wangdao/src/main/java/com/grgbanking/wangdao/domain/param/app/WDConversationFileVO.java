package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("悟道会话文件信息")
public class WDConversationFileVO {

    @ApiModelProperty("文件ID")
    private Long file_id;

    @ApiModelProperty("文件名")
    private String file_name;

    @ApiModelProperty("文件地址")
    private String file_url;

    @ApiModelProperty("处理状态")
    private Integer handle_status;

    @ApiModelProperty("处理消息")
    private String handle_message;

    @ApiModelProperty("文件大小")
    private Long size;
}
