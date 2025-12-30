package com.tylin.data.sharding.interceptor;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.data.sharding.annotation.Sharding;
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

        // 获取分片上下文（应该由 AOP 切面设置）
        ShardingContext.ShardingInfo context = ShardingContext.get();
        
        // 添加详细日志
        log.info("========== 分片拦截器执行 ==========");
        log.info("MappedStatementId: {}", ms.getId());
        log.info("SQL类型: {}", ms.getSqlCommandType());
        log.info("分片上下文: {}", context != null ? 
                String.format("shardingKey=%s, logicTable=%s, physicalTable=%s", 
                        context.getShardingKey(), context.getLogicTable(), context.getPhysicalTable()) : "null");

        // 检查分片上下文是否有效
        if (context == null || context.getLogicTable() == null) {
            log.info("分片上下文为空或缺少逻辑表名，跳过SQL重写");
            log.info("context={}, logicTable={}",
                    context != null, 
                    context != null ? context.getLogicTable() : "null");
            return invocation.proceed();
        }

        // 重写 SQL
        BoundSql boundSql = ms.getBoundSql(parameter);
        String originalSql = boundSql.getSql();
        
        // 尝试从 MyBatis-Plus 的 TableInfo 获取实际表名
        String actualTableName = getActualTableName(ms, originalSql, context.getLogicTable());
        
        String rewrittenSql = originalSql;
        
        // 如果有分片键，路由到单个物理表
        if (context.getShardingKey() != null && !context.getShardingKey().isEmpty()) {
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
            
            // 根据 SQL 命令类型调用相应的重写方法
            rewrittenSql = rewriteSqlByCommandType(
                    originalSql, actualTableName, physicalTable, ms.getSqlCommandType());
        } else {
            // 没有分片键，根据 SQL 类型处理
            if (ms.getSqlCommandType() == org.apache.ibatis.mapping.SqlCommandType.SELECT) {
                // SELECT 查询：使用 UNION ALL 方式查询所有分表
                if (tableRouter != null) {
                    java.util.List<String> physicalTables = tableRouter.getAllPhysicalTables(context.getLogicTable());
                    if (!physicalTables.isEmpty()) {
                        rewrittenSql = DataSqlRewriteHelper.rewriteSelectWithUnionAll(
                                originalSql, actualTableName, physicalTables);
                        log.info("使用 UNION ALL 方式查询所有分表: logicTable={}, physicalTables={}", 
                                context.getLogicTable(), physicalTables);
                    } else {
                        log.warn("未找到逻辑表 {} 的物理表，跳过SQL重写", context.getLogicTable());
                        return invocation.proceed();
                    }
                } else {
                    log.warn("DataTableRouter 未配置，无法获取物理表列表");
                    return invocation.proceed();
                }
            } else {
                // INSERT、UPDATE、DELETE 操作必须有分片键
                log.warn("========== {} 操作缺少分片键，无法路由到具体分表 ==========", ms.getSqlCommandType());
                log.warn("logicTable={}, 操作类型={}", context.getLogicTable(), ms.getSqlCommandType());
                log.warn("提示: INSERT、UPDATE、DELETE 操作必须提供分片键才能路由到具体分表");
                return invocation.proceed();
            }
        }

        if (!originalSql.equals(rewrittenSql)) {
            String physicalTableInfo = context.getPhysicalTable() != null 
                    ? context.getPhysicalTable() 
                    : (context.getShardingKey() != null ? "多个分表(UNION ALL)" : "未知");
            log.info("SQL 重写成功: 逻辑表 {} -> {}, 原始SQL: {}, 重写后SQL: {}", 
                    context.getLogicTable(), physicalTableInfo, originalSql, rewrittenSql);
            
            // 检查是否是 UNION ALL 查询（需要复制参数映射）
            boolean isUnionAll = rewrittenSql.toUpperCase().contains("UNION ALL");
            java.util.List<org.apache.ibatis.mapping.ParameterMapping> parameterMappings = boundSql.getParameterMappings();
            
            // 如果是 UNION ALL 查询，需要为每个 SELECT 语句复制参数映射
            if (isUnionAll && parameterMappings != null && !parameterMappings.isEmpty()) {
                // 计算 UNION ALL 的数量（通过统计 "UNION ALL" 的出现次数）
                String upperSql = rewrittenSql.toUpperCase();
                int unionAllCount = 0;
                int index = 0;
                while ((index = upperSql.indexOf("UNION ALL", index)) != -1) {
                    unionAllCount++;
                    index += "UNION ALL".length();
                }
                int totalSelects = unionAllCount + 1; // UNION ALL 数量 + 1 = SELECT 语句总数
                
                log.info("检测到 UNION ALL 查询，SELECT 语句数量: {}, 原始参数映射数量: {}", 
                        totalSelects, parameterMappings.size());
                
                // 为每个 SELECT 语句复制参数映射
                java.util.List<org.apache.ibatis.mapping.ParameterMapping> expandedMappings = new java.util.ArrayList<>();
                for (int i = 0; i < totalSelects; i++) {
                    for (org.apache.ibatis.mapping.ParameterMapping mapping : parameterMappings) {
                        // 创建新的 ParameterMapping（复制原有映射）
                        org.apache.ibatis.mapping.ParameterMapping.Builder builder = new org.apache.ibatis.mapping.ParameterMapping.Builder(
                                ms.getConfiguration(),
                                mapping.getProperty(),
                                mapping.getJavaType()
                        );
                        if (mapping.getJdbcType() != null) {
                            builder.jdbcType(mapping.getJdbcType());
                        }
                        if (mapping.getJdbcTypeName() != null) {
                            builder.jdbcTypeName(mapping.getJdbcTypeName());
                        }
                        if (mapping.getMode() != null) {
                            builder.mode(mapping.getMode());
                        }
                        if (mapping.getNumericScale() != null) {
                            builder.numericScale(mapping.getNumericScale());
                        }
                        if (mapping.getResultMapId() != null) {
                            builder.resultMapId(mapping.getResultMapId());
                        }
                        if (mapping.getTypeHandler() != null) {
                            builder.typeHandler(mapping.getTypeHandler());
                        }
                        expandedMappings.add(builder.build());
                    }
                }
                
                log.info("扩展后的参数映射数量: {} (原始: {} × SELECT数量: {})", 
                        expandedMappings.size(), parameterMappings.size(), totalSelects);
                parameterMappings = expandedMappings;
            }
            
            // 创建新的 BoundSql 对象
            BoundSql newBoundSql = new BoundSql(
                    ms.getConfiguration(),
                    rewrittenSql,
                    parameterMappings,
                    parameter
            );
            
            // 复制原始 BoundSql 的附加参数（如果有）
            // 使用 MetaObject 来获取所有附加参数
            MetaObject boundSqlMetaObject = SystemMetaObject.forObject(boundSql);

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
            
            log.info("已替换 MappedStatement，准备执行 SQL: {}", rewrittenSql);
            
            // 执行 SQL 并记录结果
            try {
                Object result = invocation.proceed();
                
                // 记录执行结果
                if (ms.getSqlCommandType() == org.apache.ibatis.mapping.SqlCommandType.DELETE) {
                    if (result instanceof Integer) {
                        int affectedRows = (Integer) result;
                        log.info("DELETE 操作执行完成: 影响行数={}, 物理表={}, SQL={}", 
                                affectedRows, physicalTableInfo, rewrittenSql);
                        if (affectedRows == 0) {
                            log.warn("DELETE 操作影响行数为 0，可能原因: 1) 记录不存在 2) WHERE 条件不匹配 3) 路由到错误的表");
                        }
                    } else {
                        log.info("DELETE 操作执行完成: 返回结果={}, 物理表={}", result, physicalTableInfo);
                    }
                } else if (ms.getSqlCommandType() == org.apache.ibatis.mapping.SqlCommandType.UPDATE) {
                    if (result instanceof Integer) {
                        int affectedRows = (Integer) result;
                        log.info("UPDATE 操作执行完成: 影响行数={}, 物理表={}", affectedRows, physicalTableInfo);
                        if (affectedRows == 0) {
                            log.warn("UPDATE 操作影响行数为 0，可能原因: 1) 记录不存在 2) WHERE 条件不匹配 3) 路由到错误的表");
                        }
                    }
                }
                
                return result;
            } catch (Exception e) {
                log.error("执行重写后的 SQL 时发生异常: SQL={}, 异常={}", rewrittenSql, e.getMessage(), e);
                throw e;
            }
        } else {
            log.warn("SQL 重写失败: 逻辑表 {} 未在SQL中找到, 实际表名: {}, 原始SQL: {}", 
                    context.getLogicTable(), actualTableName, originalSql);
            log.warn("提示: 请检查逻辑表名是否与 SQL 中的表名一致");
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
     * 根据 SQL 命令类型调用相应的重写方法
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @param sqlCommandType SQL 命令类型
     * @return 重写后的 SQL
     */
    private String rewriteSqlByCommandType(String sql, String logicTable, String physicalTable, 
                                            org.apache.ibatis.mapping.SqlCommandType sqlCommandType) {
        if (sql == null || logicTable == null || physicalTable == null) {
            return sql;
        }

        switch (sqlCommandType) {
            case INSERT:
                return DataSqlRewriteHelper.rewriteInsert(sql, logicTable, physicalTable);
            case UPDATE:
                return DataSqlRewriteHelper.rewriteUpdate(sql, logicTable, physicalTable);
            case DELETE:
                return DataSqlRewriteHelper.rewriteDelete(sql, logicTable, physicalTable);
            case SELECT:
                // 检查是否是分页查询
                if (sql.toUpperCase().contains("LIMIT")) {
                    return DataSqlRewriteHelper.rewriteSelectWithPagination(sql, logicTable, physicalTable);
                } else {
                    return DataSqlRewriteHelper.rewriteSelect(sql, logicTable, physicalTable);
                }
            default:
                // 对于其他类型（如 FLUSH、UNKNOWN 等），使用通用方法
                log.debug("使用通用方法重写 SQL，命令类型: {}", sqlCommandType);
                return DataSqlRewriteHelper.rewriteTableName(sql, logicTable, physicalTable);
        }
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

