package com.lowcode.security;

import com.lowcode.common.exception.BizException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具：从 SecurityContext 取用户信息。
 */
public class SecurityUtils {

    public static Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser)) {
            throw new BizException(401, "未登录");
        }
        return ((LoginUser) auth.getPrincipal()).getUserId();
    }

    public static String getUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser)) {
            throw new BizException(401, "未登录");
        }
        return ((LoginUser) auth.getPrincipal()).getUsername();
    }
}