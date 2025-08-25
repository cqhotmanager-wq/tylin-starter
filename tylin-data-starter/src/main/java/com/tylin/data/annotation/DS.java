package com.tylin.data.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据源切换注解
 * 用于在方法或类级别指定使用的数据源
 * 支持动态数据源切换，可以在运行时根据业务需求选择不同的数据库连接
 * 
 * @author reagan
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface DS {
    /**
     * 数据源名称
     * 指定要使用的数据源标识，默认为"ds1"
     * 
     * @return 数据源名称
     */
    String value() default "ds1";
}

