package com.chunyuw.sso.client.config;

import com.chunyuw.http.service.HttpClientUtil;
import com.chunyuw.sso.client.ChunyuwSsoClient;
import com.chunyuw.sso.client.internal.HttpSsoClient;
import com.chunyuw.sso.client.security.SsoAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

/**
 * SSO 客户端自动配置。
 */
@AutoConfiguration
@EnableConfigurationProperties(SsoClientProperties.class)
@ConditionalOnClass(ChunyuwSsoClient.class)
public class SsoClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ChunyuwSsoClient chunyuwSsoClient(HttpClientUtil http, ObjectMapper mapper, SsoClientProperties properties) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()
                || properties.getClientId() == null || properties.getClientSecret() == null) {
            throw new IllegalStateException("com.chunyuw.sso.client.base-url、client-id、client-secret 必须配置");
        }
        return new HttpSsoClient(http, mapper, properties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "com.chunyuw.sso.client", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    public SsoAuthenticationFilter ssoAuthenticationFilter(ChunyuwSsoClient client) {
        return new SsoAuthenticationFilter(client);
    }

    @Bean
    @ConditionalOnProperty(prefix = "com.chunyuw.sso.client", name = "enabled", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<SsoAuthenticationFilter> ssoAuthenticationFilterRegistration(
            SsoAuthenticationFilter filter, SsoClientProperties properties) {
        FilterRegistrationBean<SsoAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setOrder(properties.getFilterOrder());
        registration.addUrlPatterns("/*");
        return registration;
    }
}
