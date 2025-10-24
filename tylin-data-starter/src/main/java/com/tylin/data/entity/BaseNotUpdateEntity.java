package com.tylin.data.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class BaseNotUpdateEntity implements Serializable {

    @TableId(type = IdType.INPUT)
    private Long id;


    @TableField("created_by")
    private String createdBy;


    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;
}
