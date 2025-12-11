package com.tylin.data.sharding.aop;

import com.tylin.data.sharding.annotation.ShardingKey;
import com.tylin.data.sharding.annotation.ShardingTable;
import com.tylin.data.sharding.context.ShardingContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * 分片键 AOP 切面
 * 自动提取方法参数中的分片键并设置到上下文
 * 支持 Reactor Context 和 ThreadLocal 两种方式
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
@Order(1)
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class ShardingKeyAspect {

    @Around("@annotation(com.tylin.data.sharding.annotation.ShardingTable) || " +
            "@within(com.tylin.data.sharding.annotation.ShardingTable)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        // 获取方法参数中的分片键
        String shardingKey = extractShardingKey(method, args);

        // 获取实体类上的分表注解
        ShardingTable shardingTable = getShardingTableAnnotation(joinPoint.getTarget().getClass());

        if (shardingKey != null && shardingTable != null) {
            ShardingContext.ShardingInfo context = ShardingContext.create();
            context.setShardingKey(shardingKey);
            context.setLogicTable(shardingTable.value());

            log.debug("设置分片键: {}, 逻辑表名: {}", shardingKey, shardingTable.value());
        }

        try {
            return joinPoint.proceed();
        } finally {
            ShardingContext.clear();
        }
    }

    /**
     * 提取方法参数中的分片键
     */
    private String extractShardingKey(Method method, Object[] args) {
        Parameter[] parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            ShardingKey shardingKeyAnnotation = parameter.getAnnotation(ShardingKey.class);
            if (shardingKeyAnnotation != null && i < args.length) {
                Object value = args[i];
                if (value != null) {
                    return String.valueOf(value);
                }
            }
        }
        return null;
    }

    /**
     * 获取实体类上的分表注解
     */
    private ShardingTable getShardingTableAnnotation(Class<?> clazz) {
        ShardingTable annotation = clazz.getAnnotation(ShardingTable.class);
        if (annotation != null) {
            return annotation;
        }
        // 检查父类
        Class<?> superClass = clazz.getSuperclass();
        if (superClass != null && superClass != Object.class) {
            return getShardingTableAnnotation(superClass);
        }
        return null;
    }
}

