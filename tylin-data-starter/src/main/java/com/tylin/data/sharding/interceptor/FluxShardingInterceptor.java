package com.tylin.data.sharding.interceptor;

import com.tylin.data.sharding.context.ShardingContext;
import com.tylin.data.sharding.router.FluxTableRouter;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Flux 分片拦截器
 * 拦截 SQL 执行，自动重写表名
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Component
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class})
})
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class FluxShardingInterceptor implements Interceptor {

    @Autowired(required = false)
    private FluxTableRouter tableRouter;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];

        // 获取分片上下文
        ShardingContext.ShardingInfo context = ShardingContext.get();
        if (context == null || context.getShardingKey() == null || context.getLogicTable() == null) {
            return invocation.proceed();
        }

        // 路由到物理表
        Optional<String> physicalTableOpt = tableRouter != null
                ? tableRouter.route(context.getLogicTable(), context.getShardingKey())
                : Optional.empty();

        if (physicalTableOpt.isEmpty()) {
            log.warn("无法路由到物理表: logicTable={}, shardingKey={}", 
                    context.getLogicTable(), context.getShardingKey());
            return invocation.proceed();
        }

        String physicalTable = physicalTableOpt.get();
        context.setPhysicalTable(physicalTable);

        // 重写 SQL
        BoundSql boundSql = ms.getBoundSql(parameter);
        String originalSql = boundSql.getSql();
        String rewrittenSql = FluxSqlRewriteHelper.rewriteTableName(
                originalSql, context.getLogicTable(), physicalTable);

        if (!originalSql.equals(rewrittenSql)) {
            // 使用反射更新 BoundSql 的 sql 字段
            updateBoundSql(boundSql, rewrittenSql);
        }

        return invocation.proceed();
    }

    /**
     * 更新 BoundSql 的 sql 字段
     */
    private void updateBoundSql(BoundSql boundSql, String newSql) {
        try {
            java.lang.reflect.Field sqlField = BoundSql.class.getDeclaredField("sql");
            sqlField.setAccessible(true);
            sqlField.set(boundSql, newSql);
        } catch (Exception e) {
            log.warn("更新 BoundSql 失败", e);
        }
    }
}

