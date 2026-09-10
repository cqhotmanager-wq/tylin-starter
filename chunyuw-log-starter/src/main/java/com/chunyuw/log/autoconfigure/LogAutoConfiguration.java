package com.chunyuw.log.autoconfigure;

import com.chunyuw.log.config.LogProperties;
import com.chunyuw.log.service.LoggingLevelService;
import com.chunyuw.log.web.TraceIdFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 日志能力自动配置。
 */
@AutoConfiguration
@ConditionalOnClass(name = "org.apache.logging.log4j.core.config.Configurator")
@ConditionalOnProperty(prefix = "app.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(LogProperties.class)
public class LogAutoConfiguration {
    @Bean
    public Object logDirectoryInitializer(LogProperties properties) {
        try {
            properties.validate();
            Files.createDirectories(Path.of(properties.getDirectory()));
            return new Object();
        } catch (Exception ex) {
            throw new IllegalStateException("日志目录创建失败: " + properties.getDirectory(), ex);
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public LoggingLevelService loggingLevelService() {
        return new LoggingLevelService();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "jakarta.servlet.Filter")
    public FilterRegistrationBean<TraceIdFilter> traceIdFilter(LogProperties properties) {
        FilterRegistrationBean<TraceIdFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new TraceIdFilter(properties));
        bean.setOrder(Integer.MIN_VALUE);
        return bean;
    }
}
