package com.tylin.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * 实体类基类
 * <p>
 * 提供所有实体类的通用字段，包括：
 * - ID：主键（雪花算法生成）
 * - 创建时间、更新时间：自动填充
 * - 创建者、更新者：审计字段
 * - 逻辑删除标记：支持逻辑删除
 * <p>
 * 使用 MyBatis-Plus 注解实现自动填充和逻辑删除功能
 * 
 * @author reagan
 */
@Data
public class BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键ID（雪花算法生成） */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

}
