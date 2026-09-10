package com.chunyuw.sso.service.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * 服务令牌内省响应。
 *
 * @param active 令牌是否有效
 * @param userId 用户标识
 * @param username 用户名
 * @param clientId 客户端标识
 * @param audience 令牌受众
 * @param authorities 权限列表
 */
public record IntrospectResponse(boolean active, Long userId, String username,
                                 @JsonProperty("client_id") String clientId,
                                 String audience, List<String> authorities) {
}
