package com.tylin.data.database;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * 动态路由数据源
 * 继承自Spring的AbstractRoutingDataSource，实现动态数据源切换功能
 * 通过ThreadLocal存储当前线程使用的数据源标识，支持多线程环境下的数据源隔离
 * 
 * @author reagan
 */
public class DynamicRoutingDataSource extends AbstractRoutingDataSource {

    /**
     * 数据源上下文持有者
     * 使用ThreadLocal存储当前线程的数据源标识，确保线程安全
     */
    private static final ThreadLocal<String> contextHolder = new ThreadLocal<>();

    /**
     * 当前活跃的数据源标识
     * 作为默认数据源使用
     */
    private String activeDataSourceKey;

    /**
     * 设置活跃的数据源标识
     * 
     * @param key 数据源标识
     */
    public void setActiveDataSourceKey(String key) {
        this.activeDataSourceKey = key;
        setCurrentDataSourceKey(key);
    }

    /**
     * 设置当前线程的数据源标识
     * 
     * @param key 数据源标识
     */
    public static void setCurrentDataSourceKey(String key) {
        contextHolder.set(key);
    }

    /**
     * 清除当前线程的数据源标识
     * 防止内存泄漏
     */
    public static void clear() {
        contextHolder.remove();
    }

    /**
     * 确定当前查找的数据源标识
     * 优先使用ThreadLocal中的数据源标识，如果为空则使用默认的活跃数据源
     * 
     * @return 数据源标识
     */
    @Override
    protected Object determineCurrentLookupKey() {
        String key = contextHolder.get();
        return key != null ? key : activeDataSourceKey;
    }
}

