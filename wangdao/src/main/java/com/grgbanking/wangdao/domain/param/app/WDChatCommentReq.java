package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author futikang
 */
@Data
@ApiModel("悟道问答反馈请求参数")
public class WDChatCommentReq {
    /**
     * 类型（1-点赞 2-点踩）
     */
    @ApiModelProperty(value = "类型（1-点赞 2-点踩）", required = true)
    @NotNull(message = "类型不能为空")
    private Integer commentType;

    /**
     * 评分（0-5）
     */
    @ApiModelProperty(value = "评分（0-5）")
    private Integer score;

    /**
     * 标签（1-答非所问， 2没有帮助 3-不够全面 4-逻辑问题）
     */
    @ApiModelProperty(value = "标签（1-答非所问， 2没有帮助 3-不够全面 4-逻辑问题）")
    private Integer label;

    /**
     * 反馈
     */
    @ApiModelProperty(value = "反馈内容")
    private String feedback;

    @NotBlank(message = "会话id不能为空")
    @ApiModelProperty(value = "会话id", required = true)
    private String conversationId;

    /**
     * 消息id
     */
    @ApiModelProperty(value = "消息id", required = true)
    @NotBlank(message = "消息id不能为空")
    private String messageId;

    /**
     * 消息id
     */
    @ApiModelProperty(value = "配置id", required = true)
    @NotNull(message = "配置id不能为空")
    private Long configId;

}

