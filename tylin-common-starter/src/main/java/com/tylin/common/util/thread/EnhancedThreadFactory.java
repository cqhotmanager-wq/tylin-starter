package com.tylin.common.util.thread;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 增强版线程工厂
 */
public class EnhancedThreadFactory implements ThreadFactory {
    private final AtomicInteger threadNumber = new AtomicInteger(1);
    private final String namePrefix;
    private final boolean daemon;
    private final int priority;
    private final ThreadGroup group;
    private final AtomicLong createdThreads = new AtomicLong(0);
    private final AtomicLong aliveThreads = new AtomicLong(0);
    
    public EnhancedThreadFactory(String poolName) {
        this(poolName, false, Thread.NORM_PRIORITY);
    }
    
    public EnhancedThreadFactory(String poolName, boolean daemon, int priority) {
        SecurityManager securityManager = System.getSecurityManager();
        this.group = (securityManager != null) ? securityManager.getThreadGroup() : 
                      Thread.currentThread().getThreadGroup();
        this.namePrefix = poolName + "-thread-";
        this.daemon = daemon;
        this.priority = priority;
    }
    
    @Override
    public Thread newThread(Runnable r) {
        Thread thread = new Thread(group, r, namePrefix + threadNumber.getAndIncrement(), 0);
        
        thread.setDaemon(daemon);
        thread.setPriority(priority);
        createdThreads.incrementAndGet();
        
        // 包装Runnable来统计存活线程数
        thread = new Thread(group, new RunnableWrapper(r, aliveThreads), 
                           thread.getName(), thread.getStackTrace().length);
        thread.setDaemon(daemon);
        thread.setPriority(priority);
        
        // 设置异常处理器
        thread.setUncaughtExceptionHandler((t, e) -> {
            System.err.println("线程 " + t.getName() + " 发生未捕获异常: " + e.getMessage());
        });
        
        return thread;
    }
    
    /**
     * 获取创建的线程总数
     */
    public long getCreatedThreads() {
        return createdThreads.get();
    }
    
    /**
     * 获取当前存活的线程数
     */
    public long getAliveThreads() {
        return aliveThreads.get();
    }
    
    /**
     * 包装Runnable来统计线程存活状态
     */
    private static class RunnableWrapper implements Runnable {
        private final Runnable task;
        private final AtomicLong aliveCounter;
        
        public RunnableWrapper(Runnable task, AtomicLong aliveCounter) {
            this.task = task;
            this.aliveCounter = aliveCounter;
        }
        
        @Override
        public void run() {
            aliveCounter.incrementAndGet();
            try {
                task.run();
            } finally {
                aliveCounter.decrementAndGet();
            }
        }
    }
}