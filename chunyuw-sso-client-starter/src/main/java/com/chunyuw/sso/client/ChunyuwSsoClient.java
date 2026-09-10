package com.chunyuw.sso.client;

import com.chunyuw.sso.client.contract.IntrospectResponse;
import com.chunyuw.sso.client.contract.TokenResponse;

/**
 * 用户令牌 SSO 客户端统一接口。
 */
public interface ChunyuwSsoClient {

    /**
     * 内省访问令牌或刷新令牌。
     *
     * @param token 待内省令牌
     * @return 内省结果
     */
    IntrospectResponse introspect(String token);

    /**
     * 撤销令牌。
     *
     * @param token 待撤销令牌
     */
    void revoke(String token);

    /**
     * 刷新访问令牌。
     *
     * @param refreshToken 刷新令牌
     * @return 新令牌
     */
    TokenResponse refresh(String refreshToken);
}
