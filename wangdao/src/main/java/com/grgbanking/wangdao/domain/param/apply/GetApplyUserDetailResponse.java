package com.grgbanking.wangdao.domain.param.apply;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 11:50
 * @since
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "GetApplyUserDetailResponse", description = "字典详情查询结果")
public class GetApplyUserDetailResponse {

    /**
     * id
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 账号,如果没传,则填充手机号
     */
    @ApiModelProperty(value = "账号,如果没传,则填充手机号")
    private String account;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String username;

    /**
     * 企业
     */
    @ApiModelProperty(value = "企业")
    private String company;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    private String phone;

    /**
     * 职位
     */
    @ApiModelProperty(value = "用户名", required = true)
    private String job;

    /**
     * 超级管理员 100：超级管理员 1普通用户
     */
    @ApiModelProperty(value = "超级管理员 100：超级管理员 1普通用户")
    private Byte hierarchy;

    /**
     * 申请助手
     */
    @ApiModelProperty(value = "申请助手")
    private String applyAssistant;

    /**
     * 申请理由
     */
    @ApiModelProperty(value = "申请理由")
    private String applyReason;

    /**
     * 审核状态 0：待审核 1：审核通过 2：审核不通过
     */
    @ApiModelProperty(value = "审核状态 0：待审核 1：审核通过 2：审核不通过")
    private Byte auditStatus;

    /**
     * 是否删除 0否 1删除
     */
    @ApiModelProperty(value = "是否删除 0否 1删除")
    private Boolean deleted;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

}