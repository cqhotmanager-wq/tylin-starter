package com.chunyuw.sso.service.internal;

import com.chunyuw.common.exception.ServiceException;
import com.chunyuw.common.response.ApiResponse;
import com.chunyuw.http.service.HttpClientUtil;
import com.chunyuw.sso.service.ChunyuwSsoServiceClient;
import com.chunyuw.sso.service.config.SsoServiceProperties;
import com.chunyuw.sso.service.contract.IntrospectResponse;
import com.chunyuw.sso.service.contract.TokenResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Map;
import org.springframework.data.redis.core.RedisTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 带 Redis 缓存的服务令牌客户端。
 */
public final class RedisSsoServiceClient implements ChunyuwSsoServiceClient {
    private static final Logger log = LoggerFactory.getLogger(RedisSsoServiceClient.class);
    private final HttpClientUtil http;
    private final ObjectMapper mapper;
    private final RedisTemplate<String, Object> redis;
    private final SsoServiceProperties properties;

    public RedisSsoServiceClient(HttpClientUtil http, ObjectMapper mapper,
                                 RedisTemplate<String, Object> redis, SsoServiceProperties properties) {
        this.http = http;
        this.mapper = mapper;
        this.redis = redis;
        this.properties = properties;
    }

    @Override
    public TokenResponse getServiceToken(String targetAppCode) {
        String key = "chunyuw:sso:service-token:" + properties.getClientId() + ":" +
                (targetAppCode == null ? "default" : targetAppCode);
        if (properties.isCacheEnabled()) {
            try {
                Object cached = redis.opsForValue().get(key);
                if (cached instanceof String value) {
                    TokenResponse response = mapper.readValue(value, TokenResponse.class);
                    if (response.expiresIn() > properties.getSafetyWindow()) {
                        return response;
                    }
                }
            } catch (Exception ex) {
                log.warn("SSO 服务令牌缓存读取失败，将直接请求认证中心");
            }
        }
        TokenResponse response = issue(targetAppCode);
        if (properties.isCacheEnabled() && response != null && response.accessToken() != null) {
            try {
                long ttl = Math.max(1, Math.min(response.expiresIn(), properties.getCacheTtl())
                        - properties.getSafetyWindow());
                redis.opsForValue().set(key, mapper.writeValueAsString(response), Duration.ofSeconds(ttl));
            } catch (Exception ex) {
                log.warn("SSO 服务令牌缓存写入失败");
            }
        }
        return response;
    }

    @Override
    public IntrospectResponse introspect(String token) {
        return read(post("/api/v1/tokens/introspect", Map.of("token", token)), IntrospectResponse.class);
    }

    private TokenResponse issue(String target) {
        return read(post("/api/v1/tokens/issue", Map.of(
                "grant_type", "client_credentials",
                "target_app_code", target == null ? "" : target)), TokenResponse.class);
    }

    private String post(String path, Map<String, String> body) {
        try {
            ApiResponse<String> response = http.postForm(url(path), body, Map.of(
                    "X-Client-Id", properties.getClientId(),
                    "X-Client-Secret", properties.getClientSecret()));
            if (response.getCode() == null || response.getCode() < 200 || response.getCode() >= 300) {
                throw new ServiceException("SSO 服务请求失败", 401);
            }
            return response.getData();
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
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
