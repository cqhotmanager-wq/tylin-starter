package com.tylin.data.sharding.aop;

import com.tylin.data.annotation.DS;
import com.tylin.data.sharding.datasource.DataRoutingDataSource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 读写分离 AOP 切面
 * 根据 @DS 注解切换数据源
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
@Order(2)
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class ReadWriteAspect {

    @Around("@annotation(com.tylin.data.annotation.DS) || " +
            "@within(com.tylin.data.annotation.DS)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 获取方法上的注解
        DS dsAnnotation = method.getAnnotation(DS.class);
        if (dsAnnotation == null) {
            // 获取类上的注解
            dsAnnotation = joinPoint.getTarget().getClass().getAnnotation(DS.class);
        }

        String dataSourceType = dsAnnotation != null ? dsAnnotation.value() : "write";

        try {
            DataRoutingDataSource.setDataSourceType(dataSourceType);
            log.debug("切换数据源: {}", dataSourceType);
            return joinPoint.proceed();
        } finally {
            DataRoutingDataSource.clearDataSourceType();
        }
    }
}

