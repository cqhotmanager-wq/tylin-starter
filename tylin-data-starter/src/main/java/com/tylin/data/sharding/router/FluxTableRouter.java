package com.tylin.data.sharding.router;

import com.tylin.data.sharding.metadata.entity.ShardingMetadata;
import com.tylin.data.sharding.metadata.service.ShardingMetadataService;
import lombok.RequiredArgsConstructor;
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

    @Autowired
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
            log.info("ShardingMetadataService 未配置，无法路由");
            return Optional.empty();
        }

        log.info("开始路由: logicTable={}, shardingKey={}", logicTable, shardingKey);

        try {
            // 1. 先尝试查找已存在的元数据
            ShardingMetadata metadata = shardingMetadataService.findByLogicTableAndShardingKey(logicTable, shardingKey);
            if (metadata != null) {
                log.info("找到已存在的元数据: logicTable={}, shardingKey={}, physicalTable={}", 
                        logicTable, shardingKey, metadata.getPhysicalTable());
                return Optional.of(metadata.getPhysicalTable());
            }
            log.info("ShardingMetadata:{}", metadata);
            // 2. 如果不存在，尝试动态创建（需要获取分表配置）
            // 获取逻辑表的所有物理表，计算应该路由到哪个表
            List<String> physicalTables = shardingMetadataService.findAllPhysicalTables(logicTable);
            log.info("逻辑表 {} 的物理表列表: {}", logicTable, physicalTables);
            
            if (!physicalTables.isEmpty()) {
                // 根据物理表数量计算分片索引
                int tableCount = physicalTables.size();
                
                // 创建元数据记录（会自动计算并创建）
                String createdTable = shardingMetadataService.getOrCreatePhysicalTableName(
                        logicTable, shardingKey, tableCount, "hash");
                log.info("动态创建元数据: logicTable={}, shardingKey={}, physicalTable={}", 
                        logicTable, shardingKey, createdTable);
                return Optional.of(createdTable);
            }

            log.info("无法找到逻辑表 {} 的物理表，分片键: {}", logicTable, shardingKey);
        } catch (Exception e) {
            e.printStackTrace();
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

