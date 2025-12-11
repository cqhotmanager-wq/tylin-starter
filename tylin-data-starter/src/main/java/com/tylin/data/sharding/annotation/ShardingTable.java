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
     * 模板表名（用于自动建表）
     */
    String templateTable() default "";
}

