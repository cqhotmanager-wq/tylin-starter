package com.tylin.data.database;

public class DataSourceContextHolder {
    public static void setDataSourceKey(String key) {
        DynamicRoutingDataSource.setCurrentDataSourceKey(key);
    }

    public static void clear() {
        DynamicRoutingDataSource.clear();
    }
}

