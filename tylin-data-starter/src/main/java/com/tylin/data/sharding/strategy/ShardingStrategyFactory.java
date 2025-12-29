package com.tylin.data.sharding.strategy;

import com.tylin.data.sharding.strategy.impl.HashShardingStrategy;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 分片策略工厂
 * 只支持 HASH 策略
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class ShardingStrategyFactory {

    private static final ConcurrentMap<String, ShardingStrategy> STRATEGY_CACHE = new ConcurrentHashMap<>();

    static {
        STRATEGY_CACHE.put("hash", new HashShardingStrategy());
    }

    /**
     * 获取分片策略
     * 只支持 HASH 策略，忽略传入的策略名称
     *
     * @param strategyName 策略名称（已废弃，固定使用 hash）
     * @return 分片策略实例（固定返回 HashShardingStrategy）
     */
    public static ShardingStrategy getStrategy(String strategyName) {
        // 固定使用 HASH 策略
        return STRATEGY_CACHE.get("hash");
    }

    /**
     * 注册自定义分片策略
     *
     * @param name 策略名称
     * @param strategy 策略实例
     */
    public static void registerStrategy(String name, ShardingStrategy strategy) {
        STRATEGY_CACHE.put(name.toLowerCase(), strategy);
    }
}

