package com.grgbanking.wangdao.domain.param.apply;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 11:48
 * @since
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "CreateApplyUserRequest", description = "申请用户创建入参")
public class CreateApplyUserRequest {

    /**
     * 账号,如果没传,则填充手机号
     */
    @NotBlank(message = "账号不能为空")
    @ApiModelProperty(value = "账号")
    private String account;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名", required = true)
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 企业
     */
    @ApiModelProperty(value = "企业", required = true)
    @NotBlank(message = "企业不能为空")
    private String company;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号", required = true)
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 职位
     */
    @ApiModelProperty(value = "职位", required = true)
    @NotBlank(message = "职位不能为空")
    private String job;

    /**
     * 申请助手
     */
    @ApiModelProperty(value = "申请助手", required = true)
    @NotBlank(message = "申请助手不能为空")
    private String applyAssistant;

    /**
     * 申请理由
     */
    @ApiModelProperty(value = "申请理由")
    private String applyReason;

    /**
     * 微信id
     */
    @ApiModelProperty(value = "微信id", required = true)
    @NotBlank(message = "微信id不能为空")
    private String openId;

    @ApiModelProperty(value = "申请环境：1为开发版；2为体验版；3为正式版;")
    private Integer applyEnv;

    @ApiModelProperty(value = "是否通知 false-不通知，true-允许通知")
    private Boolean noticeFlag;
}