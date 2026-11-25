package com.grgbanking.wangdao.domain.param.model;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@ApiModel("问答记录分页查询入参模型")
public class PageQueryChatRecord extends PageQueryModel implements Serializable {

    @ApiModelProperty("类型-0助手 1模型")
    private Integer type;

    @ApiModelProperty("模型名称")
    private String modelName;

    @ApiModelProperty("用户登录名")
    private String userLoginName;

    @ApiModelProperty("用户昵称")
    private String userNickName;

    @ApiModelProperty("用户手机号")
    private String userPhone;

    @ApiModelProperty("流水号")
    private String chatNo;

    @ApiModelProperty("问题")
    private String question;

    @ApiModelProperty("反馈结果")
    private Boolean feedbackResult;

    @ApiModelProperty("是否第一个问题")
    private Boolean first;

}
