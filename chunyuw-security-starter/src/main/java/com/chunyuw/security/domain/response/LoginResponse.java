package com.chunyuw.security.domain.response;

/**
 * 登录响应结果。
 *
 * <p>使用 record 表达登录返回值，保持响应对象不可变且更符合 JDK 25 的数据建模习惯。</p>
 *
 * @param accessToken 访问 token
 * @param refreshToken 刷新 token
 * @param tokenType token 类型
 * @param expiresIn 访问 token 过期时间（秒）
 * @param refreshExpiresIn 刷新 token 过期时间（秒）
 * @author reagan
 * @since 1.0.0
 */
public record LoginResponse(String accessToken,
                            String refreshToken,
                            String tokenType,
                            Long expiresIn,
                            Long refreshExpiresIn) {

    public LoginResponse {
        if (tokenType == null || tokenType.isBlank()) {
            tokenType = "Bearer";
        }
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 访问 token
     */
    public String getAccessToken() {
        return accessToken;
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 刷新 token
     */
    public String getRefreshToken() {
        return refreshToken;
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return token 类型
     */
    public String getTokenType() {
        return tokenType;
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 访问 token 过期时间
     */
    public Long getExpiresIn() {
        return expiresIn;
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 刷新 token 过期时间
     */
    public Long getRefreshExpiresIn() {
        return refreshExpiresIn;
    }
}
