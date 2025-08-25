package com.tylin.data.aop;

import com.tylin.data.annotation.DS;
import com.tylin.data.database.DataSourceContextHolder;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 动态数据源切面
 * 使用AOP技术实现数据源的自动切换
 * 在方法执行前根据@DS注解切换数据源，在方法执行后清理数据源上下文
 * 优先级设置为-1，确保在事务切面之前执行
 * 
 * @author reagan
 */
@Aspect
@Component
@Order(-1) // 确保在事务切面之前执行
public class DynamicDataSourceAspect {

    /**
     * 方法执行前的数据源切换
     * 拦截带有@DS注解的方法或类，根据注解值切换数据源
     * 
     * @param joinPoint 连接点
     */
    @Before("@within(com.tylin.data.annotation.DS) || @annotation(com.tylin.data.annotation.DS)")
    public void switchDataSource(JoinPoint joinPoint) {
        DS ds = resolveDS(joinPoint);
        if (ds != null) {
            DataSourceContextHolder.setDataSourceKey(ds.value());
        }
    }

    /**
     * 方法执行后的数据源清理
     * 清理ThreadLocal中的数据源上下文，防止内存泄漏
     */
    @After("@within(com.tylin.data.annotation.DS) || @annotation(com.tylin.data.annotation.DS)")
    public void clearDataSource() {
        DataSourceContextHolder.clear();
    }

    /**
     * 解析@DS注解
     * 优先获取方法级别的注解，如果没有则获取类级别的注解
     * 
     * @param joinPoint 连接点
     * @return DS注解实例，如果没有找到则返回null
     */
    private DS resolveDS(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        DS ds = method.getAnnotation(DS.class);
        if (ds != null) {
            return ds;
        }
        Class<?> targetClass = joinPoint.getTarget().getClass();
        return targetClass.getAnnotation(DS.class);
    }
}
