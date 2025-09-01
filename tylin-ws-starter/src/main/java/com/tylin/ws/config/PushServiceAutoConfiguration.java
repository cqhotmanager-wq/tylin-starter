package com.tylin.ws.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.ws.service.SseService;
import com.tylin.ws.service.WebSocketService;
import com.tylin.ws.service.impl.SseServiceImpl;
import com.tylin.ws.service.impl.WebSocketServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * 推送服务自动配置类
 */
@Configuration
@ConditionalOnClass({WebSocketService.class, SseService.class})
@EnableConfigurationProperties({PushServiceProperties.class, WebSocketProperties.class, SseProperties.class})
@ConditionalOnProperty(prefix = "app.ws", name = "enabled", havingValue = "true", matchIfMissing = true)
@Import({WebSocketConfig.class})
public class PushServiceAutoConfiguration {
    
    /**
     * 配置ObjectMapper
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
    
    /**
     * 配置定时任务调度器
     */
    @Bean
    @ConditionalOnMissingBean
    public ThreadPoolTaskScheduler scheduledExecutorService() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("push-service-");
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(30);
        return scheduler;
    }
    
    /**
     * 配置WebSocket服务
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "tylin.ws.websocket", name = "enabled", havingValue = "true")
    public WebSocketService webSocketService() {
        return new WebSocketServiceImpl();
    }
    
    /**
     * 配置SSE服务
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "tylin.ws.sse", name = "enabled", havingValue = "true")
    public SseService sseService() {
        return new SseServiceImpl();
    }
}
