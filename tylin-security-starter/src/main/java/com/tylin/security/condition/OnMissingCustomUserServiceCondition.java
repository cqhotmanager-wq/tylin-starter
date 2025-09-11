package com.tylin.security.condition;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

/**
 * 默认用户服务条件类
 * 
 * 当没有配置自定义UserDetailsService类名时，此条件返回true
 * 用于控制是否加载默认用户服务相关的Bean
 * 
 * @author reagan
 * @since 1.0.0
 */
public class OnMissingCustomUserServiceCondition implements Condition {
    
    /**
     * 判断是否满足默认用户服务条件
     * 
     * @param context 条件上下文，可以获取环境变量、Bean工厂等信息
     * @param metadata 注解元数据
     * @return true 如果没有配置user-service-class属性，false 否则
     */
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        // 从环境变量中获取自定义用户服务类名配置
        String userServiceClass = context.getEnvironment()
            .getProperty("app.security.user-service-class");
        
        // 如果没有配置自定义用户服务类名，则满足条件
        return !StringUtils.hasText(userServiceClass);
    }
}