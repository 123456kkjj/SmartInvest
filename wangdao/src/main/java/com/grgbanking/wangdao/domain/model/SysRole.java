package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author MrBird
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity implements Serializable {

    private static final long serialVersionUID = -1714476694755654924L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 角色名称 */
    private String name;

    /** 角色编码 */
    private String code;

    /** 角色状态（0：启用，1：禁用） */
    private Integer status;

    /** 角色描述 */
    private String remark;

    /** 角色类型(0-内置) */
    private Integer roleType;

    /** 显示顺序*/
    private Integer roleOrder;

    /** 是否默认角色*/
    private boolean defaultFlag;

}