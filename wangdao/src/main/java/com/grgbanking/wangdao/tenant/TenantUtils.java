package com.grgbanking.wangdao.tenant;

import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Map;
import java.util.concurrent.Callable;


/**
 * 多租户 Util
 *
 * @author GRGBanking
 */
public final class TenantUtils {

    public static final String HEADER_TENANT_ID = "tenant-id";

    public static final int TENANT_CONTEXT_FILTER = - 104; // 需要保证在 ApiAccessLogFilter 前面

    private TenantUtils() {}

    /**
     * 使用指定租户，执行对应的逻辑
     *
     * 注意，如果当前是忽略租户的情况下，会被强制设置成不忽略租户
     * 当然，执行完成后，还是会恢复回去
     *
     * @param tenantId 租户编号
     * @param runnable 逻辑
     */
    public static void execute(Long tenantId, Runnable runnable) {
        Long oldTenantId = TenantContextHolder.getTenantId();
        Boolean oldIgnore = TenantContextHolder.isIgnore();
        try {
            TenantContextHolder.setTenantId(tenantId);
            TenantContextHolder.setIgnore(false);
            // 执行逻辑
            runnable.run();
        } finally {
            TenantContextHolder.setTenantId(oldTenantId);
            TenantContextHolder.setIgnore(oldIgnore);
        }
    }

    /**
     * 使用指定租户，执行对应的逻辑
     *
     * 注意，如果当前是忽略租户的情况下，会被强制设置成不忽略租户
     * 当然，执行完成后，还是会恢复回去
     *
     * @param tenantId 租户编号
     * @param callable 逻辑
     */
    public static <V> V execute(Long tenantId, Callable<V> callable) {
        Long oldTenantId = TenantContextHolder.getTenantId();
        Boolean oldIgnore = TenantContextHolder.isIgnore();
        try {
            TenantContextHolder.setTenantId(tenantId);
            TenantContextHolder.setIgnore(false);
            // 执行逻辑
            return callable.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TenantContextHolder.setTenantId(oldTenantId);
            TenantContextHolder.setIgnore(oldIgnore);
        }
    }

    /**
     * 使用指定租户，执行对应的逻辑，执行完并清除
     *
     * @param tenantId 租户编号
     * @param runnable 逻辑
     */
    public static void executeClear(Long tenantId, Runnable runnable) {
        try {
            TenantContextHolder.setTenantId(tenantId);
            TenantContextHolder.setIgnore(false);
            // 执行逻辑
            runnable.run();
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 使用指定租户，执行对应的逻辑，执行完并清除
     *
     * @param tenantId 租户编号
     * @param ignoreTables 忽略表名，用在多表关联，有些表不需要指定租户
     * @param runnable 逻辑
     */
    public static void executeClear(Long tenantId, String[] ignoreTables, Runnable runnable) {
        try {
            TenantContextHolder.setTenantId(tenantId);
            TenantContextHolder.setIgnore(false);
            TenantContextHolder.setIgnoreTables(ignoreTables);
            // 执行逻辑
            runnable.run();
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 使用指定租户，执行对应的逻辑，执行完并清除
     *
     * @param tenantId 租户编号
     * @param ignoreEntities 忽略实体类，用在多表关联，有些表不需要指定租户
     * @param runnable 逻辑
     */
    public static void executeClear(Long tenantId, Class<?>[] ignoreEntities, Runnable runnable) {
        String[] ignoreTables = getIgnoreTables(ignoreEntities);
        executeClear(tenantId, ignoreTables, runnable);
    }


    /**
     * 忽略租户，执行对应的逻辑
     *
     * @param runnable 逻辑
     */
    public static void executeIgnore(Runnable runnable) {
        Boolean oldIgnore = TenantContextHolder.isIgnore();
        try {
            TenantContextHolder.setIgnore(true);
            // 执行逻辑
            runnable.run();
        } finally {
            TenantContextHolder.setIgnore(oldIgnore);
        }
    }

    /**
     * 忽略租户，执行对应的逻辑
     *
     * @param callable 逻辑
     */
    public static <V> V executeIgnore(Callable<V> callable) {
        Boolean oldIgnore = TenantContextHolder.isIgnore();
        try {
            TenantContextHolder.setIgnore(true);
            // 执行逻辑
            return callable.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TenantContextHolder.setIgnore(oldIgnore);
        }
    }

    /**
     * 将多租户编号，添加到 header 中
     *
     * @param headers HTTP 请求 headers
     * @param tenantId 租户编号
     */
    public static void addTenantHeader(Map<String, String> headers, Long tenantId) {
        if (tenantId != null) {
            headers.put(HEADER_TENANT_ID, tenantId.toString());
        }
    }

    /**
     * 获取实体类TableName注解名称
     * @param ignoreEntities
     * @return
     */
    private static String[] getIgnoreTables(Class<?>[] ignoreEntities) {
        String[] ignoreTables = null;
        if (ignoreEntities != null && ignoreEntities.length > 0) {
            ignoreTables = new String[ignoreEntities.length];
            for (int i = 0; i < ignoreEntities.length; i++) {
                // 获取指定注解类型的注解
                TableName annotation = ignoreEntities[i].getAnnotation(TableName.class);
                ignoreTables[i] = annotation.value();
            }
        }
        return ignoreTables;
    }
}
