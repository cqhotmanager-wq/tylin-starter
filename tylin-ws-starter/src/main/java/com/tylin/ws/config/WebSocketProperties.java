package com.tylin.ws.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * WebSocket配置属性
 */
@Data
@ConfigurationProperties(prefix = "app.ws.websocket")
public class WebSocketProperties {
    
    /**
     * 是否启用WebSocket
     */
    private boolean enabled = true;
    
    /**
     * WebSocket端点路径
     */
    private String endpoint = "/websocket";
    
    /**
     * 允许的源（CORS配置）
     */
    private String[] allowedOrigins = {"*"};
    
    /**
     * 最大文本消息缓冲区大小（字节）
     */
    private int maxTextMessageBufferSize = 8192;
    
    /**
     * 最大二进制消息缓冲区大小（字节）
     */
    private int maxBinaryMessageBufferSize = 8192;
    
    /**
     * 最大消息大小（字节）
     */
    private int maxMessageSize = 8192;
    
    /**
     * 连接超时时间（毫秒）
     */
    private long connectionTimeout = 300000;
    
    /**
     * 心跳间隔（毫秒）
     */
    private long heartbeatInterval = 30000;
    
    /**
     * 是否启用SockJS
     */
    private boolean enableSockJS = true;
    
    /**
     * 是否启用STOMP
     */
    private boolean enableStomp = false;
    
    /**
     * STOMP端点路径
     */
    private String stompEndpoint = "/stomp";
    
    /**
     * 应用目标前缀
     */
    private String applicationDestinationPrefix = "/app";
    
    /**
     * 用户目标前缀
     */
    private String userDestinationPrefix = "/user";
    
    /**
     * 广播目标前缀
     */
    private String broadcastDestinationPrefix = "/topic";
    
    /**
     * 是否启用简单代理
     */
    private boolean enableSimpleBroker = false;
    
    /**
     * 简单代理目标前缀
     */
    private String[] simpleBrokerDestinationPrefixes = {"/topic", "/queue"};
    
    /**
     * 是否启用用户目标
     */
    private boolean enableUserDestination = true;
    
    /**
     * 是否启用心跳
     */
    private boolean enableHeartbeat = true;
    
    /**
     * 心跳发送间隔（毫秒）
     */
    private long heartbeatSendInterval = 10000;
    
    /**
     * 心跳接收间隔（毫秒）
     */
    private long heartbeatReceiveInterval = 10000;
}
