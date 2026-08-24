package com.lowcode.security;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * JwtUtil 单元测试：验证 token 签发/解析往返一致性。
 */
class JwtUtilTest {

    private static final String SECRET = "test-secret-key-for-unit-test-0123456789abcdef";
    private static final long ACCESS_TTL_MIN = 30;
    private static final long REFRESH_TTL_DAYS = 7;

    private final JwtUtil jwtUtil = new JwtUtil(SECRET, ACCESS_TTL_MIN, REFRESH_TTL_DAYS);

    @Test
    void accessTokenRoundTrip() {
        String token = jwtUtil.generateAccessToken(10L, "dev1", List.of("common"), List.of("system:user:list"));
        assertEquals(10L, jwtUtil.getUserId(token));
        assertEquals("dev1", jwtUtil.getUsername(token));
    }

    @Test
    void refreshTokenRoundTrip() {
        String token = jwtUtil.generateRefreshToken(11L, "dev2");
        assertEquals(11L, jwtUtil.getUserId(token));
    }
}