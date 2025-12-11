package com.tylin.data.sharding.config;

import com.tylin.data.sharding.interceptor.FluxShardingInterceptor;
import com.tylin.data.sharding.query.FluxQueryService;
import com.tylin.data.sharding.router.FluxTableRouter;
import com.tylin.data.sharding.table.TableManager;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import jakarta.annotation.PostConstruct;

/**
 * 分表自动配置类
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
@EnableConfigurationProperties(ShardingProperties.class)
@MapperScan(basePackages = "com.tylin.data.sharding.metadata.mapper")
public class ShardingAutoConfiguration {

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /**
     * 注册分片拦截器
     */
    @Bean
    public FluxShardingInterceptor fluxShardingInterceptor() {
        return new FluxShardingInterceptor();
    }

    /**
     * 注册表路由器
     */
    @Bean
    public FluxTableRouter fluxTableRouter() {
        return new FluxTableRouter();
    }

    /**
     * 注册查询服务
     */
    @Bean
    public FluxQueryService fluxQueryService() {
        return new FluxQueryService();
    }

    /**
     * 注册表管理器
     */
    @Bean
    public TableManager tableManager() {
        return new TableManager();
    }

    /**
     * 初始化元数据表
     */
    @PostConstruct
    public void initMetadataTable() {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法初始化元数据表");
            return;
        }

        try {
            String createTableSql = "CREATE TABLE IF NOT EXISTS sharding_metadata (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "logic_table VARCHAR(100) NOT NULL COMMENT '逻辑表名'," +
                    "physical_table VARCHAR(100) NOT NULL COMMENT '物理表名'," +
                    "sharding_key VARCHAR(100) NOT NULL COMMENT '分片键值'," +
                    "table_index INT NOT NULL COMMENT '分表索引'," +
                    "start_time DATETIME COMMENT '开始时间'," +
                    "end_time DATETIME COMMENT '结束时间'," +
                    "db_name VARCHAR(100) COMMENT '数据库名称'," +
                    "create_time DATETIME NOT NULL COMMENT '创建时间'," +
                    "update_time DATETIME NOT NULL COMMENT '更新时间'," +
                    "UNIQUE KEY uk_logic_sharding (logic_table, sharding_key)," +
                    "KEY idx_logic_table (logic_table)," +
                    "KEY idx_table_index (logic_table, table_index)," +
                    "KEY idx_db_name (db_name)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分片元数据表'";

            jdbcTemplate.execute(createTableSql);
            log.info("分片元数据表初始化完成");
        } catch (Exception e) {
            log.warn("初始化分片元数据表失败", e);
        }
    }
}

