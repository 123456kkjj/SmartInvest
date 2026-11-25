package com.grgbanking.wangdao.domain.param.chat;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@ApiModel("问答历史记录查询结果")
@Data
public class ChatRecordQueryResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("应用名称")
    private String modelName;

    @ApiModelProperty("用户登录名")
    private String userLoginName;

    @ApiModelProperty("用户昵称")
    private String userNickName;

    @ApiModelProperty("用户手机号")
    private String userPhone;

    @ApiModelProperty("问答流水号")
    private String chatNo;

    @ApiModelProperty("问题")
    private String question;

    @ApiModelProperty("回答")
    private String answer;

    @ApiModelProperty("是否第一个问题")
    private Boolean first;

    @ApiModelProperty("是否展示，1是，0否")
    private Boolean show;

    @ApiModelProperty("回答次数，默认1")
    private Long answerCount;

    @ApiModelProperty("反馈结果")
    private Boolean feedbackResult;

    @JsonIgnore
    @ApiModelProperty("反馈内容")
    private String feedbackJson;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    LocalDateTime createTime;

}
