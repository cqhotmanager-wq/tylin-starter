package com.chunyuw.scheduler.config;

import com.chunyuw.scheduler.service.SimpleSchedulerService;
import com.chunyuw.scheduler.service.impl.SimpleSchedulerServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * 调度器自动配置类
 */
@Configuration
@ConditionalOnClass({SimpleSchedulerService.class})
@EnableConfigurationProperties({SchedulerProperties.class})
@Import({PowerJobConfig.class})
public class SchedulerAutoConfiguration {

    /**
     * 配置简单定时任务服务
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "app.scheduler.simple-task", name = "enabled", havingValue = "true")
    public SimpleSchedulerService simpleSchedulerService(SchedulerProperties properties) {
        return new SimpleSchedulerServiceImpl(properties);
    }
}
