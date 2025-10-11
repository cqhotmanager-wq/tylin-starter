package com.tylin.common.util.thread;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池工具类 - 根据CPU核心数动态配置
 */
public class ThreadPoolUtils {
    
    private ThreadPoolUtils() {
        // 工具类，防止实例化
    }
    
    /**
     * 获取CPU核心数
     */
    public static int getCpuCoreCount() {
        return Runtime.getRuntime().availableProcessors();
    }
    
    /**
     * 计算IO密集型任务的线程数
     * 公式: CPU核心数 * (1 + 平均等待时间/平均计算时间)
     * 通常设置为 CPU核心数 * 2
     */
    public static int getIOTaskThreadCount() {
        return Math.max(2, getCpuCoreCount() * 2);
    }
    
    /**
     * 计算CPU密集型任务的线程数
     * 公式: CPU核心数 + 1 (避免上下文切换开销)
     */
    public static int getCPUTaskThreadCount() {
        return Math.max(1, getCpuCoreCount() + 1);
    }
    
    /**
     * 计算混合型任务的线程数
     */
    public static int getMixedTaskThreadCount() {
        return Math.max(2, (int) (getCpuCoreCount() * 1.5));
    }
    
    /**
     * 创建IO密集型任务线程池
     */
    public static ThreadPoolExecutor createIOTaskThreadPool(String poolName) {
        int corePoolSize = getIOTaskThreadCount();
        int maxPoolSize = corePoolSize * 2;
        
        return new ThreadPoolExecutor(
            corePoolSize,
            maxPoolSize,
            60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1000),
            new EnhancedThreadFactory(poolName),
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
    
    /**
     * 创建CPU密集型任务线程池
     */
    public static ThreadPoolExecutor createCPUTaskThreadPool(String poolName) {
        int corePoolSize = getCPUTaskThreadCount();
        int maxPoolSize = corePoolSize;
        
        return new ThreadPoolExecutor(
            corePoolSize,
            maxPoolSize,
            0L, TimeUnit.SECONDS, // 核心线程不会超时
            new LinkedBlockingQueue<>(1000),
            new EnhancedThreadFactory(poolName),
            new ThreadPoolExecutor.AbortPolicy() // CPU任务直接拒绝
        );
    }
    
    /**
     * 创建混合型任务线程池
     */
    public static ThreadPoolExecutor createMixedTaskThreadPool(String poolName) {
        int corePoolSize = getMixedTaskThreadCount();
        int maxPoolSize = corePoolSize * 2;
        
        return new ThreadPoolExecutor(
            corePoolSize,
            maxPoolSize,
            30L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(500),
            new EnhancedThreadFactory(poolName),
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
    
    /**
     * 创建自定义线程池
     */
    public static ThreadPoolExecutor createCustomThreadPool(
            String poolName, 
            int coreMultiplier, 
            int maxMultiplier, 
            int queueCapacity) {
        
        int corePoolSize = Math.max(1, getCpuCoreCount() * coreMultiplier);
        int maxPoolSize = Math.max(corePoolSize, getCpuCoreCount() * maxMultiplier);
        
        return new ThreadPoolExecutor(
            corePoolSize,
            maxPoolSize,
            60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(queueCapacity),
            new EnhancedThreadFactory(poolName),
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}