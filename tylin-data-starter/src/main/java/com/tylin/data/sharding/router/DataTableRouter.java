package com.tylin.data.sharding.router;

import com.tylin.data.sharding.metadata.service.ShardingMetadataService;
import com.tylin.data.sharding.strategy.ShardingStrategy;
import com.tylin.data.sharding.strategy.ShardingStrategyFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Data 表路由器
 * 根据分片键路由到对应的物理表
 * 
 * 注意：路由时直接根据分片键计算物理表名，不查询或创建元数据记录
 * 元数据记录只在建表时创建，不在每次插入时创建
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class DataTableRouter {

    @Autowired
    private ShardingMetadataService shardingMetadataService;

    /**
     * 根据逻辑表名和分片键路由到物理表
     * 直接根据分片键计算物理表名，不查询或创建元数据记录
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

        log.debug("开始路由: logicTable={}, shardingKey={}", logicTable, shardingKey);

        try {
            // 获取逻辑表的所有物理表，用于计算表数量
            List<String> physicalTables = shardingMetadataService.findAllPhysicalTables(logicTable);
            
            if (physicalTables.isEmpty()) {
                log.warn("无法找到逻辑表 {} 的物理表，分片键: {}", logicTable, shardingKey);
                return Optional.empty();
            }

            // 根据物理表数量计算分片索引（固定使用 HASH 策略）
            int tableCount = physicalTables.size();
            ShardingStrategy shardingStrategy = ShardingStrategyFactory.getStrategy("hash");
            String suffix = shardingStrategy.calculateTableSuffix(shardingKey, tableCount);
            String physicalTable = logicTable + suffix;

            log.debug("路由计算完成: logicTable={}, shardingKey={}, tableCount={}, physicalTable={}", 
                    logicTable, shardingKey, tableCount, physicalTable);
            return Optional.of(physicalTable);
        } catch (Exception e) {
            log.error("路由表失败: logicTable={}, shardingKey={}", logicTable, shardingKey, e);
            return Optional.empty();
        }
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

