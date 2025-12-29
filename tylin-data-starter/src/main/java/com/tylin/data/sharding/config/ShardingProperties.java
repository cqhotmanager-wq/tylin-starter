package com.tylin.data.sharding.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 分表配置属性
 *
 * @author tylin
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "app.sharding")
public class ShardingProperties {

    /**
     * 是否启用分表功能
     */
    private boolean enabled = false;

    /**
     * 默认分表数量
     */
    private int defaultTableCount = 4;

    /**
     * 默认分片策略
     */
    private String defaultStrategy = "hash";

    /**
     * 是否启用读写分离
     */
    private boolean readWriteSplitEnabled = false;

    /**
     * 是否自动创建分表（应用启动时自动创建）
     * 如果为 true，会在应用启动时扫描 @ShardingTable 注解，自动创建所有分表
     */
    private boolean autoCreateTables = false;

    /**
     * 实体类扫描包路径（多个包用逗号分隔）
     * 用于扫描带有 @ShardingTable 注解的实体类
     * 例如：com.tylin.springai.entity,com.tylin.data.entity
     * 如果不配置，默认扫描 Spring 容器中的 Bean
     */
    private String scanPackages = "";

    /**
     * 是否自动执行跨分表查询
     * 当查询没有分片键时：
     * - true: 自动查询所有分表并合并结果（性能开销较大，建议谨慎使用）
     * - false: 跳过SQL重写，直接执行原始SQL（默认，需要手动使用 DataQueryService 进行跨分表查询）
     */
    private boolean autoCrossTableQuery = false;
}

