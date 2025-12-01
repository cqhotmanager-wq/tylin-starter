package com.tylin.common.util.thread;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 虚拟线程工具类
 * <p>
 * 虚拟线程（Virtual Threads）是 JDK 21 引入的轻量级线程，适合大量并发、IO密集型任务。
 * 虚拟线程由 JVM 管理，可以创建数百万个而不会消耗大量系统资源。
 * </p>
 * <p>
 * 使用场景：
 * <ul>
 *   <li>大量并发IO操作（网络请求、文件读写、数据库查询）</li>
 *   <li>需要处理大量短时任务</li>
 *   <li>需要高并发但不需要大量平台线程的场景</li>
 * </ul>
 * </p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public class VirtualThreadUtils {
    
    private VirtualThreadUtils() {
        // 工具类，防止实例化
    }
    
    /**
     * 创建虚拟线程执行器服务
     * <p>
     * 使用虚拟线程执行器可以自动为每个任务创建虚拟线程，无需手动管理线程生命周期。
     * 执行器关闭时会等待所有任务完成。
     * </p>
     * 
     * @return 虚拟线程执行器服务
     */
    public static ExecutorService newVirtualThreadExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
    
    /**
     * 创建带名称前缀的虚拟线程执行器服务
     * 
     * @param namePrefix 线程名称前缀
     * @return 虚拟线程执行器服务
     */
    public static ExecutorService newVirtualThreadExecutor(String namePrefix) {
        ThreadFactory factory = Thread.ofVirtual()
                .name(namePrefix, 0)
                .factory();
        return Executors.newThreadPerTaskExecutor(factory);
    }
    
    /**
     * 创建虚拟线程
     * 
     * @param task 要执行的任务
     * @return 虚拟线程实例
     */
    public static Thread createVirtualThread(Runnable task) {
        return Thread.ofVirtual().start(task);
    }
    
    /**
     * 创建带名称的虚拟线程
     * 
     * @param name 线程名称
     * @param task 要执行的任务
     * @return 虚拟线程实例
     */
    public static Thread createVirtualThread(String name, Runnable task) {
        return Thread.ofVirtual().name(name).start(task);
    }
    
    /**
     * 创建未启动的虚拟线程
     * 
     * @param task 要执行的任务
     * @return 未启动的虚拟线程实例
     */
    public static Thread ofVirtual(Runnable task) {
        return Thread.ofVirtual().unstarted(task);
    }
    
    /**
     * 创建带名称的未启动虚拟线程
     * 
     * @param name 线程名称
     * @param task 要执行的任务
     * @return 未启动的虚拟线程实例
     */
    public static Thread ofVirtual(String name, Runnable task) {
        return Thread.ofVirtual().name(name).unstarted(task);
    }
    
    /**
     * 异步执行任务（使用虚拟线程）
     * 
     * @param task 要执行的任务
     * @return CompletableFuture，表示异步任务的结果
     */
    public static CompletableFuture<Void> runAsync(Runnable task) {
        return CompletableFuture.runAsync(task, newVirtualThreadExecutor());
    }
    
    /**
     * 异步执行任务并返回结果（使用虚拟线程）
     * 
     * @param supplier 提供结果的函数
     * @param <T> 结果类型
     * @return CompletableFuture，表示异步任务的结果
     */
    public static <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, newVirtualThreadExecutor());
    }
    
    /**
     * 批量执行任务（使用虚拟线程）
     * 
     * @param tasks 任务列表
     * @return 所有任务的 CompletableFuture 列表
     */
    public static List<CompletableFuture<Void>> executeAll(List<Runnable> tasks) {
        ExecutorService executor = newVirtualThreadExecutor();
        try {
            return tasks.stream()
                    .map(task -> CompletableFuture.runAsync(task, executor))
                    .collect(Collectors.toList());
        } finally {
            executor.shutdown();
        }
    }
    
    /**
     * 批量执行任务并等待所有任务完成
     * 
     * @param tasks 任务列表
     * @param timeout 超时时间
     * @param unit 时间单位
     * @throws TimeoutException 如果超时
     * @throws InterruptedException 如果被中断
     * @throws ExecutionException 如果任务执行失败
     */
    public static void executeAllAndWait(List<Runnable> tasks, long timeout, TimeUnit unit) 
            throws TimeoutException, InterruptedException, ExecutionException {
        ExecutorService executor = newVirtualThreadExecutor();
        try {
            List<CompletableFuture<Void>> futures = tasks.stream()
                    .map(task -> CompletableFuture.runAsync(task, executor))
                    .collect(Collectors.toList());
            
            CompletableFuture<Void> allTasks = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0]));
            
            allTasks.get(timeout, unit);
        } finally {
            executor.shutdown();
        }
    }
    
    /**
     * 批量执行任务并等待所有任务完成（无超时）
     * 
     * @param tasks 任务列表
     * @throws InterruptedException 如果被中断
     * @throws ExecutionException 如果任务执行失败
     */
    public static void executeAllAndWait(List<Runnable> tasks) throws InterruptedException, ExecutionException {
        try {
            executeAllAndWait(tasks, Long.MAX_VALUE, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            // 不会发生，因为超时时间设置为最大值
        }
    }
    
    /**
     * 并行执行多个任务并收集结果
     * 
     * @param suppliers 提供结果的函数列表
     * @param <T> 结果类型
     * @return 所有任务的结果列表
     * @throws InterruptedException 如果被中断
     * @throws ExecutionException 如果任务执行失败
     */
    public static <T> List<T> executeAllAndCollect(List<Supplier<T>> suppliers) 
            throws InterruptedException, ExecutionException {
        ExecutorService executor = newVirtualThreadExecutor();
        try {
            List<CompletableFuture<T>> futures = suppliers.stream()
                    .map(supplier -> CompletableFuture.supplyAsync(supplier, executor))
                    .collect(Collectors.toList());
            
            CompletableFuture<Void> allTasks = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0]));
            
            allTasks.get(); // 等待所有任务完成
            
            return futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
        } finally {
            executor.shutdown();
        }
    }
    
    /**
     * 使用虚拟线程执行器执行任务流
     * 
     * @param tasks 任务流
     * @return 所有任务的 CompletableFuture 列表
     */
    public static List<CompletableFuture<Void>> executeStream(Stream<Runnable> tasks) {
        ExecutorService executor = newVirtualThreadExecutor();
        try {
            List<CompletableFuture<Void>> futures = tasks.map(task -> CompletableFuture.runAsync(task, executor))
                    .collect(Collectors.toList());
            return futures;
        } finally {
            executor.shutdown();
        }
    }
    
    /**
     * 创建虚拟线程构建器（用于自定义配置）
     * 
     * @return 虚拟线程构建器
     */
    public static Thread.Builder.OfVirtual virtualThreadBuilder() {
        return Thread.ofVirtual();
    }
    
    /**
     * 创建带名称前缀的虚拟线程构建器
     * 
     * @param namePrefix 名称前缀
     * @param startIndex 起始索引
     * @return 虚拟线程构建器
     */
    public static Thread.Builder.OfVirtual virtualThreadBuilder(String namePrefix, int startIndex) {
        return Thread.ofVirtual().name(namePrefix, startIndex);
    }
    
    /**
     * 在虚拟线程中执行阻塞操作
     * <p>
     * 虚拟线程在阻塞时会自动释放底层平台线程，允许其他虚拟线程使用。
     * 这使得可以创建大量虚拟线程来处理IO密集型任务。
     * </p>
     * 
     * @param task 阻塞任务
     * @return CompletableFuture，表示异步任务的结果
     */
    public static CompletableFuture<Void> executeBlocking(Runnable task) {
        return CompletableFuture.runAsync(() -> {
            try {
                task.run();
            } catch (Exception e) {
                throw new RuntimeException("虚拟线程执行阻塞任务失败", e);
            }
        }, newVirtualThreadExecutor());
    }
    
    /**
     * 在虚拟线程中执行阻塞操作并返回结果
     * 
     * @param supplier 提供结果的阻塞函数
     * @param <T> 结果类型
     * @return CompletableFuture，表示异步任务的结果
     */
    public static <T> CompletableFuture<T> executeBlocking(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return supplier.get();
            } catch (Exception e) {
                throw new RuntimeException("虚拟线程执行阻塞任务失败", e);
            }
        }, newVirtualThreadExecutor());
    }
    
    /**
     * 使用虚拟线程执行器处理大量并发请求
     * <p>
     * 适用于需要处理大量并发请求的场景，如HTTP请求处理、数据库查询等。
     * </p>
     * 
     * @param requests 请求列表
     * @param processor 请求处理器
     * @param <T> 请求类型
     * @param <R> 响应类型
     * @return 所有请求的响应列表
     * @throws InterruptedException 如果被中断
     * @throws ExecutionException 如果任务执行失败
     */
    public static <T, R> List<R> processConcurrentRequests(
            List<T> requests, 
            java.util.function.Function<T, R> processor) 
            throws InterruptedException, ExecutionException {
        ExecutorService executor = newVirtualThreadExecutor();
        try {
            List<CompletableFuture<R>> futures = requests.stream()
                    .map(request -> CompletableFuture.supplyAsync(
                            () -> processor.apply(request), executor))
                    .collect(Collectors.toList());
            
            CompletableFuture<Void> allTasks = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0]));
            
            allTasks.get(); // 等待所有任务完成
            
            return futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
        } finally {
            executor.shutdown();
        }
    }
    
    /**
     * 检查当前线程是否为虚拟线程
     * 
     * @return 如果是虚拟线程返回 true，否则返回 false
     */
    public static boolean isVirtualThread() {
        return Thread.currentThread().isVirtual();
    }
    
    /**
     * 获取当前虚拟线程的名称
     * 
     * @return 线程名称，如果不是虚拟线程则返回 null
     */
    public static String getVirtualThreadName() {
        Thread currentThread = Thread.currentThread();
        if (currentThread.isVirtual()) {
            return currentThread.getName();
        }
        return null;
    }
    
    /**
     * 虚拟线程执行器统计信息
     */
    public static class VirtualThreadStats {
        private final int totalTasks;
        private final int completedTasks;
        private final int failedTasks;
        private final long executionTimeMs;
        
        public VirtualThreadStats(int totalTasks, int completedTasks, int failedTasks, long executionTimeMs) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.failedTasks = failedTasks;
            this.executionTimeMs = executionTimeMs;
        }
        
        public int getTotalTasks() {
            return totalTasks;
        }
        
        public int getCompletedTasks() {
            return completedTasks;
        }
        
        public int getFailedTasks() {
            return failedTasks;
        }
        
        public long getExecutionTimeMs() {
            return executionTimeMs;
        }
        
        public double getSuccessRate() {
            return totalTasks > 0 ? (double) completedTasks / totalTasks : 0.0;
        }
        
        @Override
        public String toString() {
            return String.format(
                    "VirtualThreadStats{total=%d, completed=%d, failed=%d, time=%dms, successRate=%.2f%%}",
                    totalTasks, completedTasks, failedTasks, executionTimeMs, getSuccessRate() * 100);
        }
    }
    
    /**
     * 执行任务并收集统计信息
     * 
     * @param tasks 任务列表
     * @return 执行统计信息
     */
    public static VirtualThreadStats executeWithStats(List<Runnable> tasks) {
        long startTime = System.currentTimeMillis();
        AtomicInteger completed = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);
        
        ExecutorService executor = newVirtualThreadExecutor();
        try {
            List<CompletableFuture<Void>> futures = tasks.stream()
                    .map(task -> CompletableFuture.runAsync(() -> {
                        try {
                            task.run();
                            completed.incrementAndGet();
                        } catch (Exception e) {
                            failed.incrementAndGet();
                            throw new RuntimeException(e);
                        }
                    }, executor))
                    .collect(Collectors.toList());
            
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } catch (Exception e) {
            // 统计失败的任务
            failed.addAndGet(tasks.size() - completed.get() - failed.get());
        } finally {
            executor.shutdown();
        }
        
        long executionTime = System.currentTimeMillis() - startTime;
        return new VirtualThreadStats(
                tasks.size(),
                completed.get(),
                failed.get(),
                executionTime
        );
    }
    
    /**
     * 优雅关闭虚拟线程执行器
     * 
     * @param executor 执行器服务
     * @param timeout 超时时间
     * @param unit 时间单位
     * @return 是否成功关闭
     */
    public static boolean shutdownGracefully(ExecutorService executor, long timeout, TimeUnit unit) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(timeout, unit)) {
                executor.shutdownNow();
                return executor.awaitTermination(timeout, unit);
            }
            return true;
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            return false;
        }
    }
    
    /**
     * 优雅关闭虚拟线程执行器（默认超时60秒）
     * 
     * @param executor 执行器服务
     * @return 是否成功关闭
     */
    public static boolean shutdownGracefully(ExecutorService executor) {
        return shutdownGracefully(executor, 60, TimeUnit.SECONDS);
    }
}

