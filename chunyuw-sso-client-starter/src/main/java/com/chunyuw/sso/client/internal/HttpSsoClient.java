package com.chunyuw.sso.client.internal;

import com.chunyuw.common.exception.ServiceException;
import com.chunyuw.common.response.ApiResponse;
import com.chunyuw.http.service.HttpClientUtil;
import com.chunyuw.sso.client.ChunyuwSsoClient;
import com.chunyuw.sso.client.config.SsoClientProperties;
import com.chunyuw.sso.client.contract.IntrospectResponse;
import com.chunyuw.sso.client.contract.TokenResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 基于公共 HTTP Starter 的 SSO REST 客户端。
 */
public final class HttpSsoClient implements ChunyuwSsoClient {
    private static final Logger log = LoggerFactory.getLogger(HttpSsoClient.class);
    private final HttpClientUtil http;
    private final ObjectMapper mapper;
    private final SsoClientProperties properties;

    public HttpSsoClient(HttpClientUtil http, ObjectMapper mapper, SsoClientProperties properties) {
        this.http = http;
        this.mapper = mapper;
        this.properties = properties;
    }

    @Override
    public IntrospectResponse introspect(String token) {
        String body = post("/api/v1/tokens/introspect", Map.of("token", token));
        return read(body, IntrospectResponse.class);
    }

    @Override
    public void revoke(String token) {
        post("/api/v1/tokens/revoke", Map.of("token", token));
    }

    @Override
    public TokenResponse refresh(String refreshToken) {
        return read(post("/api/v1/tokens/refresh", Map.of("refresh_token", refreshToken)), TokenResponse.class);
    }

    private String post(String path, Map<String, String> body) {
        long start = System.currentTimeMillis();
        try {
            ApiResponse<String> response = http.postJson(url(path), mapper.writeValueAsString(body), Map.of(
                    "X-Client-Id", properties.getClientId(),
                    "X-Client-Secret", properties.getClientSecret()));
            if (response.getCode() == null || response.getCode() < 200 || response.getCode() >= 300) {
                throw new ServiceException("SSO 请求失败，状态码：" + response.getCode(), 401);
            }
            log.debug("SSO 请求完成，path={}, status={}, elapsedMs={}", path, response.getCode(),
                    System.currentTimeMillis() - start);
            return response.getData();
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("SSO 请求异常，path={}, elapsedMs={}", path, System.currentTimeMillis() - start);
            throw new ServiceException("SSO 服务不可用", 401);
        }
    }

    private <T> T read(String body, Class<T> type) {
        try {
            return mapper.readValue(body, type);
        } catch (Exception ex) {
            throw new ServiceException("SSO 响应格式错误", 401);
        }
    }

    private String url(String path) {
        String base = properties.getBaseUrl();
        return base.endsWith("/") ? base.substring(0, base.length() - 1) + path : base + path;
    }
}
