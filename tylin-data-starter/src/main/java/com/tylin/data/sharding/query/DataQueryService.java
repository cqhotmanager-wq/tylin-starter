package com.tylin.data.sharding.query;

import com.tylin.data.sharding.context.ShardingContext;
import com.tylin.data.sharding.router.DataTableRouter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Data 查询服务
 * 支持跨分表查询和分页
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Service
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class DataQueryService {

    @Autowired(required = false)
    private DataTableRouter tableRouter;

    /**
     * 跨分表查询（支持分页）
     *
     * @param logicTable 逻辑表名
     * @param queryFunction 查询函数（接收物理表名，返回查询结果）
     * @param pageNumber 页码（从1开始）
     * @param pageSize 每页大小
     * @param comparator 排序比较器
     * @param <T> 结果类型
     * @return Flux 流
     */
    public <T> Flux<T> queryAcrossTables(
            String logicTable,
            Function<String, List<T>> queryFunction,
            int pageNumber,
            int pageSize,
            Comparator<T> comparator) {

        if (tableRouter == null) {
            log.warn("DataTableRouter 未配置，无法执行跨分表查询");
            return Flux.empty();
        }

        // 获取所有物理表
        List<String> physicalTables = tableRouter.getAllPhysicalTables(logicTable);
        if (physicalTables.isEmpty()) {
            log.warn("未找到逻辑表 {} 的分表信息", logicTable);
            return Flux.empty();
        }

        // 为每个物理表创建查询 Flux
        List<Flux<T>> fluxes = physicalTables.stream()
                .map(tableName -> {
                    return Mono.fromCallable(() -> {
                        ShardingContext.ShardingInfo context = ShardingContext.create();
                        context.setPhysicalTable(tableName);
                        context.setLogicTable(logicTable);
                        try {
                            return queryFunction.apply(tableName);
                        } finally {
                            ShardingContext.clear();
                        }
                    }).flatMapMany(Flux::fromIterable);
                })
                .collect(java.util.stream.Collectors.toList());

        // 合并所有 Flux，排序，分页
        return Flux.merge(fluxes)
                .sort(comparator)
                .skip((long) (pageNumber - 1) * pageSize)
                .take(pageSize);
    }

    /**
     * 跨分表查询（不分页）
     *
     * @param logicTable 逻辑表名
     * @param queryFunction 查询函数
     * @param comparator 排序比较器
     * @param <T> 结果类型
     * @return Flux 流
     */
    public <T> Flux<T> queryAcrossTables(
            String logicTable,
            Function<String, List<T>> queryFunction,
            Comparator<T> comparator) {

        if (tableRouter == null) {
            log.warn("DataTableRouter 未配置，无法执行跨分表查询");
            return Flux.empty();
        }

        List<String> physicalTables = tableRouter.getAllPhysicalTables(logicTable);
        if (physicalTables.isEmpty()) {
            log.warn("未找到逻辑表 {} 的分表信息", logicTable);
            return Flux.empty();
        }

        List<Flux<T>> fluxes = physicalTables.stream()
                .map(tableName -> {
                    return Mono.fromCallable(() -> {
                        ShardingContext.ShardingInfo context = ShardingContext.create();
                        context.setPhysicalTable(tableName);
                        context.setLogicTable(logicTable);
                        try {
                            return queryFunction.apply(tableName);
                        } finally {
                            ShardingContext.clear();
                        }
                    }).flatMapMany(Flux::fromIterable);
                })
                .collect(java.util.stream.Collectors.toList());

        return Flux.merge(fluxes).sort(comparator);
    }

    /**
     * 根据数据库名查询
     *
     * @param logicTable 逻辑表名
     * @param dbName 数据库名
     * @param queryFunction 查询函数
     * @param <T> 结果类型
     * @return Flux 流
     */
    public <T> Flux<T> queryByDb(
            String logicTable,
            String dbName,
            Function<String, List<T>> queryFunction) {

        if (tableRouter == null) {
            log.warn("DataTableRouter 未配置，无法执行查询");
            return Flux.empty();
        }

        List<String> physicalTables = tableRouter.getPhysicalTablesByDb(logicTable, dbName);
        if (physicalTables.isEmpty()) {
            log.warn("未找到逻辑表 {} 数据库 {} 的分表信息", logicTable, dbName);
            return Flux.empty();
        }

        List<Flux<T>> fluxes = physicalTables.stream()
                .map(tableName -> {
                    return Mono.fromCallable(() -> {
                        ShardingContext.ShardingInfo context = ShardingContext.create();
                        context.setPhysicalTable(tableName);
                        context.setLogicTable(logicTable);
                        context.setDbName(dbName);
                        try {
                            return queryFunction.apply(tableName);
                        } finally {
                            ShardingContext.clear();
                        }
                    }).flatMapMany(Flux::fromIterable);
                })
                .collect(java.util.stream.Collectors.toList());

        return Flux.merge(fluxes);
    }
}

