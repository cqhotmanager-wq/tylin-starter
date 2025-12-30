package com.tylin.data.sharding.aop;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.common.util.SnowflakeIdUtils;
import com.tylin.data.sharding.annotation.Sharding;
import com.tylin.data.sharding.context.ShardingContext;
import jakarta.annotation.Resource;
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
 * 自动提取方法参数中的 id 字段值作为分片键并设置到上下文
 * 
 * <p>特性：
 * <ul>
 *   <li>固定使用 HASH 策略进行分表路由</li>
 *   <li>固定使用 id 字段作为分片键</li>
 *   <li>通过 Mapper 接口上的 @Sharding 注解进行分表拦截和配置</li>
 * </ul>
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
        
        log.info("获取分表信息: logicTable={}, tableCount={}", 
                shardingInfo != null ? shardingInfo.logicTable : "null",
                shardingInfo != null ? shardingInfo.tableCount : 0);

        // 提取分片键值（固定使用 id 字段，可能为空，比如查询所有数据时）
        ShardingKeyInfo shardingKeyInfo = extractShardingKey(method, args);
        log.info("提取分片键结果: {}", shardingKeyInfo != null ? shardingKeyInfo.value : "null");

        // 如果分表信息存在，设置上下文
        if (shardingInfo != null && shardingInfo.logicTable != null && !shardingInfo.logicTable.isEmpty()) {
            ShardingContext.ShardingInfo context = ShardingContext.create();
            String logicTable = shardingInfo.logicTable;
            context.setLogicTable(logicTable);
            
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
            info.tableCount = shardingAnnotation.tableCount();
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
            info.tableCount = baseInfo.tableCount;
            info.templateTable = baseInfo.templateTable;
        }
        
        // 方法注解的值优先
        if (methodSharding != null) {
            if (!methodSharding.value().isEmpty()) {
                info.logicTable = methodSharding.value();
            }
            if (methodSharding.tableCount() > 0) {
                info.tableCount = methodSharding.tableCount();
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
        int tableCount;
        String templateTable;
    }

    /**
     * 提取方法参数中的分片键
     * 固定使用 "id" 字段作为分片键，使用 HASH 策略
     * 
     * @param method 方法
     * @param args 方法参数
     * @return 分片键值，如果找不到返回 null
     */
    private ShardingKeyInfo extractShardingKey(Method method, Object[] args) {
        if (args == null || args.length == 0) {
            log.debug("方法 {} 没有参数，无法提取分片键", method.getName());
            return null;
        }

        String methodName = method.getName();
        log.debug("开始提取分片键: method={}, args.length={}", methodName, args.length);

        // 1. 如果只有一个参数，且是基本类型或包装类型，直接作为分片键
        if (args.length == 1 && args[0] != null) {
            Object arg = args[0];
            Class<?> argType = arg.getClass();
            
            // 检查是否是基本类型或包装类型（Long, Integer, String 等）
            if (isPrimitiveOrWrapper(argType) || argType == String.class) {
                log.info("从单个基本类型参数提取分片键: method={}, type={}, value={}", 
                        methodName, argType.getSimpleName(), arg);
                return new ShardingKeyInfo(String.valueOf(arg));
            }
            
            // 如果是 Map 类型（MyBatis 参数映射），尝试从 Map 中获取 id
            if (arg instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> paramMap = (java.util.Map<String, Object>) arg;
                Object idValue = paramMap.get("id");
                if (idValue == null) {
                    idValue = paramMap.get("Id");
                    if (idValue == null) {
                        idValue = paramMap.get("ID");
                    }
                }
                if (idValue != null) {
                    log.info("从 Map 参数中提取分片键: method={}, value={}", methodName, idValue);
                    return new ShardingKeyInfo(String.valueOf(idValue));
                }
            }
        }

        // 2. 查找实体对象参数中的 id 字段
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg != null) {
                log.debug("检查参数[{}]: type={}", i, arg.getClass().getName());
                ShardingKeyInfo info = extractIdFromEntity(arg);
                if (info != null) {
                    log.info("从实体对象参数[{}]提取分片键: method={}, value={}", i, methodName, info.value);
                    return info;
                }
            }
        }
        log.info("无法提取分片键: method={}, args.length={}, args.types={}",
                methodName, args.length, 
                java.util.Arrays.stream(args)
                    .map(arg -> arg != null ? arg.getClass().getSimpleName() : "null")
                    .collect(java.util.stream.Collectors.joining(", ")));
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
     * 从实体对象中提取 id 字段值
     * 固定使用 "id" 字段作为分片键
     * 如果 id 为空，则使用 SnowflakeIdUtils 生成新的 ID 并赋值到实体对象
     * 
     * @param entity 实体对象
     * @return 分片键信息，如果找不到返回 null
     */
    private ShardingKeyInfo extractIdFromEntity(Object entity) {
        if (entity == null) {
            return null;
        }

        // 固定使用 id 字段从实体对象中提取值
        Object value = getFieldValue(entity, "id");
        if (value != null) {
            log.debug("从实体对象提取 id 成功: entityClass={}, value={}",
                    entity.getClass().getSimpleName(), value);
            return new ShardingKeyInfo(String.valueOf(value));
        }

        log.debug("从实体对象提取 id 失败: entityClass={}", entity.getClass().getSimpleName());
        return null;
    }

    /**
     * 获取字段值
     * 支持通过字段名和 getter 方法获取
     */
    private Object getFieldValue(Object obj, String fieldName) {
        if (obj == null || fieldName == null || fieldName.isEmpty()) {
            return null;
        }

        Class<?> clazz = obj.getClass();
        
        // 1. 尝试直接获取字段
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(obj);
            if (value != null) {
                return value;
            }
        } catch (NoSuchFieldException e) {
            // 字段不存在，继续尝试 getter 方法
        } catch (Exception e) {
            log.debug("获取字段 {} 失败: {}", fieldName, e.getMessage());
        }

        // 2. 尝试通过 getter 方法获取
        try {
            // 尝试 getXxx() 方法
            String getterName = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
            Method getter = clazz.getMethod(getterName);
            Object value = getter.invoke(obj);
            if (value != null) {
                return value;
            }
        } catch (NoSuchMethodException e) {
            // getter 方法不存在，尝试 isXxx() 方法（用于 boolean 类型）
            try {
                String getterName = "is" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
                Method getter = clazz.getMethod(getterName);
                Object value = getter.invoke(obj);
                if (value != null) {
                    return value;
                }
            } catch (Exception ex) {
                // 忽略
            }
        } catch (Exception e) {
            log.debug("调用 getter 方法获取 {} 失败: {}", fieldName, e.getMessage());
        }

        // 3. 遍历所有字段，查找匹配的字段（忽略大小写）
        try {
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                if (field.getName().equalsIgnoreCase(fieldName)) {
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    if (value != null) {
                        log.debug("通过忽略大小写匹配找到字段: {} -> {}", fieldName, field.getName());
                        return value;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("遍历字段查找 {} 失败: {}", fieldName, e.getMessage());
        }

        log.debug("无法获取字段值: class={}, field={}", clazz.getSimpleName(), fieldName);
        return null;
    }

    /**
     * 设置字段值
     * 支持通过字段名和 setter 方法设置
     * 
     * @param obj 对象
     * @param fieldName 字段名
     * @param value 字段值
     */
    private void setFieldValue(Object obj, String fieldName, Object value) {
        if (obj == null || fieldName == null || fieldName.isEmpty()) {
            return;
        }

        Class<?> clazz = obj.getClass();
        
        // 1. 尝试直接设置字段
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
            log.debug("通过字段设置值成功: class={}, field={}, value={}", 
                    clazz.getSimpleName(), fieldName, value);
            return;
        } catch (NoSuchFieldException e) {
            // 字段不存在，继续尝试 setter 方法
        } catch (Exception e) {
            log.debug("设置字段 {} 失败: {}", fieldName, e.getMessage());
        }

        // 2. 尝试通过 setter 方法设置
        try {
            String setterName = "set" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
            // 获取字段类型
            Class<?> fieldType = value != null ? value.getClass() : Object.class;
            // 尝试找到匹配的 setter 方法
            Method setter = clazz.getMethod(setterName, fieldType);
            setter.invoke(obj, value);
            log.debug("通过 setter 方法设置值成功: class={}, method={}, value={}", 
                    clazz.getSimpleName(), setterName, value);
            return;
        } catch (NoSuchMethodException e) {
            // setter 方法不存在，尝试查找兼容类型的 setter
            try {
                // 查找所有 setter 方法
                Method[] methods = clazz.getMethods();
                String setterName = "set" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
                for (Method method : methods) {
                    if (method.getName().equals(setterName) && method.getParameterCount() == 1) {
                        Class<?> paramType = method.getParameterTypes()[0];
                        // 尝试类型转换
                        if (value != null && paramType.isAssignableFrom(value.getClass())) {
                            method.invoke(obj, value);
                            log.debug("通过兼容类型 setter 方法设置值成功: class={}, method={}, value={}", 
                                    clazz.getSimpleName(), setterName, value);
                            return;
                        }
                    }
                }
            } catch (Exception ex) {
                log.debug("查找兼容类型 setter 方法失败: {}", ex.getMessage());
            }
        } catch (Exception e) {
            log.debug("调用 setter 方法设置 {} 失败: {}", fieldName, e.getMessage());
        }

        // 3. 遍历所有字段，查找匹配的字段（忽略大小写）
        try {
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                if (field.getName().equalsIgnoreCase(fieldName)) {
                    field.setAccessible(true);
                    field.set(obj, value);
                    log.debug("通过忽略大小写匹配字段设置值成功: {} -> {}, value={}", 
                            fieldName, field.getName(), value);
                    return;
                }
            }
        } catch (Exception e) {
            log.debug("遍历字段设置 {} 失败: {}", fieldName, e.getMessage());
        }

        log.warn("无法设置字段值: class={}, field={}, value={}", 
                clazz.getSimpleName(), fieldName, value);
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
     * 固定使用 id 字段，使用 HASH 策略
     */
    private static class ShardingKeyInfo {
        String value;

        ShardingKeyInfo(String value) {
            this.value = value;
        }
    }
}

