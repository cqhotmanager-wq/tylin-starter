package com.tylin.ws.config;

import com.tylin.ws.handler.WebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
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
        var handlerRegistration = registry.addHandler(webSocketHandler, properties.getEndpoint())
                .setAllowedOrigins(properties.getAllowedOrigins());
        
        // 根据配置决定是否启用SockJS
        if (properties.isEnableSockJS()) {
            handlerRegistration.withSockJS();
        }
    }
    
    /**
     * 配置WebSocket容器
     */
    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        
        // 设置最大文本消息缓冲区大小
        container.setMaxTextMessageBufferSize(properties.getMaxTextMessageBufferSize());
        
        // 设置最大二进制消息缓冲区大小
        container.setMaxBinaryMessageBufferSize(properties.getMaxBinaryMessageBufferSize());
        
        // 设置空闲超时时间
        container.setMaxSessionIdleTimeout(properties.getConnectionTimeout());
        
        // 设置异步发送超时时间
        container.setAsyncSendTimeout(properties.getConnectionTimeout());
        
        return container;
    }
    
    /**
     * STOMP配置类（当启用STOMP时）
     */
    @Configuration
    @EnableWebSocketMessageBroker
    @ConditionalOnProperty(prefix = "app.ws.websocket", name = "enableStomp", havingValue = "true")
    public static class StompConfig implements WebSocketMessageBrokerConfigurer {
        
        @Autowired
        private WebSocketProperties properties;
        
        @Override
        public void registerStompEndpoints(StompEndpointRegistry registry) {
            var endpointRegistration = registry.addEndpoint(properties.getStompEndpoint())
                    .setAllowedOrigins(properties.getAllowedOrigins());
            
            // 根据配置决定是否启用SockJS
            if (properties.isEnableSockJS()) {
                endpointRegistration.withSockJS();
            }
        }
        
        @Override
        public void configureMessageBroker(MessageBrokerRegistry registry) {
            // 配置应用目标前缀
            registry.setApplicationDestinationPrefixes(properties.getApplicationDestinationPrefix());
            
            // 配置用户目标前缀
            if (properties.isEnableUserDestination()) {
                registry.setUserDestinationPrefix(properties.getUserDestinationPrefix());
            }
            
            // 配置简单代理
            if (properties.isEnableSimpleBroker()) {
                registry.enableSimpleBroker(properties.getSimpleBrokerDestinationPrefixes());
            }
            
            // 配置心跳
            if (properties.isEnableHeartbeat()) {
                registry.setPreservePublishOrder(true);
            }
        }
    }
}
