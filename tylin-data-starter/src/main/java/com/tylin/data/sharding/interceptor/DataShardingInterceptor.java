package com.tylin.data.sharding.interceptor;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.data.sharding.annotation.Sharding;
import com.tylin.data.sharding.annotation.ShardingKey;
import com.tylin.data.sharding.annotation.ShardingTable;
import com.tylin.data.sharding.context.ShardingContext;
import com.tylin.data.sharding.router.DataTableRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Data 分片拦截器
 * 拦截 SQL 执行，自动重写表名
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@RequiredArgsConstructor
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})
})
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class DataShardingInterceptor implements Interceptor {


    private final DataTableRouter tableRouter;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];

        // 检查 Mapper 接口或方法是否有 @Sharding 注解，如果没有则跳过分表拦截
        if (!isSharding(ms)) {
            log.info("未检测到 @Sharding 注解，跳过分表拦截: {}", ms.getId());
            return invocation.proceed();
        }

        // 获取分片上下文
        ShardingContext.ShardingInfo context = ShardingContext.get();
        
        // 如果上下文为空，尝试从参数中提取分片键和逻辑表名
        if (context == null || context.getShardingKey() == null || context.getLogicTable() == null) {
            log.info("分片上下文为空，尝试从参数中提取分片信息");
            context = extractShardingInfoFromParameter(ms, parameter);
            if (context != null) {
                ShardingContext.set(context);
            }
        }
        
        // 添加详细日志
        log.info("========== 分片拦截器执行 ==========");
        log.info("MappedStatementId: {}", ms.getId());
        log.info("SQL类型: {}", ms.getSqlCommandType());
        log.info("分片上下文: {}", context != null ? 
                String.format("shardingKey=%s, logicTable=%s, physicalTable=%s", 
                        context.getShardingKey(), context.getLogicTable(), context.getPhysicalTable()) : "null");
        
        if (context == null || context.getShardingKey() == null || context.getLogicTable() == null) {
            log.info("分片上下文为空或缺少必要信息，跳过SQL重写");
            log.info("context={}, shardingKey={}, logicTable={}",
                    context != null, 
                    context != null ? context.getShardingKey() : "null",
                    context != null ? context.getLogicTable() : "null");
            return invocation.proceed();
        }

        // 路由到物理表
        Optional<String> physicalTableOpt = tableRouter != null
                ? tableRouter.route(context.getLogicTable(), context.getShardingKey())
                : Optional.empty();

        if (physicalTableOpt.isEmpty()) {
            log.info("========== 无法路由到物理表 ==========");
            log.info("logicTable={}, shardingKey={}, tableRouter={}",
                    context.getLogicTable(), context.getShardingKey(), tableRouter != null);
            return invocation.proceed();
        }

        String physicalTable = physicalTableOpt.get();
        context.setPhysicalTable(physicalTable);

        // 重写 SQL
        BoundSql boundSql = ms.getBoundSql(parameter);
        String originalSql = boundSql.getSql();
        
        // 尝试从 MyBatis-Plus 的 TableInfo 获取实际表名
        // 因为 MyBatis-Plus 可能使用 @TableName 注解中的表名，而不是逻辑表名
        String actualTableName = getActualTableName(ms, originalSql, context.getLogicTable());
        
        String rewrittenSql = DataSqlRewriteHelper.rewriteTableName(
                originalSql, actualTableName, physicalTable);

        if (!originalSql.equals(rewrittenSql)) {
            log.info("SQL 重写成功: 逻辑表 {} -> 物理表 {}, 原始SQL: {}, 重写后SQL: {}", 
                    context.getLogicTable(), physicalTable, originalSql, rewrittenSql);
            
            // 创建新的 BoundSql 对象
            BoundSql newBoundSql = new BoundSql(
                    ms.getConfiguration(),
                    rewrittenSql,
                    boundSql.getParameterMappings(),
                    parameter
            );
            
            // 复制原始 BoundSql 的附加参数（如果有）
            // 使用 MetaObject 来获取所有附加参数
            MetaObject boundSqlMetaObject = SystemMetaObject.forObject(boundSql);
            MetaObject newBoundSqlMetaObject = SystemMetaObject.forObject(newBoundSql);
            
            // 复制 additionalParameters（如果有）
            try {
                Object additionalParams = boundSqlMetaObject.getValue("additionalParameters");
                if (additionalParams != null && additionalParams instanceof java.util.Map) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> paramsMap = (java.util.Map<String, Object>) additionalParams;
                    for (java.util.Map.Entry<String, Object> entry : paramsMap.entrySet()) {
                        newBoundSql.setAdditionalParameter(entry.getKey(), entry.getValue());
                    }
                }
            } catch (Exception e) {
                log.debug("复制 BoundSql 附加参数失败: {}", e.getMessage());
            }
            
            // 创建新的 MappedStatement，使用新的 BoundSql
            MappedStatement newMs = copyFromMappedStatement(ms, newBoundSql);
            
            // 替换 invocation 参数中的 MappedStatement
            Object[] args = invocation.getArgs();
            args[0] = newMs;
            
            log.debug("已替换 MappedStatement，新的 SQL: {}", rewrittenSql);
        } else {
            log.warn("SQL 重写失败: 逻辑表 {} 未在SQL中找到, 实际表名: {}, 原始SQL: {}", 
                    context.getLogicTable(), actualTableName, originalSql);
        }

        return invocation.proceed();
    }

    /**
     * 获取实际的表名
     * 优先使用逻辑表名，如果SQL中找不到，尝试从MyBatis-Plus的TableInfo获取
     */
    private String getActualTableName(MappedStatement ms, String sql, String logicTable) {
        // 先检查SQL中是否包含逻辑表名
        if (sql != null && sql.toLowerCase().contains(logicTable.toLowerCase())) {
            return logicTable;
        }

        // 尝试从 MyBatis-Plus 的 TableInfo 获取表名
        // 注意：MyBatis-Plus 可能使用 @TableName 注解中的表名，而不是逻辑表名
        // 如果 SQL 中找不到逻辑表名，可能需要从 TableInfo 获取实际表名
        // 但由于需要实体类，这里暂时返回逻辑表名
        // 实际使用时，如果逻辑表名和 @Table 注解中的表名不一致，需要确保它们一致
        
        log.debug("使用逻辑表名进行SQL重写: {}", logicTable);
        return logicTable;
    }

    /**
     * 从参数中提取分片信息
     * 当 AOP 没有拦截到时，在拦截器中直接提取
     */
    private ShardingContext.ShardingInfo extractShardingInfoFromParameter(MappedStatement ms, Object parameter) {
        if (parameter == null) {
            return null;
        }

        try {
            // 从 MappedStatement 的 id 中提取 Mapper 接口信息
            // 例如：com.example.mapper.UserMapper.insert -> UserMapper
            String mapperId = ms.getId();
            if (mapperId == null || !mapperId.contains(".")) {
                return null;
            }

            String[] parts = mapperId.split("\\.");
            if (parts.length < 2) {
                return null;
            }

            String mapperClassName = parts[parts.length - 2]; // UserMapper

            // 尝试加载 Mapper 接口类
            String mapperPackage = mapperId.substring(0, mapperId.lastIndexOf('.'));
            Class<?> mapperClass = Class.forName(mapperPackage + "." + mapperClassName);

            // 检查是否是 BaseMapper 的子接口
            if (!BaseMapper.class.isAssignableFrom(mapperClass)) {
                return null;
            }

            // 获取实体类（从泛型参数）
            Class<?> entityClass = getEntityClassFromMapper(mapperClass);
            if (entityClass == null) {
                return null;
            }

            // 检查实体类是否有 @ShardingTable 注解
            ShardingTable shardingTable = entityClass.getAnnotation(ShardingTable.class);
            if (shardingTable == null) {
                return null;
            }

            String logicTable = shardingTable.value();
            String shardingKeyFieldName = shardingTable.shardingKey();

            // 从参数中提取分片键值
            String shardingKey = extractShardingKeyFromParameter(parameter, entityClass, shardingKeyFieldName);
            if (shardingKey == null) {
                log.info("无法从参数中提取分片键: parameterType={}, shardingKeyField={}",
                        parameter.getClass().getName(), shardingKeyFieldName);
                return null;
            }

            // 创建分片上下文
            ShardingContext.ShardingInfo context = new ShardingContext.ShardingInfo();
            context.setLogicTable(logicTable);
            context.setShardingKey(shardingKey);

            log.info("从参数中提取分片信息成功: logicTable={}, shardingKey={}", logicTable, shardingKey);
            return context;

        } catch (Exception e) {
            log.debug("从参数中提取分片信息失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 Mapper 接口获取实体类
     */
    private Class<?> getEntityClassFromMapper(Class<?> mapperClass) {
        java.lang.reflect.Type[] interfaces = mapperClass.getGenericInterfaces();
        for (java.lang.reflect.Type interfaceType : interfaces) {
            if (interfaceType instanceof java.lang.reflect.ParameterizedType) {
                java.lang.reflect.ParameterizedType pt = (java.lang.reflect.ParameterizedType) interfaceType;
                java.lang.reflect.Type rawType = pt.getRawType();
                if (rawType instanceof Class && BaseMapper.class.isAssignableFrom((Class<?>) rawType)) {
                    java.lang.reflect.Type[] actualTypes = pt.getActualTypeArguments();
                    if (actualTypes.length > 0 && actualTypes[0] instanceof Class) {
                        return (Class<?>) actualTypes[0];
                    }
                }
            }
        }
        return null;
    }

    /**
     * 从参数对象中提取分片键值
     */
    private String extractShardingKeyFromParameter(Object parameter, Class<?> entityClass, String shardingKeyFieldName) {
        if (parameter == null) {
            return null;
        }

        // 如果参数就是实体对象
        if (entityClass.isAssignableFrom(parameter.getClass())) {
            return extractShardingKeyFromEntity(parameter, shardingKeyFieldName);
        }

        // 如果参数是 Map（MyBatis 参数映射）
        if (parameter instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> paramMap = (java.util.Map<String, Object>) parameter;
            
            // 尝试从 Map 中获取实体对象
            for (Object value : paramMap.values()) {
                if (value != null && entityClass.isAssignableFrom(value.getClass())) {
                    return extractShardingKeyFromEntity(value, shardingKeyFieldName);
                }
            }
            
            // 尝试直接从 Map 中获取分片键字段
            if (shardingKeyFieldName != null && !shardingKeyFieldName.isEmpty()) {
                Object shardingKeyValue = paramMap.get(shardingKeyFieldName);
                if (shardingKeyValue != null) {
                    return String.valueOf(shardingKeyValue);
                }
            }
        }

        return null;
    }

    /**
     * 从实体对象中提取分片键值
     */
    private String extractShardingKeyFromEntity(Object entity, String shardingKeyFieldName) {
        if (entity == null || shardingKeyFieldName == null || shardingKeyFieldName.isEmpty()) {
            return null;
        }

        try {
            // 优先查找字段上的 @ShardingKey 注解
            for (Field field : entity.getClass().getDeclaredFields()) {
                ShardingKey shardingKeyAnnotation = field.getAnnotation(ShardingKey.class);
                if (shardingKeyAnnotation != null) {
                    field.setAccessible(true);
                    Object value = field.get(entity);
                    if (value != null) {
                        return String.valueOf(value);
                    }
                }
            }

            // 如果没有找到 @ShardingKey 注解，使用配置的字段名
            Field field = entity.getClass().getDeclaredField(shardingKeyFieldName);
            field.setAccessible(true);
            Object value = field.get(entity);
            if (value != null) {
                return String.valueOf(value);
            }
        } catch (Exception e) {
            log.debug("提取分片键失败: field={}, error={}", shardingKeyFieldName, e.getMessage());
        }

        return null;
    }

    /**
     * 从现有的 MappedStatement 创建一个新的 MappedStatement，使用新的 BoundSql
     * 这是确保 MyBatis 执行新 SQL 的关键步骤
     */
    private MappedStatement copyFromMappedStatement(MappedStatement ms, BoundSql newBoundSql) {
        // 创建一个新的 SqlSource，它直接返回新的 SQL
        org.apache.ibatis.mapping.SqlSource newSqlSource = new org.apache.ibatis.mapping.SqlSource() {
            @Override
            public BoundSql getBoundSql(Object parameterObject) {
                return newBoundSql;
            }
        };
        
        // 使用 MappedStatement.Builder 创建新的 MappedStatement
        MappedStatement.Builder builder = new MappedStatement.Builder(
                ms.getConfiguration(),
                ms.getId(),
                newSqlSource,
                ms.getSqlCommandType()
        );
        
        // 复制所有属性
        builder.resource(ms.getResource());
        builder.fetchSize(ms.getFetchSize());
        builder.timeout(ms.getTimeout());
        builder.statementType(ms.getStatementType());
        builder.keyGenerator(ms.getKeyGenerator());
        if (ms.getKeyProperties() != null && ms.getKeyProperties().length > 0) {
            builder.keyProperty(String.join(",", ms.getKeyProperties()));
        }
        if (ms.getKeyColumns() != null && ms.getKeyColumns().length > 0) {
            builder.keyColumn(String.join(",", ms.getKeyColumns()));
        }
        builder.databaseId(ms.getDatabaseId());
        builder.lang(ms.getLang());
        builder.resultOrdered(ms.isResultOrdered());
        if (ms.getResultSets() != null && ms.getResultSets().length > 0) {
            builder.resultSets(String.join(",", ms.getResultSets()));
        }
        builder.resultMaps(ms.getResultMaps());
        builder.resultSetType(ms.getResultSetType());
        builder.flushCacheRequired(ms.isFlushCacheRequired());
        builder.useCache(ms.isUseCache());
        builder.cache(ms.getCache());
        
        return builder.build();
    }
    


    /**
     * 检查 Mapper 接口或方法是否有 @Sharding 注解
     * 
     * @param ms MappedStatement
     * @return 如果有 @Sharding 注解返回 true，否则返回 false
     */
    private boolean isSharding(MappedStatement ms) {
        try {
            String mapperId = ms.getId();
            if (mapperId == null || !mapperId.contains(".")) {
                return false;
            }

            // 从 mapperId 中提取 Mapper 接口类名和方法名
            // 例如：com.example.mapper.UserMapper.insert
            int lastDotIndex = mapperId.lastIndexOf('.');
            String mapperFullClassName = mapperId.substring(0, lastDotIndex);
            String methodName = mapperId.substring(lastDotIndex + 1);

            // 加载 Mapper 接口类
            Class<?> mapperClass = Class.forName(mapperFullClassName);
            
            // 优先检查 Mapper 接口上是否有 @Sharding 注解
            if (mapperClass.isAnnotationPresent(Sharding.class)) {
                log.debug("检测到 Mapper 接口 @Sharding 注解: {}", mapperFullClassName);
                return true;
            }

            // 检查方法上是否有 @Sharding 注解
            try {
                // 获取方法参数类型，以便准确匹配方法（处理重载情况）
                // 注意：这里简化处理，只检查方法名匹配的第一个方法
                // 如果需要更精确的匹配，需要从 MappedStatement 获取方法签名信息
                Method[] methods = mapperClass.getMethods();
                for (Method method : methods) {
                    if (method.getName().equals(methodName) && method.isAnnotationPresent(Sharding.class)) {
                        log.debug("检测到 Mapper 方法 @Sharding 注解: {}.{}", mapperFullClassName, methodName);
                        return true;
                    }
                }
            } catch (Exception e) {
                log.debug("检查方法注解失败: {}", e.getMessage());
            }

            return false;
        } catch (ClassNotFoundException e) {
            log.debug("无法加载 Mapper 接口类: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.debug("检查 @Sharding 注解失败: {}", e.getMessage());
            return false;
        }
    }
}

