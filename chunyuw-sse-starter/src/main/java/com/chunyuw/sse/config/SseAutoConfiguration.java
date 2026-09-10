package com.chunyuw.sse.config;

import com.chunyuw.sse.service.SseService;
import com.chunyuw.sse.service.impl.SseServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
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
    public SseService sseService(SseProperties properties, com.fasterxml.jackson.databind.ObjectMapper objectMapper,
                                 java.util.concurrent.ScheduledExecutorService scheduledExecutorService) {
        return new SseServiceImpl(properties, objectMapper, scheduledExecutorService);
    }
}
