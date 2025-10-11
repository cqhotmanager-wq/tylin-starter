package com.tylin.sse.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.sse.service.SseService;
import com.tylin.sse.service.impl.SseServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * SSE自动配置类
 */
@Configuration
@ConditionalOnClass(SseService.class)
@EnableConfigurationProperties(SseProperties.class)
@ConditionalOnProperty(prefix = "app.sse", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SseAutoConfiguration {
    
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
    public ThreadPoolTaskScheduler scheduledExecutorService() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("sse-service-");
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(30);
        return scheduler;
    }

    /**
     * 配置SSE服务
     */
    @Bean
    @ConditionalOnMissingBean
    public SseService sseService() {
        return new SseServiceImpl();
    }
}
