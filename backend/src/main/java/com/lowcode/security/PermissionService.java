package com.lowcode.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collection;

/**
 * 权限校验服务（@ss.hasPermi / @ss.hasRole 表达式根对象）。
 * 解决 hasAuthority 不认通配符的问题：admin 的 perms=*:*:* 应放行所有。
 * 用法：@PreAuthorize("@ss.hasPermi('system:user:list')")
 *       @PreAuthorize("@ss.hasRole('admin')")
 */
@Component("ss")
public class PermissionService {

    private static final String ALL_PERMISSION = "*:*:*";

    private static final String ALL_ROLE = "*";

    /** 校验权限码（支持 *:*:* 通配放行） */
    public boolean hasPermi(String permission) {
        if (!StringUtils.hasText(permission)) {
            return false;
        }
        for (GrantedAuthority authority : getAuthorities()) {
            String perm = authority.getAuthority();
            if (ALL_PERMISSION.equals(perm) || perm.equalsIgnoreCase(permission)) {
                return true;
            }
        }
        return false;
    }

    /** 校验角色（ROLE_xxx，支持 * 通配放行） */
    public boolean hasRole(String role) {
        if (!StringUtils.hasText(role)) {
            return false;
        }
        String required = "ROLE_" + role;
        for (GrantedAuthority authority : getAuthorities()) {
            String auth = authority.getAuthority();
            if (ALL_ROLE.equals(auth) || auth.equalsIgnoreCase(required)) {
                return true;
            }
        }
        return false;
    }

    private Collection<? extends GrantedAuthority> getAuthorities() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return java.util.Collections.emptyList();
        }
        return auth.getAuthorities();
    }
}