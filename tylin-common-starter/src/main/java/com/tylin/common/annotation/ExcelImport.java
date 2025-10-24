package com.tylin.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel 导入注解
 * 用于标记实体类支持 Excel 导入功能
 * 
 * @author tylin
 * @since 1.0.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelImport {
    
    /**
     * 导入模板名称
     */
    String templateName() default "";
    
    /**
     * 是否忽略空行
     */
    boolean ignoreEmptyRow() default true;
    
    /**
     * 开始行号（从1开始）
     */
    int startRow() default 1;
    
    /**
     * 最大导入行数
     */
    int maxRows() default 10000;
}
