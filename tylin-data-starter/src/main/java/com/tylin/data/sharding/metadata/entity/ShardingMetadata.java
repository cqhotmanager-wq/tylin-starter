package com.tylin.data.sharding.metadata.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分片元数据实体
 * 用于管理分表元数据信息
 *
 * @author tylin
 * @since 1.0.0
 */
@Data
@TableName("sharding_metadata")
public class ShardingMetadata {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 逻辑表名
     */
    private String logicTable;

    /**
     * 物理表名
     */
    private String physicalTable;

    /**
     * 分片键值
     */
    private String shardingKey;

    /**
     * 分表索引
     */
    private Integer tableIndex;

    /**
     * 开始时间（用于时间范围分片）
     */
    private LocalDateTime startTime;

    /**
     * 结束时间（用于时间范围分片）
     */
    private LocalDateTime endTime;

    /**
     * 数据库名称
     */
    private String dbName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

