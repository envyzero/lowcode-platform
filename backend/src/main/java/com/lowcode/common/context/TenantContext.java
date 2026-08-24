package com.lowcode.common.context;

/**
 * 租户上下文：用 ThreadLocal 保存当前请求的租户ID。
 * 由 TenantFilter（或 JWT 过滤器）在请求进入时设置，请求结束清理。
 * 配合 MyBatis-Plus TenantLineInnerInterceptor 自动为查询/插入拼接租户条件。
 */
public final class TenantContext {

    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(Long tenantId) {
        HOLDER.set(tenantId);
    }

    public static Long getTenantId() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}