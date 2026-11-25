package com.grgbanking.wangdao.wudao.entity.vo.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName CommenAddReq
 * @Description 添加评论请求参数
 * @Author xiaoma
 * @Date 2025/5/19 9:46
 * @Version 1.0
 */

@Data
@ApiModel("添加评论请求参数")
public class CommentAddReq {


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
    @ApiModelProperty(value = "反馈")
    private String feedback;

    /**
     * 消息id
     */
    @ApiModelProperty(value = "消息id", required = true)
    @NotBlank(message = "消息id不能为空")
    private String messageId;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", required = true)
    @NotBlank(message = "用户id不能为空")
    private String userId;

}
