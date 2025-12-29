package com.tylin.data.sharding.query;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tylin.data.sharding.context.ShardingContext;
import com.tylin.data.sharding.router.DataTableRouter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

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
     * 跨分表查询（支持分页）- 使用页码和每页大小
     *
     * @param logicTable 逻辑表名
     * @param queryFunction 查询函数（接收物理表名，返回查询结果列表）
     * @param pageNumber 页码（从1开始）
     * @param pageSize 每页大小
     * @param comparator 排序比较器
     * @param <T> 结果类型
     * @return 分页结果列表
     */
    public <T> List<T> queryAcrossTables(
            String logicTable,
            Function<String, List<T>> queryFunction,
            int pageNumber,
            int pageSize,
            Comparator<T> comparator) {

        if (tableRouter == null) {
            log.warn("DataTableRouter 未配置，无法执行跨分表查询");
            return List.of();
        }

        // 获取所有物理表
        List<String> physicalTables = tableRouter.getAllPhysicalTables(logicTable);
        if (physicalTables.isEmpty()) {
            log.warn("未找到逻辑表 {} 的分表信息", logicTable);
            return List.of();
        }

        log.info("开始跨分表查询: logicTable={}, physicalTables={}, pageNumber={}, pageSize={}", 
                logicTable, physicalTables, pageNumber, pageSize);

        // 查询所有分表的数据
        List<T> allResults = physicalTables.stream()
                .flatMap(tableName -> {
                    try {
                        ShardingContext.ShardingInfo context = ShardingContext.create();
                        context.setPhysicalTable(tableName);
                        context.setLogicTable(logicTable);
                        try {
                            List<T> results = queryFunction.apply(tableName);
                            log.debug("查询物理表 {} 返回 {} 条记录", tableName, results != null ? results.size() : 0);
                            return results != null ? results.stream() : java.util.stream.Stream.empty();
                        } finally {
                            ShardingContext.clear();
                        }
                    } catch (Exception e) {
                        log.error("查询物理表 {} 失败", tableName, e);
                        return java.util.stream.Stream.<T>empty();
                    }
                })
                .collect(Collectors.toList());

        // 排序
        if (comparator != null) {
            allResults.sort(comparator);
        }

        // 分页
        long start = (long) (pageNumber - 1) * pageSize;
        long end = Math.min(start + pageSize, allResults.size());

        List<T> pageResults = start < allResults.size() 
                ? allResults.subList((int) start, (int) end)
                : List.of();

        log.info("跨分表查询完成: logicTable={}, total={}, pageSize={}, pageNumber={}, resultSize={}", 
                logicTable, allResults.size(), pageSize, pageNumber, pageResults.size());

        return pageResults;
    }

    /**
     * 根据数据库名查询
     *
     * @param logicTable 逻辑表名
     * @param dbName 数据库名
     * @param queryFunction 查询函数
     * @param <T> 结果类型
     * @return 查询结果列表
     */
    public <T> List<T> queryByDb(
            String logicTable,
            String dbName,
            Function<String, List<T>> queryFunction) {

        if (tableRouter == null) {
            log.warn("DataTableRouter 未配置，无法执行查询");
            return List.of();
        }

        List<String> physicalTables = tableRouter.getPhysicalTablesByDb(logicTable, dbName);
        if (physicalTables.isEmpty()) {
            log.warn("未找到逻辑表 {} 数据库 {} 的分表信息", logicTable, dbName);
            return List.of();
        }

        log.info("开始根据数据库查询: logicTable={}, dbName={}, physicalTables={}", logicTable, dbName, physicalTables);

        // 查询所有分表的数据
        List<T> allResults = physicalTables.stream()
                .flatMap(tableName -> {
                    try {
                        ShardingContext.ShardingInfo context = ShardingContext.create();
                        context.setPhysicalTable(tableName);
                        context.setLogicTable(logicTable);
                        context.setDbName(dbName);
                        try {
                            List<T> results = queryFunction.apply(tableName);
                            log.debug("查询物理表 {} 返回 {} 条记录", tableName, results != null ? results.size() : 0);
                            return results != null ? results.stream() : java.util.stream.Stream.empty();
                        } finally {
                            ShardingContext.clear();
                        }
                    } catch (Exception e) {
                        log.error("查询物理表 {} 失败", tableName, e);
                        return java.util.stream.Stream.<T>empty();
                    }
                })
                .collect(Collectors.toList());

        log.info("根据数据库查询完成: logicTable={}, dbName={}, total={}", logicTable, dbName, allResults.size());

        return allResults;
    }

    /**
     * 跨分表查询并返回 MyBatis-Plus Page 对象（支持分页）
     * 
     * @param logicTable 逻辑表名
     * @param queryFunction 查询函数（接收物理表名，返回查询结果列表）
     * @param page 分页对象（包含页码、每页大小等信息）
     * @param comparator 排序比较器
     * @param <T> 结果类型
     * @return MyBatis-Plus Page 对象
     */
    public <T> IPage<T> queryAcrossTablesWithPage(
            String logicTable,
            Function<String, List<T>> queryFunction,
            IPage<T> page,
            Comparator<T> comparator) {

        if (tableRouter == null) {
            log.warn("DataTableRouter 未配置，无法执行跨分表查询");
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }

        // 获取所有物理表
        List<String> physicalTables = tableRouter.getAllPhysicalTables(logicTable);
        if (physicalTables.isEmpty()) {
            log.warn("未找到逻辑表 {} 的分表信息", logicTable);
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }

        log.info("开始跨分表查询: logicTable={}, physicalTables={}, page={}", 
                logicTable, physicalTables, page.getCurrent());

        // 查询所有分表的数据
        List<T> allResults = physicalTables.stream()
                .flatMap(tableName -> {
                    try {
                        ShardingContext.ShardingInfo context = ShardingContext.create();
                        context.setPhysicalTable(tableName);
                        context.setLogicTable(logicTable);
                        try {
                            List<T> results = queryFunction.apply(tableName);
                            log.debug("查询物理表 {} 返回 {} 条记录", tableName, results != null ? results.size() : 0);
                            return results != null ? results.stream() : java.util.stream.Stream.empty();
                        } finally {
                            ShardingContext.clear();
                        }
                    } catch (Exception e) {
                        log.error("查询物理表 {} 失败", tableName, e);
                        return java.util.stream.Stream.<T>empty();
                    }
                })
                .collect(Collectors.toList());

        // 排序
        if (comparator != null) {
            allResults.sort(comparator);
        }

        // 计算总数
        long total = allResults.size();

        // 分页
        long current = page.getCurrent();
        long size = page.getSize();
        long start = (current - 1) * size;
        long end = Math.min(start + size, total);

        List<T> pageResults = start < total 
                ? allResults.subList((int) start, (int) end)
                : List.of();

        // 创建分页结果对象
        Page<T> resultPage = new Page<>(current, size, total);
        resultPage.setRecords(pageResults);

        log.info("跨分表查询完成: logicTable={}, total={}, pageSize={}, currentPage={}, resultSize={}", 
                logicTable, total, size, current, pageResults.size());

        return resultPage;
    }

    /**
     * 跨分表查询并返回 List（不分页）
     * 
     * @param logicTable 逻辑表名
     * @param queryFunction 查询函数（接收物理表名，返回查询结果列表）
     * @param comparator 排序比较器
     * @param <T> 结果类型
     * @return 查询结果列表
     */
    public <T> List<T> queryAcrossTablesAsList(
            String logicTable,
            Function<String, List<T>> queryFunction,
            Comparator<T> comparator) {

        if (tableRouter == null) {
            log.warn("DataTableRouter 未配置，无法执行跨分表查询");
            return List.of();
        }

        // 获取所有物理表
        List<String> physicalTables = tableRouter.getAllPhysicalTables(logicTable);
        if (physicalTables.isEmpty()) {
            log.warn("未找到逻辑表 {} 的分表信息", logicTable);
            return List.of();
        }

        log.info("开始跨分表查询（不分页）: logicTable={}, physicalTables={}", logicTable, physicalTables);

        // 查询所有分表的数据
        List<T> allResults = physicalTables.stream()
                .flatMap(tableName -> {
                    try {
                        ShardingContext.ShardingInfo context = ShardingContext.create();
                        context.setPhysicalTable(tableName);
                        context.setLogicTable(logicTable);
                        try {
                            List<T> results = queryFunction.apply(tableName);
                            log.debug("查询物理表 {} 返回 {} 条记录", tableName, results != null ? results.size() : 0);
                            return results != null ? results.stream() : java.util.stream.Stream.empty();
                        } finally {
                            ShardingContext.clear();
                        }
                    } catch (Exception e) {
                        log.error("查询物理表 {} 失败", tableName, e);
                        return java.util.stream.Stream.<T>empty();
                    }
                })
                .collect(Collectors.toList());

        // 排序
        if (comparator != null) {
            allResults.sort(comparator);
        }

        log.info("跨分表查询完成（不分页）: logicTable={}, total={}", logicTable, allResults.size());

        return allResults;
    }
}

