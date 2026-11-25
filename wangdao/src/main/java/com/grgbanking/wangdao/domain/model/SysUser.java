package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 用户对象 sys_user
 * 
 * @author ryan
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId
    private Long id;

    /** 用户账号 */
    private String username;

    /** 密码 */
    private String password;

    /** 密码明文 */
    private String passwdPlaintext;

    /** 用户昵称 */
    private String nickName;

    /** 用户头像 */
    private String avatar;

    /** 工号 */
    private String workNum;

    /** 所属部门 */
    private String dept;

    /** 职位 */
    private String job;

    /** 办公地点 */
    private String officePlace;

    /** 用户性别 */
    private Short sex;

    /** 用户邮箱 */
    private String email;

    /** 手机号码 */
    private String phone;

    /** 用户等级 */
    private Short hierarchy;

    /** 备注 */
    private String remark;

    /** 数据来源 1-电脑 2-微信 3-门户 */
    private Integer dataSource;

    /** 数据标识 微信id或门户标识 */
    private String dataIdentify;

    /** 租户ID */
    private Long tenantId;
}
