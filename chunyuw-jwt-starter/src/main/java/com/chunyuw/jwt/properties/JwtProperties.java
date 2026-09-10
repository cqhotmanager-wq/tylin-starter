package com.chunyuw.jwt.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    /**
     * 是否启用 JWT 模块
     */
    private boolean enabled = true;

    /**
     * 秘钥
     */
    private String secret = "defaultSecretKey";

    /**
     * 过期时间（秒）
     */
    private long expiration = 3600;

    /**
     * 刷新token过期时间（秒）
     */
    private long refreshExpiration = 604800; // 7天

}
