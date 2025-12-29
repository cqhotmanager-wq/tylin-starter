package com.tylin.data.sharding.annotation;

import java.lang.annotation.*;

/**
 * 分表注解
 * 用于标记 Mapper 接口或方法需要进行分表拦截处理
 * 
 * <p>使用场景：
 * <ul>
 *   <li>只有加了此注解的 Mapper 接口才会进行分表拦截</li>
 *   <li>只有加了此注解的 Mapper 方法才会进行分表拦截</li>
 *   <li>所有表都使用 HASH 策略，固定使用 id 字段作为分片键</li>
 * </ul>
 * 
 * <p>示例：
 * <pre>
 * // 在 Mapper 接口上配置分表信息
 * {@code @Sharding(
 *     value = "user",
 *     tableCount = 4
 * )}
 * public interface UserMapper extends BaseMapper&lt;User&gt; {
 * }
 * </pre>
 *
 * @author tylin
 * @since 1.0.0
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sharding {

    /**
     * 逻辑表名
     * 必须配置，不能为空
     */
    String value();

    /**
     * 分表数量
     */
    int tableCount() default 4;

    /**
     * 模板表 SQL 文件名或模板表名（用于自动建表）
     * <p>
     * 支持两种方式：
     * 1. SQL 文件名：如 "user_template.sql"，系统会从 resources 目录读取 SQL 文件并执行创建模板表
     * 2. 模板表名：如 "user_template"，直接使用数据库中已存在的模板表
     * <p>
     * SQL 文件路径：resources/sql/{templateTable}
     * 例如：templateTable = "user_template.sql" 会读取 resources/sql/user_template.sql
     */
    String templateTable() default "";
}
