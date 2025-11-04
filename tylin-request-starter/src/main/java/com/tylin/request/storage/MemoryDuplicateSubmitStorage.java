package com.tylin.request.storage;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 内存存储实现
 * 使用 ConcurrentHashMap + 定时清理实现
 * 
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class MemoryDuplicateSubmitStorage implements DuplicateSubmitStorage {
    
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleanupExecutor;
    
    public MemoryDuplicateSubmitStorage() {
        // 创建定时清理线程，每30秒清理一次过期键
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "duplicate-submit-cleanup");
            t.setDaemon(true);
            return t;
        });
        
        // 启动定时清理任务
        this.cleanupExecutor.scheduleWithFixedDelay(this::cleanupExpiredEntries, 30, 30, TimeUnit.SECONDS);
        
        log.info("内存防重复提交存储初始化完成");
    }
    
    @Override
    public boolean exists(String key) {
        if (!StringUtils.hasText(key)) {
            return false;
        }
        
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return false;
        }
        
        // 检查是否过期
        if (entry.isExpired()) {
            cache.remove(key);
            return false;
        }
        
        return true;
    }
    
    @Override
    public void set(String key, String value, long expireSeconds) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        
        long expireTime = System.currentTimeMillis() + (expireSeconds * 1000);
        cache.put(key, new CacheEntry(value, expireTime));
    }
    
    @Override
    public void delete(String key) {
        if (StringUtils.hasText(key)) {
            cache.remove(key);
        }
    }
    
    @Override
    public void clear() {
        cache.clear();
        log.info("清空防重复提交缓存");
    }
    
    /**
     * 清理过期条目
     */
    private void cleanupExpiredEntries() {
        try {
            long now = System.currentTimeMillis();
            AtomicInteger removedCount = new AtomicInteger();
            
            cache.entrySet().removeIf(entry -> {
                if (entry.getValue().isExpired(now)) {
                    removedCount.getAndIncrement();
                    return true;
                }
                return false;
            });
            
            if (removedCount.get() > 0) {
                log.debug("清理过期防重复提交缓存条目: {} 个", removedCount);
            }
        } catch (Exception e) {
            log.error("清理过期缓存条目失败", e);
        }
    }
    
    /**
     * 获取缓存大小（用于监控）
     */
    public int size() {
        return cache.size();
    }
    
    /**
     * 关闭存储，清理资源
     */
    public void shutdown() {
        if (cleanupExecutor != null && !cleanupExecutor.isShutdown()) {
            cleanupExecutor.shutdown();
            try {
                if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                    cleanupExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                cleanupExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        cache.clear();
        log.info("内存防重复提交存储已关闭");
    }
    
    /**
     * 缓存条目
     */
    private static class CacheEntry {
        @Getter
        private final String value;
        private final long expireTime;
        
        public CacheEntry(String value, long expireTime) {
            this.value = value;
            this.expireTime = expireTime;
        }
        
        public boolean isExpired() {
            return isExpired(System.currentTimeMillis());
        }
        
        public boolean isExpired(long now) {
            return now >= expireTime;
        }

    }
}

