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
}

