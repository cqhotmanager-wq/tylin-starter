package com.tylin.data.sharding.strategy.impl;

import com.tylin.data.sharding.strategy.ShardingStrategy;

/**
 * 哈希分片策略
 *
 * @author tylin
 * @since 1.0.0
 */
public class HashShardingStrategy implements ShardingStrategy {

    @Override
    public String calculateTableSuffix(String shardingKey, int tableCount) {
        if (shardingKey == null || tableCount <= 0) {
            return "_0";
        }

        int hash = Math.abs(shardingKey.hashCode());
        int index = hash % tableCount;
        return "_" + index;
    }
}

