package com.tylin.data.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mybatisflex.annotation.Column;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BaseNotDeleteEntity extends BaseEntity {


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
}
