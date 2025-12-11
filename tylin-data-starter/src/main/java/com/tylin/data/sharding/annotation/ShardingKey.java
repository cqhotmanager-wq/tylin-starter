package com.tylin.data.sharding.annotation;

import java.lang.annotation.*;

/**
 * 分片键注解
 * 用于标识方法参数中的分片键
 * 支持基于 Reactor Context 的分片键传递
 *
 * @author tylin
 * @since 1.0.0
 */
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ShardingKey {

    /**
     * 分片键名称
     * 如果为空，则使用参数名或字段名
     */
    String value() default "";

    /**
     * 是否必需
     */
    boolean required() default true;
}

