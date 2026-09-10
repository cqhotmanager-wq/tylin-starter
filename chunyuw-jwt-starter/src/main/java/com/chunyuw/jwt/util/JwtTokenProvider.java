package com.chunyuw.jwt.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

public class JwtTokenProvider {
    private final SecretKey key;
    private final long expiration;
    private final long refreshExpiration;

    public JwtTokenProvider(String secret, long expirationSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expiration = expirationSeconds * 1000; // 转换为毫秒
        this.refreshExpiration = expirationSeconds * 7 * 24 * 1000; // 默认7天
    }

    public JwtTokenProvider(String secret, long expirationSeconds, long refreshExpirationSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expiration = expirationSeconds * 1000; // 转换为毫秒
        this.refreshExpiration = refreshExpirationSeconds * 1000; // 转换为毫秒
    }

    public String generateToken(String username, List<String> authorities) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(username)
                .claim("authorities", authorities)
                .claim("type", "access")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * 生成刷新token
     *
     * @param username 用户名
     * @return 刷新token
     */
    public String generateRefreshToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshExpiration);

        return Jwts.builder()
                .subject(username)
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String getUsername(String token) {
        return parseClaims(token).getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> getAuthorities(String token) {
        return (List<String>) parseClaims(token).get("authorities");
    }

    /**
     * 获取角色列表（兼容性方法）
     *
     * @deprecated 使用 getAuthorities() 替代
     */
    @Deprecated
    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        return (List<String>) parseClaims(token).get("authorities");
    }

    /**
     * 获取token类型
     *
     * @param token JWT token
     * @return token类型 (access 或 refresh)
     */
    public String getTokenType(String token) {
        return (String) parseClaims(token).get("type");
    }

    /**
     * 检查是否为刷新token
     *
     * @param token JWT token
     * @return 是否为刷新token
     */
    public boolean isRefreshToken(String token) {
        try {
            return "refresh".equals(getTokenType(token));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取token过期时间
     *
     * @param token JWT token
     * @return 过期时间（毫秒），如果token没有过期时间则返回0
     */
    public long getExpirationTime(String token) {
        Claims claims = parseClaims(token);
        Date expiration = claims.getExpiration();
        return expiration != null ? expiration.getTime() : 0L;
    }

    /**
     * 验证token是否有效
     * <p>
     * 验证token的签名、过期时间等
     * JJWT 0.12.x 会自动验证过期时间，如果过期会抛出异常
     *
     * @param token JWT token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            // parseClaims 会自动验证签名和过期时间
            // 如果token无效或过期，会抛出异常
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
