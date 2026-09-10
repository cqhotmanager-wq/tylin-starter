package com.chunyuw.sso.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * SSO 服务调用配置属性。
 */
@ConfigurationProperties(prefix = "com.chunyuw.sso.service")
public class SsoServiceProperties {
    private boolean enabled = true;
    private String baseUrl;
    private String clientId;
    private String clientSecret;
    private boolean cacheEnabled = true;
    private long cacheTtl = 3600;
    private long safetyWindow = 30;
    private int connectTimeout = 3000;
    private int readTimeout = 10000;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public String getClientSecret() { return clientSecret; }
    public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
    public boolean isCacheEnabled() { return cacheEnabled; }
    public void setCacheEnabled(boolean cacheEnabled) { this.cacheEnabled = cacheEnabled; }
    public long getCacheTtl() { return cacheTtl; }
    public void setCacheTtl(long cacheTtl) { this.cacheTtl = cacheTtl; }
    public long getSafetyWindow() { return safetyWindow; }
    public void setSafetyWindow(long safetyWindow) { this.safetyWindow = safetyWindow; }
    public int getConnectTimeout() { return connectTimeout; }
    public void setConnectTimeout(int connectTimeout) { this.connectTimeout = connectTimeout; }
    public int getReadTimeout() { return readTimeout; }
    public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }
}
