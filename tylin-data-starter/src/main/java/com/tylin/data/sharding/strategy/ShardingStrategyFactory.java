package com.tylin.data.sharding.strategy;

import com.tylin.data.sharding.strategy.impl.HashShardingStrategy;
import com.tylin.data.sharding.strategy.impl.RangeShardingStrategy;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 分片策略工厂
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class ShardingStrategyFactory {

    private static final ConcurrentMap<String, ShardingStrategy> STRATEGY_CACHE = new ConcurrentHashMap<>();

    static {
        STRATEGY_CACHE.put("hash", new HashShardingStrategy());
        STRATEGY_CACHE.put("range", new RangeShardingStrategy());
    }

    /**
     * 获取分片策略
     *
     * @param strategyName 策略名称
     * @return 分片策略实例
     */
    public static ShardingStrategy getStrategy(String strategyName) {
        if (strategyName == null || strategyName.isEmpty()) {
            strategyName = "hash";
        }

        return STRATEGY_CACHE.computeIfAbsent(strategyName.toLowerCase(), name -> {
            log.warn("未知的分片策略: {}, 使用默认的 hash 策略", name);
            return new HashShardingStrategy();
        });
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

