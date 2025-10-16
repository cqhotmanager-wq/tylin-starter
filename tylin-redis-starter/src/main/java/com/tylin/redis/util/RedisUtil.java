package com.tylin.redis.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.redis.config.RedisProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 * 提供缓存穿透、缓存击穿、缓存雪崩的解决方案
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final RedisProperties redisProperties;

    // 空值标识
    private static final String NULL_VALUE = "NULL_VALUE";
    
    // 分布式锁前缀
    private static final String LOCK_PREFIX = "lock:";

    /**
     * 设置缓存
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public boolean set(String key, Object value) {
        return set(key, value, redisProperties.getDefaultExpireTime());
    }

    /**
     * 设置缓存（带过期时间）
     *
     * @param key        键
     * @param value      值
     * @param expireTime 过期时间
     * @return 是否成功
     */
    public boolean set(String key, Object value, Duration expireTime) {
        try {
            if (value == null) {
                return false;
            }
            
            String jsonValue = objectMapper.writeValueAsString(value);
            
            // 缓存雪崩保护：添加随机过期时间
            Duration finalExpireTime = addRandomExpireTime(expireTime);
            
            redisTemplate.opsForValue().set(key, jsonValue, finalExpireTime);
            return true;
        } catch (JsonProcessingException e) {
            log.error("Redis设置缓存失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 获取缓存
     *
     * @param key   键
     * @param clazz 值类型
     * @param <T>   泛型
     * @return 值
     */
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                return null;
            }
            
            // 检查是否为空值标识
            if (NULL_VALUE.equals(value)) {
                return null;
            }
            
            return objectMapper.readValue(value.toString(), clazz);
        } catch (JsonProcessingException e) {
            log.error("Redis获取缓存失败，key: {}", key, e);
            return null;
        }
    }

    /**
     * 获取缓存（解决缓存穿透）
     *
     * @param key           键
     * @param clazz         值类型
     * @param dataLoader    数据加载器
     * @param <T>           泛型
     * @return 值
     */
    public <T> T getWithPenetrationProtection(String key, Class<T> clazz, DataLoader<T> dataLoader) {
        if (!redisProperties.getCachePenetrationProtection().isEnabled()) {
            return getWithDataLoader(key, clazz, dataLoader);
        }

        try {
            // 先从缓存获取
            T value = get(key, clazz);
            if (value != null) {
                return value;
            }

            // 缓存未命中，从数据源加载
            value = dataLoader.load();
            
            if (value != null) {
                // 有数据，正常缓存
                set(key, value);
            } else {
                // 无数据，缓存空值防止缓存穿透
                setNullValue(key);
            }
            
            return value;
        } catch (Exception e) {
            log.error("Redis获取缓存失败（防穿透），key: {}", key, e);
            return null;
        }
    }

    /**
     * 获取缓存（解决缓存击穿）
     *
     * @param key           键
     * @param clazz         值类型
     * @param dataLoader    数据加载器
     * @param <T>           泛型
     * @return 值
     */
    public <T> T getWithBreakdownProtection(String key, Class<T> clazz, DataLoader<T> dataLoader) {
        if (!redisProperties.getCacheBreakdownProtection().isEnabled()) {
            return getWithDataLoader(key, clazz, dataLoader);
        }

        String lockKey = LOCK_PREFIX + key;
        
        try {
            // 先从缓存获取
            T value = get(key, clazz);
            if (value != null) {
                return value;
            }

            // 尝试获取分布式锁
            if (tryLock(lockKey)) {
                try {
                    // 双重检查
                    value = get(key, clazz);
                    if (value != null) {
                        return value;
                    }

                    // 从数据源加载
                    value = dataLoader.load();
                    
                    if (value != null) {
                        set(key, value);
                    } else {
                        setNullValue(key);
                    }
                    
                    return value;
                } finally {
                    releaseLock(lockKey);
                }
            } else {
                // 获取锁失败，等待一段时间后重试
                Thread.sleep(100);
                return get(key, clazz);
            }
        } catch (Exception e) {
            log.error("Redis获取缓存失败（防击穿），key: {}", key, e);
            return null;
        }
    }

    /**
     * 获取缓存（解决缓存穿透和击穿）
     *
     * @param key           键
     * @param clazz         值类型
     * @param dataLoader    数据加载器
     * @param <T>           泛型
     * @return 值
     */
    public <T> T getWithFullProtection(String key, Class<T> clazz, DataLoader<T> dataLoader) {
        if (!redisProperties.getCachePenetrationProtection().isEnabled() && 
            !redisProperties.getCacheBreakdownProtection().isEnabled()) {
            return getWithDataLoader(key, clazz, dataLoader);
        }

        String lockKey = LOCK_PREFIX + key;
        
        try {
            // 先从缓存获取
            T value = get(key, clazz);
            if (value != null) {
                return value;
            }

            // 尝试获取分布式锁
            if (tryLock(lockKey)) {
                try {
                    // 双重检查
                    value = get(key, clazz);
                    if (value != null) {
                        return value;
                    }

                    // 从数据源加载
                    value = dataLoader.load();
                    
                    if (value != null) {
                        set(key, value);
                    } else {
                        setNullValue(key);
                    }
                    
                    return value;
                } finally {
                    releaseLock(lockKey);
                }
            } else {
                // 获取锁失败，等待一段时间后重试
                Thread.sleep(100);
                return get(key, clazz);
            }
        } catch (Exception e) {
            log.error("Redis获取缓存失败（全保护），key: {}", key, e);
            return null;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 键
     * @return 是否成功
     */
    public boolean delete(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.delete(key));
        } catch (Exception e) {
            log.error("Redis删除缓存失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 键集合
     * @return 删除的数量
     */
    public long delete(Collection<String> keys) {
        try {
            Long count = redisTemplate.delete(keys);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Redis批量删除缓存失败，keys: {}", keys, e);
            return 0;
        }
    }

    /**
     * 判断键是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    public boolean exists(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("Redis判断键是否存在失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 设置过期时间
     *
     * @param key        键
     * @param expireTime 过期时间
     * @return 是否成功
     */
    public boolean expire(String key, Duration expireTime) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, expireTime));
        } catch (Exception e) {
            log.error("Redis设置过期时间失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 获取过期时间
     *
     * @param key 键
     * @return 过期时间（秒）
     */
    public long getExpire(String key) {
        try {
            Long expire = redisTemplate.getExpire(key);
            return expire != null ? expire : -1;
        } catch (Exception e) {
            log.error("Redis获取过期时间失败，key: {}", key, e);
            return -1;
        }
    }

    /**
     * 使用数据加载器获取数据
     */
    private <T> T getWithDataLoader(String key, Class<T> clazz, DataLoader<T> dataLoader) {
        try {
            T value = get(key, clazz);
            if (value != null) {
                return value;
            }

            value = dataLoader.load();
            if (value != null) {
                set(key, value);
            }
            
            return value;
        } catch (Exception e) {
            log.error("Redis获取缓存失败，key: {}", key, e);
            return null;
        }
    }

    /**
     * 设置空值缓存
     */
    private void setNullValue(String key) {
        Duration expireTime = redisProperties.getCachePenetrationProtection().getNullValueExpireTime();
        redisTemplate.opsForValue().set(key, NULL_VALUE, expireTime);
    }

    /**
     * 添加随机过期时间（防止缓存雪崩）
     */
    private Duration addRandomExpireTime(Duration baseExpireTime) {
        if (!redisProperties.getCacheAvalancheProtection().isEnabled()) {
            return baseExpireTime;
        }

        Duration randomRange = redisProperties.getCacheAvalancheProtection().getRandomExpireRange();
        long randomSeconds = (long) (Math.random() * randomRange.getSeconds());
        
        return baseExpireTime.plusSeconds(randomSeconds);
    }

    /**
     * 尝试获取分布式锁
     */
    private boolean tryLock(String lockKey) {
        try {
            String lockValue = UUID.randomUUID().toString();
            Duration lockExpireTime = redisProperties.getCacheBreakdownProtection().getLockExpireTime();
            Duration lockTimeout = redisProperties.getCacheBreakdownProtection().getLockTimeout();
            
            long startTime = System.currentTimeMillis();
            
            while (System.currentTimeMillis() - startTime < lockTimeout.toMillis()) {
                Boolean result = redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, lockExpireTime);
                if (Boolean.TRUE.equals(result)) {
                    return true;
                }
                
                Thread.sleep(50);
            }
            
            return false;
        } catch (Exception e) {
            log.error("Redis获取分布式锁失败，lockKey: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 释放分布式锁
     */
    private void releaseLock(String lockKey) {
        try {
            redisTemplate.delete(lockKey);
        } catch (Exception e) {
            log.error("Redis释放分布式锁失败，lockKey: {}", lockKey, e);
        }
    }

    /**
     * 数据加载器接口
     */
    @FunctionalInterface
    public interface DataLoader<T> {
        T load() throws Exception;
    }
}
