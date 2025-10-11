package com.tylin.data.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 实体类基类
 * 提供所有实体类的通用字段，包括创建时间、更新时间、创建者、更新者等审计字段
 * 实现Serializable接口，支持序列化
 * 使用@Data注解自动生成getter、setter、toString等方法
 * 
 * @author reagan
 */
@Data
public class BaseEntity implements Serializable
{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.INPUT)
    private Long id;


    @TableField("create_by")
    private String createBy;


    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;


    @TableField("update_by")
    private String updateBy;


    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;


    @TableField("is_deleted")
    @TableLogic
    private Integer isDeleted;


}
