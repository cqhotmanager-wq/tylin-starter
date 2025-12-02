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
 * 基础实体类（不支持逻辑删除）
 * 提供ID、创建者、创建时间、更新者、更新时间字段
 * 
 * @author reagan
 */
@Data
public class BaseFullEntity extends BaseEntity implements Serializable {

    /**
     * 创建者
     */
    @Column("created_by")
    private String createdBy;

    /**
     * 创建时间（插入时自动填充）
     */
    @Column(value = "created_at", onInsertValue = "now()")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    /**
     * 更新者
     */
    @Column("updated_by")
    private String updatedBy;

    /**
     * 更新时间（更新时自动填充）
     */
    @Column(value = "updated_at", onUpdateValue = "now()")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0=未删除，1=已删除） */
    @Column(value = "deleted", isLogicDelete = true)
    private Integer deleted;
}

