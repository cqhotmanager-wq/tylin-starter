package com.tylin.common.util.thread;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池管理器
 */
public class ThreadPoolManager {
    private static final ConcurrentHashMap<String, ThreadPoolExecutor> threadPools = 
        new ConcurrentHashMap<>();
    
    private ThreadPoolManager() {}
    
    /**
     * 获取或创建线程池
     */
    public static ThreadPoolExecutor getThreadPool(String poolName, PoolType type) {
        return threadPools.computeIfAbsent(poolName, name -> {
            switch (type) {
                case IO_INTENSIVE:
                    return ThreadPoolUtils.createIOTaskThreadPool(name);
                case CPU_INTENSIVE:
                    return ThreadPoolUtils.createCPUTaskThreadPool(name);
                case MIXED:
                    return ThreadPoolUtils.createMixedTaskThreadPool(name);
                default:
                    return ThreadPoolUtils.createIOTaskThreadPool(name);
            }
        });
    }
    
    /**
     * 优雅关闭所有线程池
     */
    public static void shutdownAll() {
        threadPools.forEach((name, executor) -> {
            System.out.println("正在关闭线程池: " + name);
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        });
        threadPools.clear();
    }
    
    /**
     * 获取线程池状态信息
     */
    public static String getPoolStatus(String poolName) {
        ThreadPoolExecutor executor = threadPools.get(poolName);
        if (executor == null) {
            return "线程池 " + poolName + " 不存在";
        }
        
        return String.format(
            "线程池[%s]状态: 核心线程=%d, 活跃线程=%d, 最大线程=%d, 队列大小=%d, 完成任务=%d",
            poolName,
            executor.getCorePoolSize(),
            executor.getActiveCount(),
            executor.getMaximumPoolSize(),
            executor.getQueue().size(),
            executor.getCompletedTaskCount()
        );
    }
    
    public enum PoolType {
        IO_INTENSIVE,   // IO密集型
        CPU_INTENSIVE,  // CPU密集型
        MIXED           // 混合型
    }
}