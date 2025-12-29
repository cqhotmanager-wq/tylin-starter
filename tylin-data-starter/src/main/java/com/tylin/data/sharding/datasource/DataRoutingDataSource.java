package com.tylin.data.sharding.datasource;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import java.util.Map;

/**
 * Data 路由数据源
 * 支持读写分离
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class DataRoutingDataSource extends AbstractRoutingDataSource {

    /**
     * 数据源类型：read（读）、write（写）
     */
    private static final ThreadLocal<String> DATA_SOURCE_TYPE = new ThreadLocal<>();

    /**
     * 设置数据源类型
     */
    public static void setDataSourceType(String type) {
        DATA_SOURCE_TYPE.set(type);
    }

    /**
     * 清除数据源类型
     */
    public static void clearDataSourceType() {
        DATA_SOURCE_TYPE.remove();
    }

    /**
     * 获取当前数据源类型
     */
    public static String getDataSourceType() {
        return DATA_SOURCE_TYPE.get();
    }

    public DataRoutingDataSource() {
        setLenientFallback(false);
    }

    public DataRoutingDataSource(Map<Object, Object> targetDataSources, Object defaultTargetDataSource) {
        super();
        setTargetDataSources(targetDataSources);
        setDefaultTargetDataSource(defaultTargetDataSource);
        afterPropertiesSet();
    }

    @Override
    protected Object determineCurrentLookupKey() {
        String type = DATA_SOURCE_TYPE.get();
        if (type == null) {
            // 默认使用写数据源
            return "write";
        }
        return type;
    }
}

