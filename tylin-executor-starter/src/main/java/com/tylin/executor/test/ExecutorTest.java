package com.tylin.executor.test;

import com.tylin.executor.core.TaskExecutor;
import com.tylin.executor.example.SimpleTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 执行器测试类
 * 
 * <p>用于测试和验证执行器的各项功能。
 * 实现CommandLineRunner接口，在Spring Boot启动完成后自动运行。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@Slf4j
@Component
public class ExecutorTest implements CommandLineRunner {

    /**
     * 任务执行器
     */
    @Autowired
    private TaskExecutor taskExecutor;

    @Override
    public void run(String... args) throws Exception {
        log.info("开始执行器功能测试...");
        
        // 等待执行器初始化完成
        Thread.sleep(2000);
        
        try {
            // 测试基本任务提交
            testBasicTaskSubmission();
            
            // 测试异步任务
            testAsyncTask();
            
            // 测试任务统计
            testTaskStatistics();
            
            log.info("执行器功能测试完成");
            
        } catch (Exception e) {
            log.error("执行器功能测试失败", e);
        }
    }

    /**
     * 测试基本任务提交
     */
    private void testBasicTaskSubmission() throws Exception {
        log.info("=== 测试基本任务提交 ===");
        
        // 创建任务
        SimpleTask task = new SimpleTask("测试任务", 1000, "测试数据");
        
        // 提交任务
        Future<String> future = taskExecutor.submit(task);
        
        // 获取结果
        String result = future.get(5, TimeUnit.SECONDS);
        log.info("任务执行结果: {}", result);
        
        // 验证结果
        if (result != null && result.contains("测试任务")) {
            log.info("✓ 基本任务提交测试通过");
        } else {
            log.error("✗ 基本任务提交测试失败");
        }
    }

    /**
     * 测试异步任务
     */
    private void testAsyncTask() throws Exception {
        log.info("=== 测试异步任务 ===");
        
        // 创建异步任务
        SimpleTask asyncTask = new SimpleTask("异步测试任务", 800, "异步测试数据");
        
        // 提交异步任务
        CompletableFuture<String> future = taskExecutor.submitAsync(asyncTask);
        
        // 添加回调
        future.thenAccept(result -> {
            log.info("异步任务回调执行: {}", result);
        }).exceptionally(throwable -> {
            log.error("异步任务执行异常", throwable);
            return null;
        });
        
        // 等待完成
        String result = future.get(5, TimeUnit.SECONDS);
        log.info("异步任务最终结果: {}", result);
        
        // 验证结果
        if (result != null && result.contains("异步测试任务")) {
            log.info("✓ 异步任务测试通过");
        } else {
            log.error("✗ 异步任务测试失败");
        }
    }

    /**
     * 测试任务统计
     */
    private void testTaskStatistics() {
        log.info("=== 测试任务统计 ===");
        
        try {
            // 获取统计信息
            String stats = taskExecutor.getStatistics();
            log.info("执行器统计信息:\n{}", stats);
            
            // 检查执行器状态
            boolean isShutdown = taskExecutor.isShutdown();
            String executorName = taskExecutor.getExecutorName();
            
            log.info("执行器名称: {}", executorName);
            log.info("执行器是否已关闭: {}", isShutdown);
            
            if (!isShutdown && executorName != null) {
                log.info("✓ 任务统计测试通过");
            } else {
                log.error("✗ 任务统计测试失败");
            }
            
        } catch (Exception e) {
            log.error("获取任务统计信息失败", e);
        }
    }

    /**
     * 手动运行测试的方法（供外部调用）
     */
    public void runManualTest() {
        log.info("手动运行执行器测试...");
        
        try {
            testBasicTaskSubmission();
            testAsyncTask();
            testTaskStatistics();
        } catch (Exception e) {
            log.error("手动运行测试失败", e);
        }
    }
}
