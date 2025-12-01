package com.tylin.common.util.thread;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 虚拟线程工具类使用示例
 * <p>
 * 本示例展示了如何使用 VirtualThreadUtils 工具类来处理各种并发场景。
 * </p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public class VirtualThreadExample {
    
    /**
     * 示例1: 创建并启动虚拟线程
     */
    public static void example1_CreateVirtualThread() {
        // 创建并启动虚拟线程
        Thread virtualThread = VirtualThreadUtils.createVirtualThread(() -> {
            System.out.println("虚拟线程执行任务: " + Thread.currentThread().getName());
        });
        
        try {
            virtualThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 示例2: 使用虚拟线程执行器
     */
    public static void example2_UseVirtualThreadExecutor() {
        ExecutorService executor = VirtualThreadUtils.newVirtualThreadExecutor("my-task");
        
        // 提交多个任务
        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("任务 " + taskId + " 在虚拟线程中执行");
                try {
                    Thread.sleep(100); // 模拟IO操作
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // 优雅关闭
        VirtualThreadUtils.shutdownGracefully(executor);
    }
    
    /**
     * 示例3: 异步执行任务
     */
    public static void example3_AsyncExecution() {
        // 异步执行任务
        CompletableFuture<Void> future = VirtualThreadUtils.runAsync(() -> {
            System.out.println("异步任务执行中...");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("异步任务完成");
        });
        
        future.join(); // 等待任务完成
    }
    
    /**
     * 示例4: 批量执行任务
     */
    public static void example4_BatchExecution() throws InterruptedException, ExecutionException {
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            final int taskId = i;
            tasks.add(() -> {
                System.out.println("执行任务: " + taskId);
                try {
                    Thread.sleep(10); // 模拟IO操作
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // 批量执行并等待所有任务完成
        VirtualThreadUtils.executeAllAndWait(tasks);
        System.out.println("所有任务完成");
    }
    
    /**
     * 示例5: 批量执行任务并收集结果
     */
    public static void example5_CollectResults() throws InterruptedException, ExecutionException {
        List<java.util.function.Supplier<String>> suppliers = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            suppliers.add(() -> {
                try {
                    Thread.sleep(100); // 模拟IO操作
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "任务 " + taskId + " 的结果";
            });
        }
        
        // 执行所有任务并收集结果
        List<String> results = VirtualThreadUtils.executeAllAndCollect(suppliers);
        results.forEach(System.out::println);
    }
    
    /**
     * 示例6: 处理大量并发请求
     */
    public static void example6_ProcessConcurrentRequests() throws InterruptedException, ExecutionException {
        List<String> requests = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            requests.add("请求-" + i);
        }
        
        // 使用虚拟线程处理大量并发请求
        List<String> responses = VirtualThreadUtils.processConcurrentRequests(
                requests,
                request -> {
                    // 模拟处理请求（如HTTP请求、数据库查询等）
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return "响应: " + request;
                }
        );
        
        System.out.println("处理了 " + responses.size() + " 个请求");
    }
    
    /**
     * 示例7: 执行任务并收集统计信息
     */
    public static void example7_CollectStats() {
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            final int taskId = i;
            tasks.add(() -> {
                try {
                    Thread.sleep(50);
                    if (taskId == 10) {
                        throw new RuntimeException("模拟任务失败");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // 执行任务并收集统计信息
        VirtualThreadUtils.VirtualThreadStats stats = VirtualThreadUtils.executeWithStats(tasks);
        System.out.println("执行统计: " + stats);
    }
    
    /**
     * 示例8: 检查当前线程是否为虚拟线程
     */
    public static void example8_CheckVirtualThread() {
        // 在普通线程中
        System.out.println("当前线程是否为虚拟线程: " + VirtualThreadUtils.isVirtualThread());
        
        // 在虚拟线程中
        VirtualThreadUtils.runAsync(() -> {
            System.out.println("在虚拟线程中，是否为虚拟线程: " + VirtualThreadUtils.isVirtualThread());
            System.out.println("虚拟线程名称: " + VirtualThreadUtils.getVirtualThreadName());
        }).join();
    }
    
    /**
     * 主方法 - 运行所有示例
     */
    public static void main(String[] args) {
        try {
            System.out.println("=== 示例1: 创建虚拟线程 ===");
            example1_CreateVirtualThread();
            
            System.out.println("\n=== 示例2: 使用虚拟线程执行器 ===");
            example2_UseVirtualThreadExecutor();
            
            System.out.println("\n=== 示例3: 异步执行任务 ===");
            example3_AsyncExecution();
            
            System.out.println("\n=== 示例4: 批量执行任务 ===");
            example4_BatchExecution();
            
            System.out.println("\n=== 示例5: 批量执行任务并收集结果 ===");
            example5_CollectResults();
            
            System.out.println("\n=== 示例6: 处理大量并发请求 ===");
            example6_ProcessConcurrentRequests();
            
            System.out.println("\n=== 示例7: 执行任务并收集统计信息 ===");
            example7_CollectStats();
            
            System.out.println("\n=== 示例8: 检查虚拟线程 ===");
            example8_CheckVirtualThread();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

