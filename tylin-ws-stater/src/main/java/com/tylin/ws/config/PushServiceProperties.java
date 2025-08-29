package com.tylin.ws.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 推送服务配置属性
 */
@Data
@ConfigurationProperties(prefix = "app.ws")
public class PushServiceProperties {
    
    /**
     * 是否启用推送服务
     */
    private boolean enabled = true;
    
    /**
     * WebSocket配置
     */
    private WebSocketProperties websocket = new WebSocketProperties();
    
    /**
     * SSE配置
     */
    private SseProperties sse = new SseProperties();
    
    /**
     * 消息队列配置
     */
    private MessageQueueProperties messageQueue = new MessageQueueProperties();
    
    /**
     * 消息队列配置
     */
    @Data
    public static class MessageQueueProperties {
        
        /**
         * 是否启用消息队列
         */
        private boolean enabled = false;
        
        /**
         * 消息队列类型：memory, redis, rabbitmq, kafka
         */
        private String type = "memory";
        
        /**
         * 消息队列名称
         */
        private String queueName = "push-message-queue";
        
        /**
         * 消息过期时间（秒）
         */
        private long messageExpireTime = 3600;
    }
}

