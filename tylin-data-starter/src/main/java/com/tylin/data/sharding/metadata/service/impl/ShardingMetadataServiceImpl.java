package com.tylin.data.sharding.metadata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tylin.data.sharding.metadata.entity.ShardingMetadata;
import com.tylin.data.sharding.metadata.mapper.ShardingMetadataMapper;
import com.tylin.data.sharding.metadata.service.ShardingMetadataService;
import com.tylin.data.sharding.strategy.ShardingStrategy;
import com.tylin.data.sharding.strategy.ShardingStrategyFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

// MyBatis-Plus 使用 QueryWrapper 构建查询条件

/**
 * 分片元数据服务实现
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Service
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class ShardingMetadataServiceImpl implements ShardingMetadataService {

    @Autowired(required = false)
    private ShardingMetadataMapper mapper;


    @Override
    public ShardingMetadata findByLogicTableAndShardingKey(String logicTable, String shardingKey) {
        QueryWrapper<ShardingMetadata> queryWrapper = new QueryWrapper<ShardingMetadata>()
                .eq("logic_table", logicTable)
                .eq("sharding_key", shardingKey)
                .last("LIMIT 1");
        return mapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String getOrCreatePhysicalTableName(String logicTable, String shardingKey, int tableCount, String strategy) {
        // 查询是否已存在
        ShardingMetadata metadata = findByLogicTableAndShardingKey(logicTable, shardingKey);
        if (metadata != null) {
            return metadata.getPhysicalTable();
        }

        // 计算分表索引
        ShardingStrategy shardingStrategy = ShardingStrategyFactory.getStrategy(strategy);
        String suffix = shardingStrategy.calculateTableSuffix(shardingKey, tableCount);
        String physicalTable = logicTable + suffix;
        int tableIndex = Integer.parseInt(suffix.substring(1));

        // 创建元数据记录
        metadata = new ShardingMetadata();
        metadata.setLogicTable(logicTable);
        metadata.setPhysicalTable(physicalTable);
        metadata.setShardingKey(shardingKey);
        metadata.setTableIndex(tableIndex);
        metadata.setCreateTime(LocalDateTime.now());
        metadata.setUpdateTime(LocalDateTime.now());
        mapper.insert(metadata);

        log.info("创建分片元数据: {} -> {}", logicTable, physicalTable);
        return physicalTable;
    }

    @Override
    public List<String> findAllPhysicalTables(String logicTable) {
        QueryWrapper<ShardingMetadata> queryWrapper = new QueryWrapper<ShardingMetadata>()
                .eq("logic_table", logicTable)
                .orderByAsc("table_index");
        List<ShardingMetadata> metadataList = mapper.selectList(queryWrapper);
        return metadataList.stream()
                .map(ShardingMetadata::getPhysicalTable)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> findPhysicalTablesByDb(String logicTable, String dbName) {
        QueryWrapper<ShardingMetadata> queryWrapper = new QueryWrapper<ShardingMetadata>()
                .eq("logic_table", logicTable)
                .eq("db_name", dbName)
                .orderByAsc("table_index");
        List<ShardingMetadata> metadataList = mapper.selectList(queryWrapper);
        return metadataList.stream()
                .map(ShardingMetadata::getPhysicalTable)
                .distinct()
                .collect(Collectors.toList());
    }

}

