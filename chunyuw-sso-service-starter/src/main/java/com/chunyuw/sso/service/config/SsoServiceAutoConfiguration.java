package com.chunyuw.sso.service.config;

import com.chunyuw.http.service.HttpClientUtil;
import com.chunyuw.sso.service.ChunyuwSsoServiceClient;
import com.chunyuw.sso.service.internal.RedisSsoServiceClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * SSO 服务调用自动配置。
 */
@AutoConfiguration
@EnableConfigurationProperties(SsoServiceProperties.class)
@ConditionalOnClass({ChunyuwSsoServiceClient.class, RedisTemplate.class})
@ConditionalOnProperty(prefix = "com.chunyuw.sso.service", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SsoServiceAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ChunyuwSsoServiceClient chunyuwSsoServiceClient(
            HttpClientUtil http, ObjectMapper mapper, RedisTemplate<String, Object> redis,
            SsoServiceProperties properties) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()
                || properties.getClientId() == null || properties.getClientSecret() == null) {
            throw new IllegalStateException("com.chunyuw.sso.service.base-url、client-id、client-secret 必须配置");
        }
        return new RedisSsoServiceClient(http, mapper, redis, properties);
    }
}
