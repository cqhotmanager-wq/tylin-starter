package com.tylin.data.sharding.annotation;

import java.lang.annotation.*;

/**
 * 分表注解
 * 用于标识需要进行分表的实体类
 *
 * @author tylin
 * @since 1.0.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ShardingTable {

    /**
     * 逻辑表名
     */
    String value();

    /**
     * 分表策略
     * 支持：hash（哈希）、range（范围）、date（日期）
     */
    String strategy() default "hash";

    /**
     * 分表数量
     */
    int tableCount() default 4;

    /**
     * 分片键字段名
     */
    String shardingKey() default "id";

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

