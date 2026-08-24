package com.lowcode.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PermissionService 单元测试：验证通配符权限放行、角色校验。
 * 无需 Spring 上下文，直接构造 SecurityContext。
 */
class PermissionServiceTest {

    private final PermissionService permissionService = new PermissionService();

    private void loginAsAdmin() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                new LoginUser(1L, "admin"),
                null,
                List.of(
                        new SimpleGrantedAuthority("ROLE_admin"),
                        new SimpleGrantedAuthority("*:*:*")
                )
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private void loginAsCommon() {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                new LoginUser(2L, "zhangsan"),
                null,
                List.of(
                        new SimpleGrantedAuthority("ROLE_common"),
                        new SimpleGrantedAuthority("system:user:list")
                )
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void adminWildcardPermsPassesAll() {
        loginAsAdmin();
        assertTrue(permissionService.hasPermi("system:user:list"));
        assertTrue(permissionService.hasPermi("monitor:operlog:remove"));
        assertTrue(permissionService.hasRole("admin"));
    }

    @Test
    void commonUserOnlyHasBoundPerm() {
        loginAsCommon();
        assertTrue(permissionService.hasPermi("system:user:list"));
        assertFalse(permissionService.hasPermi("system:role:list"));
        assertFalse(permissionService.hasRole("admin"));
        assertTrue(permissionService.hasRole("common"));
    }

    @Test
    void blankPermissionReturnsFalse() {
        loginAsCommon();
        assertFalse(permissionService.hasPermi(""));
        assertFalse(permissionService.hasPermi(null));
    }
}