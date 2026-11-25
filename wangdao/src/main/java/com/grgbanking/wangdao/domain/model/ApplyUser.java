package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.util.StringUtils;

import java.io.Serializable;

/**
 * 申请用户
 *
 * @TableName apply_user
 */
@Data
@TableName(value = "apply_user")
@Accessors(chain = true)
@ApiModel("申请用户")
public class ApplyUser extends BaseEntity implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 账号,如果没传,则填充手机号
     */
    @ApiModelProperty("账号,如果没传,则填充手机号")
    private String account;

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String username;

    /**
     * 企业
     */
    @ApiModelProperty("企业")
    private String company;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String phone;

    /**
     * 职位
     */
    @ApiModelProperty("主键")
    private String job;

    /**
     * 超级管理员 100：超级管理员 1普通用户
     */
    @ApiModelProperty("超级管理员 100：超级管理员 1普通用户")
    private int hierarchy;

    /**
     * 申请助手
     */
    @ApiModelProperty("申请助手")
    private String applyAssistant;

    /**
     * 申请理由
     */
    @ApiModelProperty("申请理由")
    private String applyReason;

    /**
     * 微信标识(微信id)
     */
    @ApiModelProperty("微信标识(微信id)")
    private String openId;

    /**
     * 审核状态 0：待审核   1：审核通过 2：审核不通过
     */
    @ApiModelProperty("审核状态 0：待审核   1：审核通过 2：审核不通过")
    private int auditStatus;

    /**
     * 申请环境：1为开发版；2为体验版；3为正式版;
     */
    @ApiModelProperty(value = "申请环境：1为开发版；2为体验版；3为正式版;")
    private Integer applyEnv;

    /**
     * 是否通知 false-不通知，true-允许通知
     */
    @ApiModelProperty(value = "是否通知 false-不通知，true-允许通知")
    private Boolean noticeFlag;

    /**
     * 通知结果
     */
    @ApiModelProperty(value = "通知结果")
    private String noticeResult;

    /**
     * 是否有效 0:有效,其它为无效
     */
    @ApiModelProperty("是否有效 0:有效,其它为无效")
    private int enabled;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    public void setAccount(String account) {
        if (!StringUtils.hasLength(account)) {
            account = this.phone;
        }
        this.account = account;
    }

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


}