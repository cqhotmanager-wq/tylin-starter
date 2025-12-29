package com.tylin.data.sharding.aop;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.data.sharding.annotation.Sharding;
import com.tylin.data.sharding.annotation.ShardingKey;
import com.tylin.data.sharding.annotation.ShardingTable;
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

import java.lang.reflect.*;

/**
 * 分片键 AOP 切面
 * 自动提取方法参数中的分片键并设置到上下文
 * 支持：
 * 1. 带有 @ShardingTable 注解的类或方法
 * 2. Mapper 接口方法（自动从返回类型或参数类型获取实体类）
 * 3. 支持 Reactor Context 和 ThreadLocal 两种方式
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
     * 拦截带有 @ShardingTable 注解的类或方法
     */
    @Around("@annotation(com.tylin.data.sharding.annotation.ShardingTable) || " +
            "@within(com.tylin.data.sharding.annotation.ShardingTable)")
    public Object aroundShardingTable(ProceedingJoinPoint joinPoint) throws Throwable {
        return processShardingKey(joinPoint);
    }

    /**
     * 拦截 Mapper 接口方法
     * 支持 BaseMapper 的子接口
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
        // 提取分片键值
        ShardingKeyInfo shardingKeyInfo = extractShardingKey(method, args);
        log.info("提取分片键结果: {}", shardingKeyInfo != null ? shardingKeyInfo.value : "null");

        // 获取逻辑表名
        String logicTable = getLogicTableName(method, targetClass, args);
        log.info("获取逻辑表名结果: {}", logicTable);

        if (shardingKeyInfo != null && shardingKeyInfo.value != null && logicTable != null) {
            ShardingContext.ShardingInfo context = ShardingContext.create();
            context.setShardingKey(shardingKeyInfo.value);
            context.setLogicTable(logicTable);

            log.info("========== 设置分片上下文成功: shardingKey={}, logicTable={} ==========", 
                    shardingKeyInfo.value, logicTable);
        } else {
            log.info("========== 分片键或逻辑表名为空 ==========");
            log.info("方法: {}.{}", targetClass.getSimpleName(), method.getName());
            log.info("参数数量: {}", args != null ? args.length : 0);
            log.info("shardingKeyInfo: {}", shardingKeyInfo != null ? shardingKeyInfo.value : "null");
            log.info("logicTable: {}", logicTable);
            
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
     * 提取方法参数中的分片键
     */
    private ShardingKeyInfo extractShardingKey(Method method, Object[] args) {
        Parameter[] parameters = method.getParameters();
        
        // 1. 优先查找带有 @ShardingKey 注解的参数
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            ShardingKey shardingKeyAnnotation = parameter.getAnnotation(ShardingKey.class);
            if (shardingKeyAnnotation != null && i < args.length) {
                Object value = args[i];
                if (value != null) {
                    String shardingKeyValue = String.valueOf(value);
                    String shardingKeyName = shardingKeyAnnotation.value();
                    if (shardingKeyName.isEmpty()) {
                        // 如果没有指定名称，尝试使用参数名
                        shardingKeyName = parameter.getName();
                    }
                    return new ShardingKeyInfo(shardingKeyValue, shardingKeyName);
                } else if (shardingKeyAnnotation.required()) {
                    throw new IllegalArgumentException("分片键参数不能为空: " + parameter.getName());
                }
            }
        }

        // 2. 查找实体对象参数中的分片键字段
        for (int i = 0; i < parameters.length; i++) {
            Object arg = args[i];
            if (arg != null) {
                ShardingKeyInfo info = extractShardingKeyFromEntity(arg);
                if (info != null) {
                    return info;
                }
            }
        }

        return null;
    }

    /**
     * 从实体对象中提取分片键
     */
    private ShardingKeyInfo extractShardingKeyFromEntity(Object entity) {
        if (entity == null) {
            return null;
        }

        Class<?> entityClass = entity.getClass();
        
        // 检查实体类上的 @ShardingTable 注解，获取分片键字段名
        ShardingTable shardingTable = entityClass.getAnnotation(ShardingTable.class);
        if (shardingTable == null) {
            return null;
        }

        String shardingKeyFieldName = shardingTable.shardingKey();
        if (shardingKeyFieldName.isEmpty()) {
            shardingKeyFieldName = "id"; // 默认使用 id
        }

        // 查找字段上的 @ShardingKey 注解
        Field[] fields = entityClass.getDeclaredFields();
        for (Field field : fields) {
            log.info("entity field:{}", field.getName());
            ShardingKey shardingKeyAnnotation = field.getAnnotation(ShardingKey.class);
            if (shardingKeyAnnotation != null) {
                String fieldName = shardingKeyAnnotation.value().isEmpty() ? field.getName() : shardingKeyAnnotation.value();
                Object value = getFieldValue(entity, field);
                if (value != null) {
                    return new ShardingKeyInfo(String.valueOf(value), fieldName);
                }
            }
        }

        // 如果没有找到 @ShardingKey 注解，使用配置的分片键字段名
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
     * 获取字段值（通过 Field 对象）
     */
    private Object getFieldValue(Object obj, Field field) {
        try {
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            log.debug("无法获取字段值: {}", field.getName());
            return null;
        }
    }

    /**
     * 获取逻辑表名
     */
    private String getLogicTableName(Method method, Class<?> targetClass, Object[] args) {
        // 1. 检查方法上的 @ShardingTable 注解
        ShardingTable methodAnnotation = method.getAnnotation(ShardingTable.class);
        if (methodAnnotation != null) {
            return methodAnnotation.value();
        }

        // 2. 检查类上的 @ShardingTable 注解
        ShardingTable classAnnotation = getShardingTableAnnotation(targetClass);
        if (classAnnotation != null) {
            return classAnnotation.value();
        }

        // 3. 从 Mapper 接口的泛型参数获取实体类
        Class<?> entityClass = getEntityClassFromMapper(targetClass, method);
        if (entityClass != null) {
            ShardingTable entityAnnotation = entityClass.getAnnotation(ShardingTable.class);
            if (entityAnnotation != null) {
                return entityAnnotation.value();
            }
        }

        // 4. 从方法参数中查找实体对象
        for (Object arg : args) {
            if (arg != null) {
                Class<?> argClass = arg.getClass();
                ShardingTable argAnnotation = argClass.getAnnotation(ShardingTable.class);
                if (argAnnotation != null) {
                    return argAnnotation.value();
                }
            }
        }

        // 5. 从返回类型获取实体类
        Class<?> returnType = method.getReturnType();
        if (returnType != null && returnType != Void.class && returnType != void.class) {
            ShardingTable returnAnnotation = returnType.getAnnotation(ShardingTable.class);
            if (returnAnnotation != null) {
                return returnAnnotation.value();
            }

            // 处理泛型返回类型（如 List<User>）
            Type genericReturnType = method.getGenericReturnType();
            if (genericReturnType instanceof ParameterizedType) {
                ParameterizedType pt = (ParameterizedType) genericReturnType;
                Type[] actualTypes = pt.getActualTypeArguments();
                for (Type actualType : actualTypes) {
                    if (actualType instanceof Class) {
                        Class<?> actualClass = (Class<?>) actualType;
                        ShardingTable actualAnnotation = actualClass.getAnnotation(ShardingTable.class);
                        if (actualAnnotation != null) {
                            return actualAnnotation.value();
                        }
                    }
                }
            }
        }

        return null;
    }

    /**
     * 从 Mapper 接口获取实体类
     */
    private Class<?> getEntityClassFromMapper(Class<?> mapperClass, Method method) {
        // 检查是否是 BaseMapper 的子接口
        Type[] interfaces = mapperClass.getGenericInterfaces();
        for (Type interfaceType : interfaces) {
            if (interfaceType instanceof ParameterizedType) {
                ParameterizedType pt = (ParameterizedType) interfaceType;
                Type rawType = pt.getRawType();
                if (rawType instanceof Class && BaseMapper.class.isAssignableFrom((Class<?>) rawType)) {
                    Type[] actualTypes = pt.getActualTypeArguments();
                    if (actualTypes.length > 0 && actualTypes[0] instanceof Class) {
                        return (Class<?>) actualTypes[0];
                    }
                }
            } else if (interfaceType instanceof Class) {
                Class<?> interfaceClass = (Class<?>) interfaceType;
                if (BaseMapper.class.isAssignableFrom(interfaceClass)) {
                    // 继续查找父接口
                    return getEntityClassFromMapper(interfaceClass, method);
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

