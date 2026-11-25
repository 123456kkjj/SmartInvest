package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description 问答反馈内容
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("问答反馈内容")
public class ChatFeedbackContentRequest {

    @ApiModelProperty("答案检索准确度评分")
    private Integer answerScore;

    @ApiModelProperty("文件检索准确度评分")
    private List<ChatFeedbackFileScore> fileScore;

    @ApiModelProperty("更优答案")
    private String answerBetter;

    @ApiModelProperty("是否修改答案")
    private Boolean answerEditFlag;
}
