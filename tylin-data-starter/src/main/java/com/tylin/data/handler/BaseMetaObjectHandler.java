package com.tylin.data.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.tylin.common.util.SnowflakeIdUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 基础元数据对象处理器
 * <p>
 * 实现MyBatis-Plus的自动填充功能，在插入和更新时自动填充字段值
 * 支持雪花算法ID生成和时间字段自动填充
 * 
 * <p>主要功能：
 * <ul>
 *   <li>插入时自动生成雪花算法ID</li>
 *   <li>插入时自动填充创建时间和更新时间</li>
 *   <li>更新时自动填充更新时间</li>
 *   <li>智能判断字段是否已存在，避免覆盖已有值</li>
 * </ul>
 * 
 * <p>使用方式：
 * <pre>
 * // 在实体类字段上添加注解
 * &#64;TableField(fill = FieldFill.INSERT)
 * private Long id;
 * 
 * &#64;TableField(fill = FieldFill.INSERT)
 * private LocalDateTime createTime;
 * 
 * &#64;TableField(fill = FieldFill.INSERT_UPDATE)
 * private LocalDateTime updateTime;
 * </pre>
 *
 * @author reagan
 * @since 1.0.0
 * @see com.baomidou.mybatisplus.core.handlers.MetaObjectHandler
 */
@Component
public class BaseMetaObjectHandler implements MetaObjectHandler {

    /**
     * 雪花算法ID生成工具
     */
    @Autowired
    private SnowflakeIdUtils snowflakeIdUtils;

    /**
     * 插入时自动填充字段
     * <p>
     * 在插入数据时自动填充ID、创建时间和更新时间字段
     * 如果字段已有值，则不会覆盖
     * 
     * @param metaObject 元数据对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 检查并填充ID
        Object id = this.getFieldValByName("id", metaObject);
        if (id == null) {
            this.setFieldValByName("id", snowflakeIdUtils.nextId(), metaObject);
        }
        
        // 检查并填充创建时间
        Object createTime = this.getFieldValByName("createTime", metaObject);
        if (createTime == null) {
            this.setFieldValByName("createTime", LocalDateTime.now(), metaObject);
        }
        
        // 检查并填充更新时间
        Object updateTime = this.getFieldValByName("updateTime", metaObject);
        if (updateTime == null) {
            this.setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
        }
    }

    /**
     * 更新时自动填充字段
     * <p>
     * 在更新数据时自动填充更新时间字段
     * 如果字段已有值，则不会覆盖
     * 
     * @param metaObject 元数据对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        // 检查并填充更新时间
        Object updateTime = this.getFieldValByName("updateTime", metaObject);
        if (updateTime == null) {
            this.setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
        }
    }
}
