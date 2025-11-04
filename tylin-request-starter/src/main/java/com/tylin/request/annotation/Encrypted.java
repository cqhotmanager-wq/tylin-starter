package com.tylin.request.annotation;

import java.lang.annotation.*;

/**
 * 加密传输注解
 * 用于标注需要加密传输的Controller方法
 * 
 * @author reagan
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Encrypted {
    
    /**
     * 是否启用加密传输
     * 默认为true
     */
    boolean enabled() default true;
    
    /**
     * 加密密钥配置名称
     * 默认为"app.encrypt.key"
     */
    String keyConfig() default "app.encrypt.key";
    
    /**
     * 是否验证签名
     * 默认为true
     */
    boolean verifySignature() default true;
    
    /**
     * 是否验证时间戳
     * 默认为true
     */
    boolean verifyTimestamp() default true;
    
    /**
     * 时间戳有效期（毫秒）
     * 默认为5分钟
     */
    long timestampValidPeriod() default 300000L;
}
