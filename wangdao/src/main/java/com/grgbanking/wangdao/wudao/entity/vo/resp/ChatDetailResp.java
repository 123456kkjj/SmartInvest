package com.grgbanking.wangdao.wudao.entity.vo.resp;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.grgbanking.wangdao.wudao.entity.dto.ArticleInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ChatListReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 15:37
 * @Version 1.0
 */

@Data
@ApiModel("会话详情请求参数")
public class ChatDetailResp {


    @ApiModelProperty("提问内容")
    private String question;

    @ApiModelProperty("回答内容")
    private String answer;

    @ApiModelProperty("消息id")
    private String messageId;

    @ApiModelProperty("会话创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty("会话更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    private List<ArticleInfoDto> articleList;

    @ApiModelProperty(value = "会话id", required = true)
    private String conversationId;

    @ApiModelProperty(value = "类型（1-点赞 2-点踩）")
    private Integer commentType;

    /**
     * 深度思考内容
     */
    @ApiModelProperty(value = "深度思考内容")
    private String reasoningContent;
}
