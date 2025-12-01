package com.tylin.elastic.config;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Elasticsearch 配置属性
 *
 * @author reagan
 */
@Data
@Validated
@ConfigurationProperties(prefix = "app.elasticsearch")
public class ElasticsearchProperties {

    /**
     * 是否启用 Elasticsearch
     */
    private boolean enabled = true;

    /**
     * Elasticsearch 集群节点地址列表
     */
    @NotEmpty(message = "Elasticsearch 节点地址不能为空")
    private List<String> hosts;

    /**
     * 连接超时时间（毫秒）
     */
    private int connectTimeout = 5000;

    /**
     * Socket 超时时间（毫秒）
     */
    private int socketTimeout = 60000;

    /**
     * 连接池最大连接数
     */
    private int maxConnTotal = 100;

    /**
     * 每个路由的最大连接数
     */
    private int maxConnPerRoute = 100;

    /**
     * 用户名（可选）
     */
    private String username;

    /**
     * 密码（可选）
     */
    private String password;

    /**
     * 是否启用 SSL
     */
    private boolean sslEnabled = false;

    /**
     * SSL 证书路径
     */
    private String sslCertificatePath;

    /**
     * 是否启用请求日志
     */
    private boolean requestLoggingEnabled = false;

    /**
     * 是否启用响应日志
     */
    private boolean responseLoggingEnabled = false;
}
