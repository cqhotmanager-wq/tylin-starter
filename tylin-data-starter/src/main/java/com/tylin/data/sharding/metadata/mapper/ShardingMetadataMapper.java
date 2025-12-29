package com.tylin.data.sharding.metadata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.data.sharding.metadata.entity.ShardingMetadata;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分片元数据 Mapper
 *
 * @author tylin
 * @since 1.0.0
 */
@Mapper
public interface ShardingMetadataMapper extends BaseMapper<ShardingMetadata> {

    /**
     * 根据逻辑表名和分片键查询元数据
     */
    ShardingMetadata findByLogicTableAndShardingKey(
            @Param("logicTable") String logicTable,
            @Param("shardingKey") String shardingKey
    );

    /**
     * 根据逻辑表名查询所有分表元数据
     */
    List<ShardingMetadata> findByLogicTable(@Param("logicTable") String logicTable);

    /**
     * 根据逻辑表名和数据库名查询
     */
    List<ShardingMetadata> findByLogicTableAndDbName(
            @Param("logicTable") String logicTable,
            @Param("dbName") String dbName
    );
}

