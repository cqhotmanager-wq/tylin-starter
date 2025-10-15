package com.tylin.elastic.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Elasticsearch 文档注解
 * 用于标识实体类对应的 Elasticsearch 索引
 *
 * @author reagan
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ElasticsearchDocument {

    /**
     * 索引名称
     */
    String indexName();

    /**
     * 文档类型（7.x 版本通常使用 _doc）
     */
    String type() default "_doc";

    /**
     * 是否创建索引
     */
    boolean createIndex() default true;

    /**
     * 索引设置
     */
    String settings() default "";

    /**
     * 映射配置
     */
    String mapping() default "";
}
