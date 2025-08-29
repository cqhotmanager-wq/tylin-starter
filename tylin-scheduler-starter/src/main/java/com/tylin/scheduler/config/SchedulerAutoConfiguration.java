package com.tylin.scheduler.config;

import com.tylin.scheduler.service.SimpleSchedulerService;
import com.tylin.scheduler.service.impl.SimpleSchedulerServiceImpl;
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
@ConditionalOnProperty(prefix = "app.scheduler", name = "enabled", havingValue = "true", matchIfMissing = true)
@Import({PowerJobConfig.class})
public class SchedulerAutoConfiguration {
    
    /**
     * 配置简单定时任务服务
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "app.scheduler.simple-task", name = "enabled", havingValue = "true")
    public SimpleSchedulerService simpleSchedulerService() {
        return new SimpleSchedulerServiceImpl();
    }
}
