package com.chunyuw.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 雪花ID生成器配置属性
 * 用于配置雪花算法的机器ID和数据中心ID
 *
 * @author reagan
 */
@Data
@ConfigurationProperties(prefix = "app.snowflake")
public class SnowflakeProperties {

    /**
     * 工作机器ID (0~31)
     * 用于标识不同的机器节点
     */
    private long workerId = 0L;

    /**
     * 数据中心ID (0~31)
     * 用于标识不同的数据中心
     */
    private long datacenterId = 0L;
}
