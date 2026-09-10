package com.chunyuw.ws.config;

import com.chunyuw.ws.handler.WebSocketHandler;
import com.chunyuw.ws.service.WebSocketService;
import com.chunyuw.ws.service.impl.WebSocketServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * WebSocket 自动配置类
 *
 * @author reagan
 */
@Slf4j
@Configuration
@ConditionalOnClass(WebSocketHandler.class)
@EnableConfigurationProperties(WebSocketProperties.class)
public class WebSocketAutoConfiguration {

    /**
     * 配置 ObjectMapper
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    /**
     * 配置 WebSocketService
     */
    @Bean
    @ConditionalOnMissingBean
    public WebSocketService webSocketService(WebSocketProperties properties, ObjectMapper objectMapper) {
        return new WebSocketServiceImpl(properties, objectMapper);
    }

    /**
     * 配置 WebSocketHandler
     */
    @Bean
    @ConditionalOnMissingBean
    public WebSocketHandler webSocketHandler(WebSocketService webSocketService, ObjectMapper objectMapper) {
        return new WebSocketHandler(webSocketService, objectMapper);
    }
}
