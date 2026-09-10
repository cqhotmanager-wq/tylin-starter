package com.chunyuw.security.domain.param;

import lombok.Data;

/**
 * 用户登录参数类
 * <p>
 * 用于接收JSON格式的登录请求参数
 * 配合JsonLoginAuthenticationFilter使用，解析登录请求体
 *
 * <p>请求示例：
 * <pre>
 * {
 *   "username": "admin",
 *   "password": "admin123"
 * }
 * </pre>
 *
 * @author reagan
 * @see com.chunyuw.security.filters.JsonLoginAuthenticationFilter
 * @since 1.0.0
 */
@Data
public class UserLoginParam {
    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;
}