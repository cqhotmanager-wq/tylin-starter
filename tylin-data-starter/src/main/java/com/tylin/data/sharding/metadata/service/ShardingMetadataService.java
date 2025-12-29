package com.tylin.data.sharding.metadata.service;

import com.tylin.data.sharding.metadata.entity.ShardingMetadata;

import java.util.List;

/**
 * 分片元数据服务接口
 *
 * @author tylin
 * @since 1.0.0
 */
public interface ShardingMetadataService {

    /**
     * 根据逻辑表名和分片键查找元数据
     *
     * @param logicTable 逻辑表名
     * @param shardingKey 分片键
     * @return 元数据
     */
    ShardingMetadata findByLogicTableAndShardingKey(String logicTable, String shardingKey);

    /**
     * 获取或创建分片元数据
     * 固定使用 HASH 策略进行分表
     *
     * @param logicTable 逻辑表名
     * @param shardingKey 分片键（固定使用 id 字段的值）
     * @param tableCount 分表数量
     * @return 物理表名
     */
    String getOrCreatePhysicalTableName(String logicTable, String shardingKey, int tableCount);

    /**
     * 获取逻辑表的所有物理表名
     *
     * @param logicTable 逻辑表名
     * @return 物理表名列表
     */
    List<String> findAllPhysicalTables(String logicTable);

    /**
     * 根据数据库名获取物理表名
     *
     * @param logicTable 逻辑表名
     * @param dbName 数据库名
     * @return 物理表名列表
     */
    List<String> findPhysicalTablesByDb(String logicTable, String dbName);
}

