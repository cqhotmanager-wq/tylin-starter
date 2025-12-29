package com.tylin.data.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础实体类（不更新，支持逻辑删除）
 * 提供ID、创建者、创建时间、逻辑删除字段
 * 
 * @author reagan
 */
@Data
public class BaseNotUpdateEntity extends BaseEntity implements Serializable {


    @TableField("created_by")
    private String createdBy;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
