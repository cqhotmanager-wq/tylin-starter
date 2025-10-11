package com.tylin.security.domain.param;

import lombok.Data;

/**
 * 刷新token请求参数类
 * <p>
 * 用于接收刷新token的请求参数
 * 
 * @author reagan
 * @since 1.0.0
 */
@Data
public class RefreshTokenParam {
    
    /**
     * 刷新token
     */
    private String refreshToken;
}
