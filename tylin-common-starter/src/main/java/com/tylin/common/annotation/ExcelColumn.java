package com.tylin.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel 列注解
 * 用于标记实体类字段与 Excel 列的映射关系
 * 
 * @author tylin
 * @since 1.0.0
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelColumn {
    
    /**
     * 列名
     */
    String name() default "";
    
    /**
     * 列索引（从0开始）
     */
    int index() default -1;
    
    /**
     * 是否忽略该字段
     */
    boolean ignore() default false;
    
    /**
     * 日期格式
     */
    String dateFormat() default "yyyy-MM-dd HH:mm:ss";
    
    /**
     * 数字格式
     */
    String numberFormat() default "";
    
    /**
     * 是否必填
     */
    boolean required() default false;
    
    /**
     * 字段长度限制
     */
    int maxLength() default 0;
    
    /**
     * 字段描述
     */
    String description() default "";
}
