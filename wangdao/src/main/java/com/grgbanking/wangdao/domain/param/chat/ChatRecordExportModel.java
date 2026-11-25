package com.grgbanking.wangdao.domain.param.chat;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Description 问答反馈内容
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("问答记录导出内容")
public class ChatRecordExportModel {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("用户")
    private String username;

    @ApiModelProperty("用户昵称")
    private String userNickName;

    @ApiModelProperty("用户手机号")
    private String userPhone;

    @ApiModelProperty("应用名称")
    private String modelName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("流水号")
    private String chatNo;

    @ApiModelProperty("问题")
    private String question;

    @JsonIgnore
    @ApiModelProperty("答案")
    private String answerJson;

    @ApiModelProperty("答案对象")
    private JSONObject answer;

    @ApiModelProperty("反馈结果")
    private Boolean feedbackResult;

    @JsonIgnore
    @ApiModelProperty("反馈内容")
    private String feedbackJson;

    @ApiModelProperty("反馈内容对象")
    private ChatFeedbackContentRequest feedbackContent;
}
