package com.grgbanking.wangdao.base.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author hsheng
 * @description: 实现多租户实体类需要继承此类
 * @date 2025/2/10 13:40
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class TenantBaseEntity extends BaseEntity {

    /**
     * 多租户编号
     */
    private Long tenantId;
}
