package com.tylin.data.sharding.router;

import com.tylin.data.sharding.metadata.entity.ShardingMetadata;
import com.tylin.data.sharding.metadata.service.ShardingMetadataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Flux 表路由器
 * 根据分片键路由到对应的物理表
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class FluxTableRouter {

    @Autowired(required = false)
    private ShardingMetadataService shardingMetadataService;

    /**
     * 根据逻辑表名和分片键路由到物理表
     *
     * @param logicTable 逻辑表名
     * @param shardingKey 分片键
     * @return 物理表名
     */
    public Optional<String> route(String logicTable, String shardingKey) {
        if (shardingMetadataService == null) {
            log.warn("ShardingMetadataService 未配置，无法路由");
            return Optional.empty();
        }

        try {
            ShardingMetadata metadata = shardingMetadataService.findByLogicTableAndShardingKey(logicTable, shardingKey);
            if (metadata != null) {
                return Optional.of(metadata.getPhysicalTable());
            }
        } catch (Exception e) {
            log.error("路由表失败: logicTable={}, shardingKey={}", logicTable, shardingKey, e);
        }

        return Optional.empty();
    }

    /**
     * 获取逻辑表的所有物理表
     *
     * @param logicTable 逻辑表名
     * @return 物理表名列表
     */
    public List<String> getAllPhysicalTables(String logicTable) {
        if (shardingMetadataService == null) {
            log.warn("ShardingMetadataService 未配置，无法获取物理表");
            return List.of();
        }

        try {
            return shardingMetadataService.findAllPhysicalTables(logicTable);
        } catch (Exception e) {
            log.error("获取物理表列表失败: logicTable={}", logicTable, e);
            return List.of();
        }
    }

    /**
     * 根据数据库名获取物理表
     *
     * @param logicTable 逻辑表名
     * @param dbName 数据库名
     * @return 物理表名列表
     */
    public List<String> getPhysicalTablesByDb(String logicTable, String dbName) {
        if (shardingMetadataService == null) {
            log.warn("ShardingMetadataService 未配置，无法获取物理表");
            return List.of();
        }

        try {
            return shardingMetadataService.findPhysicalTablesByDb(logicTable, dbName);
        } catch (Exception e) {
            log.error("根据数据库获取物理表失败: logicTable={}, dbName={}", logicTable, dbName, e);
            return List.of();
        }
    }
}

