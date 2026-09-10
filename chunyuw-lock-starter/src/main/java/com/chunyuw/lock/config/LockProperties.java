package com.chunyuw.lock.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

/**
 * 分布式锁配置。
 */
@ConfigurationProperties("app.lock")
public class LockProperties {
    private boolean enabled = true;
    private String address = "redis://127.0.0.1:6379";
    private String password;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 校验 Redis 地址，避免在自动配置阶段产生难以定位的连接错误。
     */
    public void validate() {
        if (address == null || address.isBlank()) throw new IllegalArgumentException("app.lock.address 不能为空");
        URI uri;
        try {
            uri = URI.create(address);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("app.lock.address 格式非法", ex);
        }
        if (!"redis".equalsIgnoreCase(uri.getScheme()) && !"rediss".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("app.lock.address 必须使用 redis 或 rediss 协议");
        }
    }
}
