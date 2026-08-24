package com.lowcode.security;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 认证主体：登录用户信息，存入 SecurityContextHolder。
 */
@Data
@AllArgsConstructor
public class LoginUser implements Serializable {

    private Long userId;
    private String username;
}