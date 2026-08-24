package com.lowcode.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT 认证过滤器。
 * 关键点：必须在 SecurityConfig 里 addFilterBefore(UsernamePasswordAuthenticationFilter.class)
 * 挂进安全过滤链，保证授权决策之前 SecurityContext 已被填充。
 * 不能是 @Component（否则会作为普通 servlet 过滤器排在 securityFilterChain 之后，认证永不生效）。
 * 从 token 中取出 roles/perms 构建 authorities，供 @PreAuthorize 使用。
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Claims claims = jwtUtil.parseToken(token);
                Long userId = Long.valueOf(claims.getSubject());
                String username = claims.get("username", String.class);

                List<GrantedAuthority> authorities = new ArrayList<>();
                // 角色：ROLE_xxx
                Object roles = claims.get("roles");
                if (roles instanceof List<?> roleList) {
                    for (Object role : roleList) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                    }
                }
                // 权限码：直接作为 authority（@PreAuthorize("hasAuthority('system:user:list')")）
                Object perms = claims.get("perms");
                if (perms instanceof List<?> permList) {
                    for (Object perm : permList) {
                        authorities.add(new SimpleGrantedAuthority(String.valueOf(perm)));
                    }
                }

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        new LoginUser(userId, username),
                        null,
                        authorities
                );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                // token 无效：不设置认证，继续走过滤链，由授权决策返回 401
            }
        }
        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}