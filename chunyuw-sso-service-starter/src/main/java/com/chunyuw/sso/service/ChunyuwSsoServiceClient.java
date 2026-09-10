package com.chunyuw.sso.service;

import com.chunyuw.sso.service.contract.IntrospectResponse;
import com.chunyuw.sso.service.contract.TokenResponse;

/**
 * 微服务间 SSO 客户端统一接口。
 */
public interface ChunyuwSsoServiceClient {

    /**
     * 获取目标应用服务令牌。
     *
     * @param targetAppCode 目标应用编码
     * @return 服务令牌
     */
    TokenResponse getServiceToken(String targetAppCode);

    /**
     * 内省服务令牌。
     *
     * @param token 待内省令牌
     * @return 内省结果
     */
    IntrospectResponse introspect(String token);
}
