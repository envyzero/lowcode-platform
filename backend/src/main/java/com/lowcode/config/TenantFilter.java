package com.lowcode.config;

import com.lowcode.common.context.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 租户过滤器：从请求头 X-Tenant-Id 读取租户ID放入 TenantContext。
 * 前端在 axios 拦截器统一携带；未传则默认租户1。
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String tenantHeader = request.getHeader("X-Tenant-Id");
        Long tenantId = 1L;
        if (tenantHeader != null && !tenantHeader.isBlank()) {
            try {
                tenantId = Long.valueOf(tenantHeader.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        TenantContext.setTenantId(tenantId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}