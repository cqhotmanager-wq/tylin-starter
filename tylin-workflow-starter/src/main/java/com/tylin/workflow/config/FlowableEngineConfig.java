package com.tylin.workflow.config;

import com.zaxxer.hikari.HikariDataSource;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.impl.cfg.StandaloneProcessEngineConfiguration;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Flowable 引擎配置类
 * 整合了自动配置和组件扫描功能
 * 
 * 注意：由于 Flowable 6.8.1 版本中某些方法可能不存在，
 * 建议使用 Spring Boot 的自动配置属性来配置异步执行器：
 * 
 * spring:
 *   flowable:
 *     async-executor-enabled: true
 *     async-executor-activate: true
 *     async-executor-thread-pool-size: 10
 *     async-executor-queue-size: 100
 */
@Configuration
@EnableConfigurationProperties(FlowableProperties.class)
@ComponentScan(basePackages = "com.tylin.workflow")
@ConditionalOnProperty(prefix = "flowable", name = "enabled", havingValue = "true", matchIfMissing = true)
public class FlowableEngineConfig {

    private static final Logger logger = LoggerFactory.getLogger(FlowableEngineConfig.class);

    private final FlowableProperties flowableProperties;

    public FlowableEngineConfig(FlowableProperties flowableProperties) {
        this.flowableProperties = flowableProperties;
    }

    /**
     * 配置数据源
     */
    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(flowableProperties.getDatabase().getUrl());
        dataSource.setUsername(flowableProperties.getDatabase().getUsername());
        dataSource.setPassword(flowableProperties.getDatabase().getPassword());
        dataSource.setDriverClassName(flowableProperties.getDatabase().getDriverClassName());
        
        // 连接池配置
        dataSource.setMaximumPoolSize(20);
        dataSource.setMinimumIdle(5);
        dataSource.setConnectionTimeout(30000);
        dataSource.setIdleTimeout(600000);
        dataSource.setMaxLifetime(1800000);
        
        logger.info("Flowable 数据源配置完成: {}", flowableProperties.getDatabase().getUrl());
        return dataSource;
    }

    /**
     * 配置事务管理器
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /**
     * 配置 ProcessEngine - 使用 SpringProcessEngineConfiguration 支持事务管理
     */
    @Bean
    public ProcessEngine processEngine(DataSource dataSource, PlatformTransactionManager transactionManager) {
        SpringProcessEngineConfiguration configuration = new SpringProcessEngineConfiguration();
        
        // 设置数据源
        configuration.setDataSource(dataSource);
        
        // 设置事务管理器
        configuration.setTransactionManager(transactionManager);
        
        // 设置数据库 schema 更新策略
        configuration.setDatabaseSchemaUpdate(flowableProperties.getDatabase().getDatabaseSchemaUpdate());
        
        // 其他配置
        configuration.setActivityFontName("宋体");
        configuration.setLabelFontName("宋体");
        configuration.setAnnotationFontName("宋体");
        
        // 构建 ProcessEngine
        ProcessEngine processEngine = configuration.buildProcessEngine();
        
        logger.info("Flowable ProcessEngine 初始化完成");
        logger.info("异步执行器配置请使用 Spring Boot 属性：spring.flowable.async-executor-*");
        return processEngine;
    }
}
