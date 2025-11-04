package com.tylin.request.annotation;

import java.lang.annotation.*;

/**
 * 防重复提交注解
 * 用于标注需要防重复提交的 Controller 方法
 * 
 * @author tylin
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DuplicateSubmit {
    
    /**
     * 是否启用防重复提交
     * 默认为 true
     */
    boolean enabled() default true;
    
    /**
     * 重复提交检查时间窗口（秒）
     * 如果设置为 0，则使用配置文件的默认值
     */
    long expireTime() default 0;
    
    /**
     * 错误消息
     */
    String message() default "请求重复提交，请稍后重试";
    
    /**
     * 是否包含用户信息到指纹中
     * 如果设置为 true，相同用户的不同请求也会被认为是重复提交
     */
    boolean includeUserInfo() default false;
}

