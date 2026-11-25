package com.grgbanking.wangdao.tenant;

import com.alibaba.ttl.TransmittableThreadLocal;

/**
 * 多租户上下文 Holder
 * 用于存储和获取当前租户的 ID，通常使用 ThreadLocal 来实现
 * @author GRGBanking
 */
public class TenantContextHolder {

    /**
     * 当前租户编号
     */
    private static final ThreadLocal<Long> TENANT_ID = new TransmittableThreadLocal<>();

    /**
     * 是否忽略租户
     */
    private static final ThreadLocal<Boolean> IGNORE = new TransmittableThreadLocal<>();

    /**
     * 忽略表名
     */
    private static final ThreadLocal<String[]> IGNORE_TABLES = new TransmittableThreadLocal<>();


    /**
     * 获得租户编号。如果不存在，则抛出 NullPointerException 异常
     *
     * @return 租户编号
     */
    public static Long getRequiredTenantId() {
        Long tenantId = getTenantId();
        if (tenantId == null) {
            throw new NullPointerException("TenantContextHolder 不存在租户编号");
        }
        return tenantId;
    }

    /**
     * 获得租户编号
     *
     * @return 租户编号
     */
    public static Long getTenantId() {
        return TENANT_ID.get();
    }

    public static void setTenantId(Long tenantId) {
        TENANT_ID.set(tenantId);
    }

    public static void setIgnore(Boolean ignore) {
        IGNORE.set(ignore);
    }

    /**
     * 当前是否忽略租户
     *
     * @return 是否忽略
     */
    public static boolean isIgnore() {
        return Boolean.TRUE.equals(IGNORE.get());
    }

    public static String[] getIgnoreTables() {
        return IGNORE_TABLES.get();
    }

    public static void setIgnoreTables(String[] ignoreTables) {
        if (ignoreTables != null && ignoreTables.length > 0) {
            IGNORE_TABLES.set(ignoreTables);
        }
    }

    public static void clear() {
        TENANT_ID.remove();
        IGNORE.remove();
        IGNORE_TABLES.remove();
    }

}
