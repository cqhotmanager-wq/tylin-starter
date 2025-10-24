package com.tylin.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel 导出注解
 * 用于标记实体类支持 Excel 导出功能
 * 
 * @author tylin
 * @since 1.0.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelExport {
    
    /**
     * 导出文件名
     */
    String fileName() default "";
    
    /**
     * 导出表名
     */
    String sheetName() default "Sheet1";
    
    /**
     * 是否包含标题行
     */
    boolean includeHeader() default true;
    
    /**
     * 是否自动调整列宽
     */
    boolean autoSizeColumn() default true;
}
