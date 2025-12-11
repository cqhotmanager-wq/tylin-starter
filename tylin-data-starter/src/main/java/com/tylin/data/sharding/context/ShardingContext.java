package com.tylin.data.sharding.context;

import lombok.Getter;
import lombok.Setter;
import reactor.util.context.Context;
import reactor.util.context.ContextView;

import java.util.Optional;

/**
 * 分片上下文
 * 基于 Reactor Context 的线程本地存储分片信息
 *
 * @author tylin
 * @since 1.0.0
 */
public class ShardingContext {

    /**
     * Reactor Context Key
     */
    public static final String SHARDING_KEY = "sharding.key";
    public static final String LOGIC_TABLE = "sharding.logic.table";
    public static final String PHYSICAL_TABLE = "sharding.physical.table";
    public static final String DB_NAME = "sharding.db.name";

    /**
     * 从 Reactor Context 获取分片键
     */
    public static Optional<String> getShardingKey(ContextView contextView) {
        return contextView.getOrEmpty(SHARDING_KEY);
    }

    /**
     * 从 Reactor Context 获取逻辑表名
     */
    public static Optional<String> getLogicTable(ContextView contextView) {
        return contextView.getOrEmpty(LOGIC_TABLE);
    }

    /**
     * 从 Reactor Context 获取物理表名
     */
    public static Optional<String> getPhysicalTable(ContextView contextView) {
        return contextView.getOrEmpty(PHYSICAL_TABLE);
    }

    /**
     * 从 Reactor Context 获取数据库名
     */
    public static Optional<String> getDbName(ContextView contextView) {
        return contextView.getOrEmpty(DB_NAME);
    }

    /**
     * 设置分片键到 Context
     */
    public static Context setShardingKey(Context context, String shardingKey) {
        return context.put(SHARDING_KEY, shardingKey);
    }

    /**
     * 设置逻辑表名到 Context
     */
    public static Context setLogicTable(Context context, String logicTable) {
        return context.put(LOGIC_TABLE, logicTable);
    }

    /**
     * 设置物理表名到 Context
     */
    public static Context setPhysicalTable(Context context, String physicalTable) {
        return context.put(PHYSICAL_TABLE, physicalTable);
    }

    /**
     * 设置数据库名到 Context
     */
    public static Context setDbName(Context context, String dbName) {
        return context.put(DB_NAME, dbName);
    }

    /**
     * 分片上下文信息（用于非响应式场景）
     */
    @Getter
    @Setter
    public static class ShardingInfo {
        private String shardingKey;
        private String logicTable;
        private String physicalTable;
        private String dbName;
    }

    /**
     * ThreadLocal 存储（用于非响应式场景）
     */
    private static final ThreadLocal<ShardingInfo> CONTEXT = new ThreadLocal<>();

    /**
     * 获取当前线程的分片上下文
     */
    public static ShardingInfo get() {
        return CONTEXT.get();
    }

    /**
     * 设置当前线程的分片上下文
     */
    public static void set(ShardingInfo info) {
        CONTEXT.set(info);
    }

    /**
     * 清除当前线程的分片上下文
     */
    public static void clear() {
        CONTEXT.remove();
    }

    /**
     * 创建分片上下文
     */
    public static ShardingInfo create() {
        ShardingInfo info = new ShardingInfo();
        set(info);
        return info;
    }
}

