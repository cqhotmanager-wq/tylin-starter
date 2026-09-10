package com.chunyuw.data.autoconfigure;

import com.chunyuw.data.datasource.ChunyuwDataSourceProperties;
import com.chunyuw.data.datasource.OnJdbcDataSourceCondition;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * 数据源自动配置。
 *
 * <p>默认创建 HikariCP 数据源，并允许通过 <code>spring.datasource</code> 和
 * <code>spring.datasource.hikari</code> 外部化全部常用参数。</p>
 *
 * @author reagan
 */
@AutoConfiguration
@ConditionalOnClass(HikariDataSource.class)
@EnableConfigurationProperties(ChunyuwDataSourceProperties.class)
public class DataSourceAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(DataSourceAutoConfiguration.class);

    /**
     * 创建默认数据源。
     *
     * @param properties 数据源属性
     * @param environment 当前环境
     * @return 数据源 Bean
     */
    @Bean
    @Conditional(OnJdbcDataSourceCondition.class)
    @ConditionalOnMissingBean(DataSource.class)
    public DataSource dataSource(ChunyuwDataSourceProperties properties, Environment environment) {
        DataSource dataSource = createDataSource(properties, environment);
        log.info("已创建数据源: type={}, url={}, username={}, hikariPoolName={}, maximumPoolSize={}, minimumIdle={}",
                dataSource.getClass().getSimpleName(),
                resolveJdbcUrl(properties),
                maskUsername(properties.getUsername()),
                resolveHikariString(environment, "spring.datasource.hikari.pool-name", "ChunyuwHikariPool"),
                resolveHikariInteger(environment, "spring.datasource.hikari.maximum-pool-size", 10),
                resolveHikariInteger(environment, "spring.datasource.hikari.minimum-idle", 10));
        return dataSource;
    }

    /**
     * 创建事务管理器。
     *
     * @param dataSource 当前数据源
     * @return 事务管理器
     */
    @Bean
    @ConditionalOnBean(DataSource.class)
    @ConditionalOnMissingBean(PlatformTransactionManager.class)
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    private DataSource createDataSource(ChunyuwDataSourceProperties properties, Environment environment) {
        Class<? extends DataSource> type = properties.getType();
        if (type != null && !HikariDataSource.class.equals(type)) {
            return org.springframework.boot.jdbc.DataSourceBuilder.create()
                    .type(type)
                    .url(resolveJdbcUrl(properties))
                    .username(properties.getUsername())
                    .password(properties.getPassword())
                    .driverClassName(properties.getDriverClassName())
                    .build();
        }

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setPoolName(resolveHikariString(environment, "spring.datasource.hikari.pool-name", "ChunyuwHikariPool"));
        dataSource.setMaximumPoolSize(resolveHikariInteger(environment, "spring.datasource.hikari.maximum-pool-size", 10));
        dataSource.setMinimumIdle(resolveHikariInteger(environment, "spring.datasource.hikari.minimum-idle", 10));
        dataSource.setConnectionTimeout(resolveHikariLong(environment, "spring.datasource.hikari.connection-timeout", 30000L));
        dataSource.setIdleTimeout(resolveHikariLong(environment, "spring.datasource.hikari.idle-timeout", 600000L));
        dataSource.setMaxLifetime(resolveHikariLong(environment, "spring.datasource.hikari.max-lifetime", 1800000L));
        dataSource.setLeakDetectionThreshold(resolveHikariLong(environment, "spring.datasource.hikari.leak-detection-threshold", 0L));
        dataSource.setAutoCommit(resolveHikariBoolean(environment, "spring.datasource.hikari.auto-commit", true));
        dataSource.setRegisterMbeans(resolveHikariBoolean(environment, "spring.datasource.hikari.register-mbeans", false));
        dataSource.setJdbcUrl(resolveJdbcUrl(properties));
        dataSource.setUsername(properties.getUsername());
        dataSource.setPassword(properties.getPassword());
        if (properties.getDriverClassName() != null && !properties.getDriverClassName().isBlank()) {
            dataSource.setDriverClassName(properties.getDriverClassName());
        }
        return dataSource;
    }

    private String resolveJdbcUrl(ChunyuwDataSourceProperties properties) {
        if (properties.getJdbcUrl() != null && !properties.getJdbcUrl().isBlank()) {
            return properties.getJdbcUrl();
        }
        return properties.getUrl();
    }

    private String maskUsername(String username) {
        return username == null || username.isBlank() ? "<unknown>" : username;
    }

    private String resolveHikariString(Environment environment, String key, String defaultValue) {
        return environment.getProperty(key, String.class, defaultValue);
    }

    private int resolveHikariInteger(Environment environment, String key, int defaultValue) {
        Integer value = environment.getProperty(key, Integer.class);
        return value == null ? defaultValue : value;
    }

    private long resolveHikariLong(Environment environment, String key, long defaultValue) {
        Long value = environment.getProperty(key, Long.class);
        return value == null ? defaultValue : value;
    }

    private boolean resolveHikariBoolean(Environment environment, String key, boolean defaultValue) {
        Boolean value = environment.getProperty(key, Boolean.class);
        return value == null ? defaultValue : value;
    }
}
