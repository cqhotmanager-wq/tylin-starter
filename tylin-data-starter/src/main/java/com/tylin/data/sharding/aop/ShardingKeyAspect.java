package com.tylin.data.sharding.aop;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.data.sharding.annotation.Sharding;
import com.tylin.data.sharding.context.ShardingContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 分片键 AOP 切面
 * 自动提取方法参数中的分片键并设置到上下文
 * 
 * <p>通过 Mapper 接口上的 @Sharding 注解进行分表拦截和配置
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

    /**
     * 拦截 Mapper 接口方法
     * 支持 BaseMapper 的子接口
     * 通过 Mapper 接口上的 @Sharding 注解进行分表拦截
     */
    @Around("execution(* com.baomidou.mybatisplus.core.mapper.BaseMapper+.*(..)) || " +
            "execution(* *..*Mapper.*(..))")
    public Object aroundMapper(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Class<?> targetClass = joinPoint.getTarget().getClass();
        
        log.info("AOP拦截到Mapper方法: class={}, method={}", targetClass.getName(), method.getName());
        
        // 检查是否是 Mapper 接口
        if (!isMapperInterface(targetClass)) {
            log.info("不是Mapper接口，跳过分片处理: {}", targetClass.getName());
            return joinPoint.proceed();
        }

        // 检查 Mapper 接口或方法是否有 @Sharding 注解，如果没有则跳过分片处理
        if (!isSharding(targetClass, method)) {
            log.debug("未检测到 @Sharding 注解，跳过分片处理: {}.{}", targetClass.getName(), method.getName());
            return joinPoint.proceed();
        }

        log.info("确认是Mapper接口，开始处理分片键: {}", targetClass.getName());
        return processShardingKey(joinPoint);
    }

    /**
     * 处理分片键提取和上下文设置
     */
    private Object processShardingKey(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();
        Class<?> targetClass = joinPoint.getTarget().getClass();

        log.info("method={}", method.getName());
        
        // 优先从 Mapper 接口的 @Sharding 注解获取分表信息
        ShardingInfo shardingInfo = getShardingInfoFromMapper(targetClass, method);
        
        // 如果方法上有 @Sharding 注解，优先使用方法上的配置
        Sharding methodSharding = method.getAnnotation(Sharding.class);
        if (methodSharding != null) {
            shardingInfo = mergeShardingInfo(shardingInfo, methodSharding, targetClass, method);
        }
        
        log.info("获取分表信息: logicTable={}, shardingKey={}, strategy={}, tableCount={}", 
                shardingInfo != null ? shardingInfo.logicTable : "null",
                shardingInfo != null ? shardingInfo.shardingKey : "null",
                shardingInfo != null ? shardingInfo.strategy : "null",
                shardingInfo != null ? shardingInfo.tableCount : 0);

        // 提取分片键值（可能为空，比如查询所有数据时）
        ShardingKeyInfo shardingKeyInfo = extractShardingKey(method, args, shardingInfo);
        log.info("提取分片键结果: {}", shardingKeyInfo != null ? shardingKeyInfo.value : "null");

        // 如果分表信息存在，设置上下文
        if (shardingInfo != null && shardingInfo.logicTable != null && !shardingInfo.logicTable.isEmpty()) {
            ShardingContext.ShardingInfo context = ShardingContext.create();
            String logicTable = shardingInfo.logicTable;
            context.setLogicTable(logicTable);
            
            // 设置分表配置信息（用于拦截器使用）
            if (shardingInfo.shardingKey != null && !shardingInfo.shardingKey.isEmpty()) {
                // 如果上下文中有分片键字段名，保存到上下文中（可以通过反射或其他方式存储）
                // 这里我们暂时通过逻辑表名和分片键值来路由
            }
            
            // 如果有分片键值，设置分片键
            if (shardingKeyInfo != null && shardingKeyInfo.value != null) {
                context.setShardingKey(shardingKeyInfo.value);
                log.info("========== 设置分片上下文成功: shardingKey={}, logicTable={} ==========", 
                        shardingKeyInfo.value, logicTable);
            } else {
                // 没有分片键，只设置逻辑表名（用于跨分表查询场景）
                log.info("========== 设置分片上下文（无分片键）: logicTable={} ==========", logicTable);
                log.info("提示: 当前操作没有分片键，将使用 UNION ALL 方式查询所有分表");
            }
        } else {
            log.info("========== 分片键或逻辑表名为空 ==========");
            log.info("方法: {}.{}", targetClass.getSimpleName(), method.getName());
            log.info("参数数量: {}", args != null ? args.length : 0);
            log.info("shardingKeyInfo: {}", shardingKeyInfo != null ? shardingKeyInfo.value : "null");
            log.info("shardingInfo: {}", shardingInfo != null ? shardingInfo.logicTable : "null");
            
            // 打印参数信息用于调试
            if (args != null && args.length > 0) {
                for (int i = 0; i < args.length; i++) {
                    log.warn("参数[{}]: type={}, value={}", i, 
                            args[i] != null ? args[i].getClass().getName() : "null",
                            args[i] != null ? args[i].toString() : "null");
                }
            }
        }

        try {
            return joinPoint.proceed();
        } finally {
            ShardingContext.clear();
        }
    }

    /**
     * 从 Mapper 接口的 @Sharding 注解获取分表信息
     */
    private ShardingInfo getShardingInfoFromMapper(Class<?> mapperClass, Method method) {
        // 获取实际的 Mapper 接口类（可能是代理类）
        Class<?> actualMapperClass = mapperClass;
        if (!mapperClass.isInterface()) {
            Class<?>[] interfaces = mapperClass.getInterfaces();
            for (Class<?> iface : interfaces) {
                if (BaseMapper.class.isAssignableFrom(iface) || 
                    iface.isAnnotationPresent(Mapper.class) ||
                    iface.getSimpleName().endsWith("Mapper")) {
                    actualMapperClass = iface;
                    break;
                }
            }
        }

        // 检查 Mapper 接口上是否有 @Sharding 注解
        Sharding shardingAnnotation = actualMapperClass.getAnnotation(Sharding.class);
        if (shardingAnnotation != null) {
            ShardingInfo info = new ShardingInfo();
            info.logicTable = shardingAnnotation.value();
            info.strategy = shardingAnnotation.strategy();
            info.tableCount = shardingAnnotation.tableCount();
            info.shardingKey = shardingAnnotation.shardingKey();
            info.templateTable = shardingAnnotation.templateTable();
            log.debug("从 Mapper 接口 @Sharding 注解获取分表信息: {}", actualMapperClass.getSimpleName());
            return info;
        }

        return null;
    }

    /**
     * 合并分表信息（方法注解优先于接口注解）
     */
    private ShardingInfo mergeShardingInfo(ShardingInfo baseInfo, Sharding methodSharding, Class<?> mapperClass, Method method) {
        ShardingInfo info = new ShardingInfo();
        if (baseInfo != null) {
            info.logicTable = baseInfo.logicTable;
            info.strategy = baseInfo.strategy;
            info.tableCount = baseInfo.tableCount;
            info.shardingKey = baseInfo.shardingKey;
            info.templateTable = baseInfo.templateTable;
        }
        
        // 方法注解的值优先
        if (methodSharding != null) {
            if (!methodSharding.value().isEmpty()) {
                info.logicTable = methodSharding.value();
            }
            if (!methodSharding.strategy().isEmpty() && !methodSharding.strategy().equals("hash")) {
                info.strategy = methodSharding.strategy();
            }
            if (methodSharding.tableCount() > 0) {
                info.tableCount = methodSharding.tableCount();
            }
            if (!methodSharding.shardingKey().isEmpty() && !methodSharding.shardingKey().equals("id")) {
                info.shardingKey = methodSharding.shardingKey();
            }
            if (!methodSharding.templateTable().isEmpty()) {
                info.templateTable = methodSharding.templateTable();
            }
        }
        
        return info;
    }


    /**
     * 分表信息
     */
    private static class ShardingInfo {
        String logicTable;
        String strategy;
        int tableCount;
        String shardingKey;
        String templateTable;
    }

    /**
     * 提取方法参数中的分片键
     * 
     * @param method 方法
     * @param args 方法参数
     * @param shardingInfo 分表信息（包含分片键字段名）
     * @return 分片键信息，如果找不到返回 null
     */
    private ShardingKeyInfo extractShardingKey(Method method, Object[] args, ShardingInfo shardingInfo) {
        if (args == null || args.length == 0) {
            return null;
        }

        // 获取分片键字段名（从 @Sharding 注解配置中获取）
        String shardingKeyFieldName = "id"; // 默认使用 id
        if (shardingInfo != null && shardingInfo.shardingKey != null && !shardingInfo.shardingKey.isEmpty()) {
            shardingKeyFieldName = shardingInfo.shardingKey;
        }

        // 1. 查找实体对象参数中的分片键字段
        for (Object arg : args) {
            if (arg != null) {
                ShardingKeyInfo info = extractShardingKeyFromEntity(arg, shardingKeyFieldName);
                if (info != null) {
                    return info;
                }
            }
        }

        // 2. 如果方法名包含 "ById" 或 "By" + 字段名，且只有一个参数，尝试将该参数作为分片键
        // 例如：deleteById(Long id), selectById(Long id)
        String methodName = method.getName().toLowerCase();
        if (methodName.contains("byid") || methodName.contains("by")) {
            // 如果只有一个参数，且参数类型是基本类型或包装类型，可能是ID
            if (args.length == 1 && args[0] != null) {
                Object idValue = args[0];
                Class<?> idType = idValue.getClass();
                // 检查是否是基本类型或包装类型（Long, Integer, String 等）
                if (isPrimitiveOrWrapper(idType) || idType == String.class) {
                    log.debug("从方法名和参数推断分片键: method={}, shardingKeyField={}, value={}", 
                            methodName, shardingKeyFieldName, idValue);
                    return new ShardingKeyInfo(String.valueOf(idValue), shardingKeyFieldName);
                }
            }
        }

        return null;
    }

    /**
     * 判断是否是基本类型或包装类型
     */
    private boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() ||
               clazz == Boolean.class ||
               clazz == Byte.class ||
               clazz == Character.class ||
               clazz == Short.class ||
               clazz == Integer.class ||
               clazz == Long.class ||
               clazz == Float.class ||
               clazz == Double.class;
    }

    /**
     * 从实体对象中提取分片键
     * 
     * @param entity 实体对象
     * @param shardingKeyFieldName 分片键字段名（从 @Sharding 注解配置中获取）
     * @return 分片键信息，如果找不到返回 null
     */
    private ShardingKeyInfo extractShardingKeyFromEntity(Object entity, String shardingKeyFieldName) {
        if (entity == null || shardingKeyFieldName == null || shardingKeyFieldName.isEmpty()) {
            return null;
        }

        // 使用配置的分片键字段名从实体对象中提取值
        Object value = getFieldValue(entity, shardingKeyFieldName);
        if (value != null) {
            return new ShardingKeyInfo(String.valueOf(value), shardingKeyFieldName);
        }

        return null;
    }

    /**
     * 获取字段值
     */
    private Object getFieldValue(Object obj, String fieldName) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            // 尝试通过 getter 方法
            try {
                String getterName = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
                Method getter = obj.getClass().getMethod(getterName);
                return getter.invoke(obj);
            } catch (Exception ex) {
                log.debug("无法获取字段值: {}", fieldName);
                return null;
            }
        }
    }


    /**
     * 判断是否是 Mapper 接口
     */
    private boolean isMapperInterface(Class<?> clazz) {
        // 检查是否有 @Mapper 注解
        if (clazz.isAnnotationPresent(Mapper.class)) {
            return true;
        }
        // 检查是否是 BaseMapper 的子接口
        if (BaseMapper.class.isAssignableFrom(clazz)) {
            return true;
        }
        // 检查接口名称是否以 Mapper 结尾
        if (clazz.isInterface() && clazz.getSimpleName().endsWith("Mapper")) {
            return true;
        }
        return false;
    }

    /**
     * 检查 Mapper 接口或方法是否有 @Sharding 注解
     * 
     * @param mapperClass Mapper 接口类（可能是代理类）
     * @param method 方法
     * @return 如果有 @Sharding 注解返回 true，否则返回 false
     */
    private boolean isSharding(Class<?> mapperClass, Method method) {
        // 如果 targetClass 是代理类，需要获取实际的接口类
        Class<?> actualMapperClass = mapperClass;
        if (mapperClass.isInterface()) {
            actualMapperClass = mapperClass;
        } else {
            // 获取所有接口，找到 Mapper 接口
            Class<?>[] interfaces = mapperClass.getInterfaces();
            for (Class<?> iface : interfaces) {
                if (BaseMapper.class.isAssignableFrom(iface) || 
                    iface.isAnnotationPresent(Mapper.class) ||
                    iface.getSimpleName().endsWith("Mapper")) {
                    actualMapperClass = iface;
                    break;
                }
            }
        }

        // 检查 Mapper 接口上是否有 @Sharding 注解
        if (actualMapperClass.isAnnotationPresent(Sharding.class)) {
            return true;
        }

        // 检查方法上是否有 @Sharding 注解
        // 需要从接口中获取方法，因为代理类的方法可能没有注解
        try {
            Method interfaceMethod = actualMapperClass.getMethod(method.getName(), method.getParameterTypes());
            if (interfaceMethod.isAnnotationPresent(Sharding.class)) {
                return true;
            }
        } catch (NoSuchMethodException e) {
            // 如果接口中没有找到方法，使用原方法
            if (method.isAnnotationPresent(Sharding.class)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 分片键信息
     */
    private static class ShardingKeyInfo {
        String value;

        ShardingKeyInfo(String value, String name) {
            this.value = value;
        }
    }
}

