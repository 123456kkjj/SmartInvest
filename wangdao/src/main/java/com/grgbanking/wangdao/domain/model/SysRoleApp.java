package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author ryan
 */
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role_app")
public class SysRoleApp extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    public SysRoleApp(Long roleId, Long appId, Integer appType) {
        this.roleId = roleId;
        this.appId = appId;
        this.appType = appType;
    }

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 角色主键 */
    private Long roleId;

    /** 应用主键 */
    private Long appId;

    /** 应用主键  1-悟道 2-助手 3-模型*/
    private Integer appType;

    /** 备注信息 */
    private String remark;
}
