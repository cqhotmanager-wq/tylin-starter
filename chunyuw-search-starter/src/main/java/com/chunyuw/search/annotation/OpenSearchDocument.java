package com.chunyuw.search.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface OpenSearchDocument {
    String indexName();

    boolean createIndex() default true;

    String settings() default "";

    String mapping() default "";
}
