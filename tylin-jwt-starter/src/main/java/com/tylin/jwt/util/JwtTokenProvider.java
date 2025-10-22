package com.tylin.jwt.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.*;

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
                .setSubject(username)
                .claim("authorities", authorities)
                .claim("type", "access")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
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
                .setSubject(username)
                .claim("type", "refresh")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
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
     * @return 过期时间（毫秒）
     */
    public long getExpirationTime(String token) {
        return parseClaims(token).getExpiration().getTime();
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);
            Date tokenIssuedAt = claims.getIssuedAt();
            return System.currentTimeMillis() - tokenIssuedAt.getTime() <= expiration;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
