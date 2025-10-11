package com.tylin.security.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应类
 * <p>
 * 包含访问token、刷新token和过期时间信息
 * 
 * @author reagan
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    /**
     * 访问token
     * 用于API访问认证
     */
    private String accessToken;
    
    /**
     * 刷新token
     * 用于获取新的访问token
     */
    private String refreshToken;
    
    /**
     * token类型
     * 固定为 "Bearer"
     */
    @Builder.Default
    private String tokenType = "Bearer";
    
    /**
     * 访问token过期时间（秒）
     */
    private Long expiresIn;
    
    /**
     * 刷新token过期时间（秒）
     */
    private Long refreshExpiresIn;
}
