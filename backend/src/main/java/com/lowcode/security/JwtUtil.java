package com.lowcode.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * JWT 工具：签发/解析双 Token。
 * - access token：短效（默认 30 分钟），每次请求携带用于认证
 * - refresh token：长效（默认 7 天），过期后用于换取新的 access token
 * payload 中存放 userId / username / roles / perms，签名防篡改。
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long accessTtlMillis;
    private final long refreshTtlMillis;

    public JwtUtil(@Value("${lowcode.jwt.secret}") String secret,
                   @Value("${lowcode.jwt.access-token-ttl-minutes}") long accessTtlMinutes,
                   @Value("${lowcode.jwt.refresh-token-ttl-days}") long refreshTtlDays) {
        // 密钥不足 32 字节时补足，避免 HS256 报错
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTtlMillis = accessTtlMinutes * 60 * 1000;
        this.refreshTtlMillis = refreshTtlDays * 24 * 60 * 60 * 1000;
    }

    public String generateAccessToken(Long userId, String username, List<String> roles, List<String> perms) {
        return generateToken(userId, username, roles, perms, accessTtlMillis);
    }

    public String generateRefreshToken(Long userId, String username) {
        return generateToken(userId, username, null, null, refreshTtlMillis);
    }

    private String generateToken(Long userId, String username, List<String> roles, List<String> perms, long ttlMillis) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + ttlMillis);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("roles", roles)
                .claim("perms", perms)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getUserId(String token) {
        return Long.valueOf(parseToken(token).getSubject());
    }

    public String getUsername(String token) {
        return parseToken(token).get("username", String.class);
    }
}