package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 聊天应用常见问题
 * @TableName app_wd_comment_info
 */
@ApiModel("悟道聊天记录反馈")
@TableName("app_wd_comment_info")
@Data
@NoArgsConstructor
public class AppWDChatComment extends BaseEntity implements Serializable {
    /**
     * id
     */
    @ApiModelProperty(value = "反馈ID")
    private Long id;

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

    /**
     * 会话id
     */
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
    @NotBlank(message = "配置id不能为空")
    private Long configId;

}

