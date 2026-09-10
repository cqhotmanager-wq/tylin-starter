package com.chunyuw.request.storage;

/**
 * 防重复提交存储接口
 * 用于抽象存储实现，支持多种存储方式
 *
 * @author chunyuw
 * @since 1.0.0
 */
public interface DuplicateSubmitStorage {

    /**
     * 检查键是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    boolean exists(String key);

    /**
     * 设置键值，带过期时间
     *
     * @param key           键
     * @param value         值
     * @param expireSeconds 过期时间（秒）
     */
    void set(String key, String value, long expireSeconds);

    /**
     * 删除键
     *
     * @param key 键
     */
    void delete(String key);

    /**
     * 清空所有键（可选实现）
     */
    default void clear() {
        // 默认不实现，子类可以覆盖
    }
}

