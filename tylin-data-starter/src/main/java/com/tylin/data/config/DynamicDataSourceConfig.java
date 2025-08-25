package com.tylin.data.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.annotation.DbType;

import com.tylin.data.database.DynamicRoutingDataSource;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@ConditionalOnProperty(prefix = "spring.datasource.ds1", name = "url")
@MapperScan(basePackages = "${mybatis-plus.mapper-packages}", sqlSessionFactoryRef = "sqlSessionFactory")
public class DynamicDataSourceConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.ds1")
    public DataSourceProperties ds1DataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("ds1DataSource")
    @ConfigurationProperties("spring.datasource.ds1.hikari")
    public DataSource ds1DataSource() {
        return ds1DataSourceProperties().initializeDataSourceBuilder()
                .type(HikariDataSource.class).build();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.ds2")
    public DataSourceProperties ds2DataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("ds2DataSource")
    @ConfigurationProperties("spring.datasource.ds2.hikari")
    public DataSource ds2DataSource() {
        return ds2DataSourceProperties().initializeDataSourceBuilder()
                .type(HikariDataSource.class).build();
    }

    /**
     * 多数据源动态路由
     */
    @Bean("dynamicDataSource")
    public DataSource dynamicDataSource(@Qualifier("ds1DataSource") DataSource ds1DataSource,
                                        @Qualifier("ds2DataSource") DataSource ds2DataSource,
                                        @Value("${app.datasource.active}") String active) {
        DynamicRoutingDataSource routingDataSource = new DynamicRoutingDataSource();

        Map<Object, Object> dataSourceMap = new HashMap<>();
        dataSourceMap.put("ds1", ds1DataSource);
        dataSourceMap.put("ds2", ds2DataSource);
        System.out.println("=============DynamicDataSourceConfig=============");
        routingDataSource.setDefaultTargetDataSource(ds1DataSource);
        routingDataSource.setTargetDataSources(dataSourceMap);
        routingDataSource.setActiveDataSourceKey(active);

        return routingDataSource;
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory(@Qualifier("dynamicDataSource") DataSource dynamicDataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dynamicDataSource);
        return factoryBean.getObject();
    }

    @Bean
    public PlatformTransactionManager transactionManager(@Qualifier("dynamicDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /**
     * MyBatis-Plus分页插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor(@Value("${mybatis-plus.configuration.db-type}") String dbType) {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 根据配置自动识别数据库类型，设置分页插件
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor();
        // 设置数据库类型，可根据需求切换
        switch (dbType.toLowerCase()) {
            case "mysql":
                pagination.setDbType(DbType.MYSQL);
                break;
            case "oracle":
                pagination.setDbType(DbType.ORACLE);
                break;
            case "dm":    // 达梦数据库
            case "dameng":
                pagination.setDbType(DbType.DM);
                break;
            case "postgresql":
            case "pg":
                pagination.setDbType(DbType.POSTGRE_SQL);
                break;
            case "sqlserver":
            case "sql_server":
            case "mssql":
                pagination.setDbType(DbType.SQL_SERVER);
                break;
            // 还可以继续扩展其他数据库
            default:
                pagination.setDbType(DbType.MYSQL); // 默认mysql
        }
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }
}
