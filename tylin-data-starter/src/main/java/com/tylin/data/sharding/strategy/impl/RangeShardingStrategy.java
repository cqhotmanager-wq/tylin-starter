package com.tylin.data.sharding.strategy.impl;

import com.tylin.data.sharding.strategy.ShardingStrategy;

/**
 * 范围分片策略
 *
 * @author tylin
 * @since 1.0.0
 */
public class RangeShardingStrategy implements ShardingStrategy {

    @Override
    public String calculateTableSuffix(String shardingKey, int tableCount) {
        if (shardingKey == null || tableCount <= 0) {
            return "_0";
        }

        try {
            // 尝试解析为数字
            long keyValue = Long.parseLong(shardingKey);
            int index = (int) (keyValue % tableCount);
            return "_" + index;
        } catch (NumberFormatException e) {
            // 如果不是数字，使用哈希策略
            int hash = Math.abs(shardingKey.hashCode());
            int index = hash % tableCount;
            return "_" + index;
        }
    }
}

