package com.tylin.data.sharding.config;

import com.tylin.data.sharding.metadata.entity.ShardingMetadata;
import com.tylin.data.sharding.metadata.service.ShardingMetadataService;
import com.tylin.data.sharding.table.TableManager;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

/**
 * 分表自动配置类
 * <p>
 * 注意：各个组件（DataShardingInterceptor、DataTableRouter、DataQueryService、TableManager）
 * 已经通过 @Component、@Service 注解自动注册，不需要在这里通过 @Bean 方法重复创建
 * 这样可以避免循环依赖问题
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
@EnableConfigurationProperties(ShardingProperties.class)
public class ShardingAutoConfiguration implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired(required = false)
    private ShardingProperties shardingProperties;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private TableManager tableManager;

    @Autowired(required = false)
    private ShardingMetadataService shardingMetadataService;

    /**
     * PostConstruct：确认配置类被 Spring 管理
     */
    @PostConstruct
    public void init() {
        log.info("========== ShardingAutoConfiguration PostConstruct 执行 ==========");
        log.info("ShardingProperties: {}", shardingProperties != null ? 
                String.format("enabled=%s, autoCreateTables=%s", 
                        shardingProperties.isEnabled(), shardingProperties.isAutoCreateTables()) : "null");
        log.info("JdbcTemplate: {}", jdbcTemplate != null ? "已注入" : "未注入");
        log.info("TableManager: {}", tableManager != null ? "已注入" : "未注入");
    }

    /**
     * 初始化元数据表
     * 使用 ApplicationListener 延迟初始化，确保 JdbcTemplate 已创建
     */
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        log.info("========== 收到 ContextRefreshedEvent 事件，开始初始化分片功能 ==========");
        
        ApplicationContext context = event.getApplicationContext();
        
        // 检查配置
        if (shardingProperties == null) {
            log.warn("ShardingProperties 未配置，跳过分片功能初始化");
            // 尝试从环境变量读取配置
            String enabled = context.getEnvironment().getProperty("app.sharding.enabled", "false");
            log.info("当前 app.sharding.enabled 配置值: {}", enabled);
            return;
        }
        
        log.info("分片功能已启用，ShardingProperties: enabled={}, autoCreateTables={}", 
                shardingProperties.isEnabled(), shardingProperties.isAutoCreateTables());
        
        // 检查 JdbcTemplate
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未注入，无法初始化元数据表");
            return;
        }
        
        log.info("JdbcTemplate 已注入，开始初始化元数据表");
        
        // 初始化元数据表
        initMetadataTable(jdbcTemplate);
        
        // 自动创建分表功能已移除
        // 现在分表配置主要通过 Mapper 接口上的 @Sharding 注解进行
        // 如果需要自动创建分表，请手动调用 TableManager.createTablesLike() 方法
        if (shardingProperties.isAutoCreateTables()) {
            log.warn("自动创建分表功能已移除，请使用 Mapper 接口上的 @Sharding 注解配置分表信息");
            log.warn("如果需要创建分表，请手动调用 TableManager.createTablesLike() 方法");
        }
    }

    
    /**
     * 初始化元数据表
     */
    private void initMetadataTable(JdbcTemplate jdbcTemplate) {
        log.info("创建分表元数据表");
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

