package com.tylin.ws.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * SSE配置属性
 */
@Data
@ConfigurationProperties(prefix = "app.ws.sse")
public class SseProperties {
    
    /**
     * 是否启用SSE
     */
    private boolean enabled = true;
    
    /**
     * SSE端点路径
     */
    private String endpoint = "/sse";
    
    /**
     * 连接超时时间（毫秒）
     */
    private long connectionTimeout = 300000;
    
    /**
     * 重连间隔（毫秒）
     */
    private long reconnectInterval = 1000;
    
    /**
     * 最大重连次数
     */
    private int maxReconnectAttempts = 5;
    
    /**
     * 心跳间隔（毫秒）
     */
    private long heartbeatInterval = 30000;
}

