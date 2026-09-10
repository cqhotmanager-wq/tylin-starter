package com.chunyuw.sso.client.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * SSO 客户端配置属性。
 */
@ConfigurationProperties(prefix = "com.chunyuw.sso.client")
public class SsoClientProperties {
    private boolean enabled = true;
    private String baseUrl;
    private String clientId;
    private String clientSecret;
    private int connectTimeout = 3000;
    private int readTimeout = 10000;
    private int filterOrder = -100;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public String getClientSecret() { return clientSecret; }
    public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
    public int getConnectTimeout() { return connectTimeout; }
    public void setConnectTimeout(int connectTimeout) { this.connectTimeout = connectTimeout; }
    public int getReadTimeout() { return readTimeout; }
    public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }
    public int getFilterOrder() { return filterOrder; }
    public void setFilterOrder(int filterOrder) { this.filterOrder = filterOrder; }
}
