package com.chunyuw.http.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * HTTP客户端配置属性类
 * 用于配置HTTP客户端的各种参数，如超时时间、连接池大小、SSL设置等
 * 通过@ConfigurationProperties注解绑定配置文件中的app.http前缀配置
 *
 * @author reagan
 */
@ConfigurationProperties(prefix = "app.http")
@Data
public class HttpClientProperties {
    /**
     * 连接超时时间(ms)
     * 建立TCP连接的最大等待时间，默认5秒
     */
    private int connectTimeout = 5000;

    /**
     * 读取超时时间(ms)
     * 从服务器读取数据的最大等待时间，默认10秒
     */
    private int readTimeout = 10000;

    /**
     * 从连接池获取连接超时时间(ms)
     * 从连接池获取连接的最大等待时间，默认2秒
     */
    private int connectionRequestTimeout = 2000;

    /**
     * 连接池最大连接数
     * 连接池中允许的最大连接数，默认200
     */
    private int maxTotal = 200;

    /**
     * 每个路由并发数
     * 每个路由（主机+端口）允许的最大并发连接数，默认50
     */
    private int maxPerRoute = 50;

    /**
     * 是否信任所有 SSL 证书（仅在内网或测试环境启用）
     * 设置为true时会跳过SSL证书验证，生产环境请保持false
     */
    private boolean trustAllSsl = false;
}


