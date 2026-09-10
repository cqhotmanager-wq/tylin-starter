package com.chunyuw.sso.service.contract;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 服务令牌响应。
 *
 * @param accessToken 访问令牌
 * @param refreshToken 刷新令牌
 * @param expiresIn 有效期秒数
 */
public record TokenResponse(@JsonProperty("access_token") String accessToken,
                            @JsonProperty("refresh_token") String refreshToken,
                            @JsonProperty("expires_in") long expiresIn) {
}
