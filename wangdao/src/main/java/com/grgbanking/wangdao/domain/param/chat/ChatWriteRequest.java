package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Description 文字写作参数
 * @Author ranyao
 * @Date 2023-12-13 9:50
 */
@Data
@ApiModel("文档写作参数")
public class ChatWriteRequest extends BaseChatRequest {

    @NotNull(message = "[文章大纲/内容]不能为空")
    @ApiModelProperty(value = "AI-文章大纲/内容", required = true)
    private Object article;

    @ApiModelProperty(value = "AI-选定文本内容")
    private String text;

    @ApiModelProperty(value = "知识库ID")
    private String kb;

    @ApiModelProperty(value = "AI--章节ID")
    private String id;

    @ApiModelProperty(value = "AI-写作任务类型")
    private String type;

    @ApiModelProperty(value = "AI-任务附加信息")
    private String add_on;

}
