package com.tylin.workflow.config;

import com.zaxxer.hikari.HikariDataSource;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.impl.cfg.StandaloneProcessEngineConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Flowable 引擎配置类
 * 整合了自动配置和组件扫描功能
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
     * 配置 ProcessEngine
     */
    @Bean
    public ProcessEngine processEngine(DataSource dataSource) {
        StandaloneProcessEngineConfiguration configuration = new StandaloneProcessEngineConfiguration();
        
        // 设置数据源
        configuration.setDataSource(dataSource);
        
        // 设置数据库 schema 更新策略
        configuration.setDatabaseSchemaUpdate(flowableProperties.getDatabase().getDatabaseSchemaUpdate());
        
        // 设置事务管理器
        configuration.setTransactionManager(new org.springframework.jdbc.datasource.DataSourceTransactionManager(dataSource));
        
        // 其他配置
        configuration.setActivityFontName("宋体");
        configuration.setLabelFontName("宋体");
        configuration.setAnnotationFontName("宋体");
        
        // 启用异步执行器
        configuration.setAsyncExecutorEnabled(true);
        configuration.setAsyncExecutorActivate(true);
        
        // 构建 ProcessEngine
        ProcessEngine processEngine = configuration.buildProcessEngine();
        
        logger.info("Flowable ProcessEngine 初始化完成");
        return processEngine;
    }
}
