package com.tylin.data.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.core.keygen.KeyGenerators;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体类基类
 * <p>
 * 提供所有实体类的通用字段，包括：
 * - ID：主键（雪花算法生成）
 * - 创建时间、更新时间：自动填充
 * - 创建者、更新者：审计字段
 * - 逻辑删除标记：支持逻辑删除
 * <p>
 * 使用 MyBatis-Flex 注解实现自动填充和逻辑删除功能
 * 
 * @author reagan
 */
@Data
public class BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键ID（雪花算法生成） */
    @Id(keyType = KeyType.Generator, value = KeyGenerators.snowFlakeId)
    private Long id;

    /** 创建者 */
    @Column("created_by")
    private String createdBy;

    /** 创建时间（插入时自动填充） */
    @Column(value = "created_at", onInsertValue = "now()")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    /** 更新者 */
    @Column("updated_by")
    private String updatedBy;

    /** 更新时间（更新时自动填充） */
    @Column(value = "updated_at", onUpdateValue = "now()")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0=未删除，1=已删除） */
    @Column(value = "deleted", isLogicDelete = true)
    private Integer deleted;
}
