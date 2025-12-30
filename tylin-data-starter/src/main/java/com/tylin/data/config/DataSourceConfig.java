package com.tylin.data.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.tylin.common.util.SnowflakeIdUtils;
import com.tylin.data.handler.BaseMetaObjectHandler;
import com.tylin.data.sharding.interceptor.DataShardingInterceptor;
import com.tylin.data.sharding.router.DataTableRouter;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MyBatis-Plus 数据源配置类
 * <p>
 * 配置 MyBatis-Plus 相关功能，包括：
 * - Mapper 扫描
 * <p>
 * MyBatis-Plus 内置分页支持，需要配置分页插件
 *
 * @author reagan
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.datasource", name = "url")
@MapperScan(basePackages = "${mybatis-plus.mapper-packages:com.tylin.data.**.mapper}")
@ComponentScan(basePackages = "com.tylin.data")
@Slf4j
public class DataSourceConfig implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private DataTableRouter dataTableRouter;

    @Value("${mybatis-plus.configuration.db-type:mysql}")
    private String dbType;

    public DataShardingInterceptor getShardingInterceptor() {
        return new DataShardingInterceptor(dataTableRouter);
    }

    /**
     * 注册分片拦截器（如果启用）
     * 使用 ApplicationListener 延迟初始化，避免循环依赖
     */
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        ApplicationContext context = event.getApplicationContext();
        // 注册分片拦截器（如果启用）
        registerShardingInterceptor(context);
    }

    /**
     * 注册分片拦截器到所有 SqlSessionFactory
     * 使用 ApplicationListener 延迟注册，避免循环依赖
     */
    private void registerShardingInterceptor(ApplicationContext context) {
        // 检查是否启用了分片功能
        String enabled = context.getEnvironment().getProperty("app.sharding.enabled", "false");
        if (!Boolean.parseBoolean(enabled)) {
            log.debug("分片功能未启用 (app.sharding.enabled={})，跳过分片拦截器注册", enabled);
            return;
        }

        log.info("开始注册分片拦截器，app.sharding.enabled={}", enabled);

        // 延迟获取 Bean，避免循环依赖
        try {
            List<SqlSessionFactory> sqlSessionFactories = context.getBeansOfType(SqlSessionFactory.class)
                    .values()
                    .stream()
                    .collect(Collectors.toList());

            if (sqlSessionFactories.isEmpty()) {
                log.warn("未找到 SqlSessionFactory，无法注册分片拦截器");
                return;
            }

            log.info("找到 {} 个 SqlSessionFactory", sqlSessionFactories.size());

            // 尝试获取 DataShardingInterceptor Bean
            DataShardingInterceptor dataShardingInterceptor = getShardingInterceptor();

            if (dataShardingInterceptor == null) {
                return;
            }
            /**
             * 添加分页插件
             */

            MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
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
            mybatisPlusInterceptor.addInnerInterceptor(pagination); // 如果配置多个插件, 切记分页最后添加



            // 注册拦截器到所有 SqlSessionFactory
            int registeredCount = 0;
            for (SqlSessionFactory sqlSessionFactory : sqlSessionFactories) {
                org.apache.ibatis.session.Configuration configuration = sqlSessionFactory.getConfiguration();
                if (!configuration.getInterceptors().contains(dataShardingInterceptor)) {
                    configuration.addInterceptor(mybatisPlusInterceptor);
                    configuration.addInterceptor(dataShardingInterceptor);
                    registeredCount++;
                    log.info("分片拦截器已注册到 SqlSessionFactory: {}", sqlSessionFactory.getClass().getName());
                } else {
                    log.debug("分片拦截器已存在于 SqlSessionFactory，跳过重复注册");
                }
            }

            if (registeredCount > 0) {
                log.info("成功注册分片拦截器到 {} 个 SqlSessionFactory", registeredCount);
            } else {
                log.warn("分片拦截器未注册到任何 SqlSessionFactory");
            }
        } catch (Exception e) {
            // 如果 DataShardingInterceptor 不存在（分片功能未启用），记录警告但不抛出异常
            log.warn("注册分片拦截器时发生异常: {}", e.getMessage());
            log.debug("详细错误信息", e);
        }
    }
}

