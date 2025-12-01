package com.tylin.data.handler;

import com.tylin.common.util.SnowflakeIdUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 基础元数据对象处理器
 * <p>
 * 实现 MyBatis-Flex 的自动填充功能，在插入和更新时自动填充字段值
 * 支持雪花算法ID生成和时间字段自动填充
 * <p>
 * 注意：MyBatis-Flex 1.11.4 版本推荐使用 @Column 注解的 onInsertValue 和 onUpdateValue 属性
 * 或使用监听器方式实现自动填充。此类保留用于需要复杂逻辑的场景。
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
 * // 方式1：使用注解（推荐）
 * &#64;Column(value = "created_at", onInsertValue = "now()")
 * private LocalDateTime createdAt;
 * 
 * &#64;Column(value = "updated_at", onUpdateValue = "now()")
 * private LocalDateTime updatedAt;
 * 
 * // 方式2：使用监听器（复杂场景）
 * 在实体类上添加：&#64;InsertListener(BaseMetaObjectHandler.class)
 * </pre>
 *
 * @author reagan
 * @since 1.0.0
 */
@Component
public class BaseMetaObjectHandler {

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
     * <p>
     * 注意：MyBatis-Flex 1.11.4 推荐使用 @Column 注解的 onInsertValue 和 onUpdateValue 属性
     * 此方法保留用于需要复杂逻辑的场景，需要在实体类上使用 @InsertListener 注解引用
     * 
     * @param entity 实体对象
     */
    public void insertFill(Object entity) {
        try {
            MetaObject metaObject = org.apache.ibatis.reflection.SystemMetaObject.forObject(entity);
            
            // 检查并填充ID
            Object id = metaObject.getValue("id");
            if (id == null) {
                metaObject.setValue("id", snowflakeIdUtils.nextId());
            }
            
            // 检查并填充创建时间
            Object createdAt = metaObject.getValue("createdAt");
            if (createdAt == null) {
                metaObject.setValue("createdAt", LocalDateTime.now());
            }
            
            // 检查并填充更新时间
            Object updatedAt = metaObject.getValue("updatedAt");
            if (updatedAt == null) {
                metaObject.setValue("updatedAt", LocalDateTime.now());
            }
        } catch (Exception e) {
            // 忽略处理异常，避免影响正常插入
        }
    }

    /**
     * 更新时自动填充字段
     * <p>
     * 在更新数据时自动填充更新时间字段
     * 如果字段已有值，则不会覆盖
     * <p>
     * 注意：MyBatis-Flex 1.11.4 推荐使用 @Column 注解的 onUpdateValue 属性
     * 此方法保留用于需要复杂逻辑的场景，需要在实体类上使用 @UpdateListener 注解引用
     * 
     * @param entity 实体对象
     */
    public void updateFill(Object entity) {
        try {
            MetaObject metaObject = org.apache.ibatis.reflection.SystemMetaObject.forObject(entity);
            
            // 检查并填充更新时间
            Object updatedAt = metaObject.getValue("updatedAt");
            if (updatedAt == null) {
                metaObject.setValue("updatedAt", LocalDateTime.now());
            }
        } catch (Exception e) {
            // 忽略处理异常，避免影响正常更新
        }
    }
}
