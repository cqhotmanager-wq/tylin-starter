package com.tylin.data.sharding.strategy;

/**
 * 分片策略接口
 *
 * @author tylin
 * @since 1.0.0
 */
public interface ShardingStrategy {

    /**
     * 计算表后缀
     *
     * @param shardingKey 分片键
     * @param tableCount 分表数量
     * @return 表后缀（如：_0, _1, _2）
     */
    String calculateTableSuffix(String shardingKey, int tableCount);
}

