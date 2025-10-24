package com.tylin.common.autoconfigure;

import com.tylin.common.config.AppConfig;
import com.tylin.common.config.SnowflakeProperties;
import com.tylin.common.config.ExcelProperties;
import com.tylin.common.context.ApplicationContextHolder;
import com.tylin.common.exception.handler.GlobalExceptionHandler;
import com.tylin.common.util.SnowflakeIdUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * tylin-common-starter 自动配置类
 * 提供通用功能的自动配置，包括应用配置和全局异常处理
 *
 * @author reagan
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({AppConfig.class, SnowflakeProperties.class, ExcelProperties.class})
public class CommonAutoConfiguration {

    /**
     * 配置应用配置Bean
     * 当容器中不存在AppConfig类型的Bean时，自动创建
     */
    @Bean
    @ConditionalOnMissingBean(AppConfig.class)
    public AppConfig appConfig() {
        log.info("tylin-common-starter: 自动配置 AppConfig");
        return new AppConfig();
    }

    /**
     * 配置全局异常处理器
     * 当容器中不存在GlobalExceptionHandler类型的Bean时，自动创建
     */
    @Bean
    @ConditionalOnMissingBean(GlobalExceptionHandler.class)
    public GlobalExceptionHandler globalExceptionHandler() {
        log.info("tylin-common-starter: 自动配置 GlobalExceptionHandler");
        return new GlobalExceptionHandler();
    }

    /**
     * 配置雪花ID生成器
     * 当容器中不存在SnowflakeIdUtils类型的Bean时，自动创建
     * 使用配置文件中的workerId和datacenterId参数
     */
    @Bean
    @ConditionalOnMissingBean(SnowflakeIdUtils.class)
    public SnowflakeIdUtils snowflakeIdUtils(SnowflakeProperties snowflakeProperties) {
        log.info("tylin-common-starter: 自动配置 SnowflakeIdUtils, workerId={}, datacenterId={}", 
                snowflakeProperties.getWorkerId(), snowflakeProperties.getDatacenterId());
        return new SnowflakeIdUtils(snowflakeProperties.getWorkerId(), snowflakeProperties.getDatacenterId());
    }

    @Bean
    @ConditionalOnMissingBean(ApplicationContextHolder.class)
    public ApplicationContextHolder applicationContextHolder(ApplicationContext context) {
        log.info("ApplicationContextHolder");
        ApplicationContextHolder applicationContextHolder = new ApplicationContextHolder();
        applicationContextHolder.setApplicationContext(context);
        return applicationContextHolder;
    }
}
