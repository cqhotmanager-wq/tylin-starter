package com.chunyuw.common.enums;

/**
 * 数据源类型枚举
 * 用于标识不同的数据源类型，支持主从数据库架构
 * 在读写分离场景下，可以指定使用主库或从库
 *
 * @author reagan
 */
public enum DataSourceType {
    /**
     * 主库
     * 用于写操作和重要的读操作，数据一致性要求高
     */
    MASTER,

    /**
     * 从库
     * 用于读操作，分担主库压力，可能存在数据延迟
     */
    SLAVE
}
