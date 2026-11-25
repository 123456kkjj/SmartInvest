package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("会话消息发送请求参数")
public class WDConversationChatReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotNull(message = "配置ID不能为空")
    private Long configId;

    @ApiModelProperty(value = "会话ID")
    private String conversationId;

    @ApiModelProperty(value = "提问内容", required = true)
    @NotBlank(message = "提问内容不能为空")
    private String query;

    @ApiModelProperty(value = "开始节点中包含的自定义输入变量等")
    private Object inputs;

    @ApiModelProperty(value = "文件列表")
    private List<WDConversationChatFile> files;

    @ApiModelProperty(value = "输出模式。streaming流式模式，blocking阻塞模式，默认streaming流式模式")
    private String responseMode;
}
