package com.chunyuw.redis.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Redis配置属性
 */
@Data
@ConfigurationProperties(prefix = "app.redis")
public class RedisProperties {

    /**
     * 是否启用Redis工具类
     */
    private boolean enabled = true;

    /**
     * 默认过期时间（秒）
     */
    private Duration defaultExpireTime = Duration.ofHours(1);

    /**
     * 缓存穿透保护配置
     */
    private CachePenetrationProtection cachePenetrationProtection = new CachePenetrationProtection();

    /**
     * 缓存击穿保护配置
     */
    private CacheBreakdownProtection cacheBreakdownProtection = new CacheBreakdownProtection();

    /**
     * 缓存雪崩保护配置
     */
    private CacheAvalancheProtection cacheAvalancheProtection = new CacheAvalancheProtection();

    /**
     * 缓存穿透保护配置
     */
    @Data
    public static class CachePenetrationProtection {
        /**
         * 是否启用缓存穿透保护
         */
        private boolean enabled = true;

        /**
         * 空值缓存过期时间（秒）
         */
        private Duration nullValueExpireTime = Duration.ofMinutes(5);
    }

    /**
     * 缓存击穿保护配置
     */
    @Data
    public static class CacheBreakdownProtection {
        /**
         * 是否启用缓存击穿保护
         */
        private boolean enabled = true;

        /**
         * 分布式锁过期时间（秒）
         */
        private Duration lockExpireTime = Duration.ofSeconds(30);

        /**
         * 获取锁超时时间（秒）
         */
        private Duration lockTimeout = Duration.ofSeconds(5);
    }

    /**
     * 缓存雪崩保护配置
     */
    @Data
    public static class CacheAvalancheProtection {
        /**
         * 是否启用缓存雪崩保护
         */
        private boolean enabled = true;

        /**
         * 随机过期时间范围（秒）
         */
        private Duration randomExpireRange = Duration.ofMinutes(10);
    }
}
