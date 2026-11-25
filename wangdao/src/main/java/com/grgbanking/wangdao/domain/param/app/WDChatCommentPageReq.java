package com.grgbanking.wangdao.domain.param.app;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author futikang
 */
@Data
@ApiModel("悟道问答反馈分页请求参数")
public class WDChatCommentPageReq extends PageQueryModel {

    /**
     * 类型（1-点赞 2-点踩）
     */
    @ApiModelProperty(value = "类型（1-点赞 2-点踩）")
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
     * 消息id
     */
    @ApiModelProperty(value = "配置id")
    private Long configId;

}

