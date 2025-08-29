package com.tylin.ws.config;

import com.tylin.ws.handler.WebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

/**
 * WebSocket配置类
 */
@Configuration
@EnableWebSocket
@ConditionalOnProperty(prefix = "app.ws.websocket", name = "enabled", havingValue = "true")
public class WebSocketConfig implements WebSocketConfigurer {
    
    @Autowired
    private WebSocketProperties properties;
    
    @Autowired
    private WebSocketHandler webSocketHandler;
    
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(webSocketHandler, properties.getEndpoint())
                .setAllowedOrigins(properties.getAllowedOrigins())
                .withSockJS(); // 启用SockJS支持
    }
    
    /**
     * 配置WebSocket容器
     */
    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        
        // 设置最大消息大小
        container.setMaxTextMessageBufferSize(properties.getMaxTextMessageBufferSize());
        container.setMaxBinaryMessageBufferSize(properties.getMaxBinaryMessageBufferSize());
        
        // 设置最大消息大小
        container.setMaxTextMessageBufferSize(properties.getMaxMessageSize());
        
        // 设置空闲超时时间
        container.setMaxSessionIdleTimeout(properties.getConnectionTimeout());
        
        // 设置异步发送超时时间
        container.setAsyncSendTimeout(properties.getConnectionTimeout());
        
        return container;
    }
}
