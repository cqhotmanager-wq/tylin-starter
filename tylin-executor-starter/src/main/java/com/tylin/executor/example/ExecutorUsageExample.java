package com.tylin.executor.example;

import com.tylin.executor.core.TaskExecutor;
import com.tylin.executor.disruptor.TaskType;
import com.tylin.executor.task.Task;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 执行器使用示例
 * 
 * <p>演示如何使用TaskExecutor来提交和执行各种类型的任务。
 * 包括单个任务、批量任务、异步任务等不同使用场景。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@Slf4j
@Component
public class ExecutorUsageExample {

    /**
     * 任务执行器
     */
    @Autowired
    private TaskExecutor taskExecutor;

    /**
     * 初始化后运行示例
     */
    @PostConstruct
    public void runExamples() {
        log.info("开始运行执行器使用示例...");
        
        try {
            // 等待执行器初始化完成
            TimeUnit.SECONDS.sleep(2);
            
            // 运行各种示例
            runSingleTaskExample();
            runAsyncTaskExample();
            runBatchTaskExample();
            runPriorityTaskExample();
            runTimeoutTaskExample();
            
            // 等待任务完成
            TimeUnit.SECONDS.sleep(5);
            
            // 显示统计信息
            log.info("执行器统计信息:\n{}", taskExecutor.getStatistics());
            
        } catch (InterruptedException e) {
            log.warn("示例运行被中断", e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("示例运行失败", e);
        }
    }

    /**
     * 单个任务示例
     */
    private void runSingleTaskExample() {
        log.info("=== 单个任务示例 ===");
        
        try {
            // 创建简单任务
            SimpleTask task = new SimpleTask("单个任务", 1000, "测试数据");
            
            // 提交任务
            Future<String> future = taskExecutor.submit(task);
            
            // 获取结果
            String result = future.get(5, TimeUnit.SECONDS);
            log.info("单个任务执行结果: {}", result);
            
        } catch (Exception e) {
            log.error("单个任务示例执行失败", e);
        }
    }

    /**
     * 异步任务示例
     */
    private void runAsyncTaskExample() {
        log.info("=== 异步任务示例 ===");
        
        try {
            // 创建异步任务
            SimpleTask task = new SimpleTask("异步任务", 800, "异步数据");
            
            // 提交异步任务
            CompletableFuture<String> future = taskExecutor.submitAsync(task, TaskType.ASYNC.getCode());
            
            // 添加回调处理
            future.thenAccept(result -> {
                log.info("异步任务执行完成: {}", result);
            }).exceptionally(throwable -> {
                log.error("异步任务执行失败", throwable);
                return null;
            });
            
            // 等待完成
            String result = future.get(5, TimeUnit.SECONDS);
            log.info("异步任务最终结果: {}", result);
            
        } catch (Exception e) {
            log.error("异步任务示例执行失败", e);
        }
    }

    /**
     * 批量任务示例
     */
    private void runBatchTaskExample() {
        log.info("=== 批量任务示例 ===");
        
        try {
            // 创建多个任务
            List<Task<String>> tasks = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                SimpleTask task = new SimpleTask("批量任务-" + i, 500, "批量数据-" + i);
                tasks.add(task);
            }
            
            // 批量提交任务
            List<Future<String>> futures = taskExecutor.submitBatch(tasks, TaskType.BATCH.getCode());
            
            // 等待所有任务完成
            for (int i = 0; i < futures.size(); i++) {
                try {
                    String result = futures.get(i).get(5, TimeUnit.SECONDS);
                    log.info("批量任务 {} 执行结果: {}", i + 1, result);
                } catch (Exception e) {
                    log.error("批量任务 {} 执行失败", i + 1, e);
                }
            }
            
        } catch (Exception e) {
            log.error("批量任务示例执行失败", e);
        }
    }

    /**
     * 优先级任务示例
     */
    private void runPriorityTaskExample() {
        log.info("=== 优先级任务示例 ===");
        
        try {
            // 创建不同优先级的任务
            SimpleTask highPriorityTask = new SimpleTask("高优先级任务", 10, 300, "高优先级数据");
            SimpleTask normalPriorityTask = new SimpleTask("普通优先级任务", 5, 300, "普通优先级数据");
            SimpleTask lowPriorityTask = new SimpleTask("低优先级任务", 1, 300, "低优先级数据");
            
            // 提交任务（注意：这里优先级可能不会严格按照提交顺序执行，因为Disruptor是并行的）
            Future<String> highFuture = taskExecutor.submit(highPriorityTask, TaskType.HIGH_PRIORITY.getCode());
            Future<String> normalFuture = taskExecutor.submit(normalPriorityTask, TaskType.NORMAL.getCode());
            Future<String> lowFuture = taskExecutor.submit(lowPriorityTask, TaskType.LOW_PRIORITY.getCode());
            
            // 等待所有任务完成
            String highResult = highFuture.get(5, TimeUnit.SECONDS);
            String normalResult = normalFuture.get(5, TimeUnit.SECONDS);
            String lowResult = lowFuture.get(5, TimeUnit.SECONDS);
            
            log.info("高优先级任务结果: {}", highResult);
            log.info("普通优先级任务结果: {}", normalResult);
            log.info("低优先级任务结果: {}", lowResult);
            
        } catch (Exception e) {
            log.error("优先级任务示例执行失败", e);
        }
    }

    /**
     * 超时任务示例
     */
    private void runTimeoutTaskExample() {
        log.info("=== 超时任务示例 ===");
        
        try {
            // 创建一个需要3秒处理但超时时间为1秒的任务
            SimpleTask timeoutTask = new SimpleTask("超时任务", 5, 1000, 3000, "超时测试数据");
            
            // 提交任务
            Future<String> future = taskExecutor.submit(timeoutTask, TaskType.NORMAL.getCode());
            
            try {
                // 尝试获取结果，设置超时时间为2秒
                String result = future.get(2, TimeUnit.SECONDS);
                log.info("超时任务执行结果: {}", result);
            } catch (java.util.concurrent.TimeoutException e) {
                log.warn("超时任务等待超时，任务可能仍在执行中");
                // 取消任务
                future.cancel(true);
            }
            
        } catch (Exception e) {
            log.error("超时任务示例执行失败", e);
        }
    }

    /**
     * 带标签的任务示例
     */
    public void runTaggedTaskExample() {
        log.info("=== 带标签的任务示例 ===");
        
        try {
            // 创建带标签的任务
            SimpleTask taggedTask = new SimpleTask("标签任务", 7, 600, "标签数据");
            
            // 提交带标签的任务
            CompletableFuture<String> future = taskExecutor.submitAsync(
                taggedTask, 
                TaskType.USER.getCode(), 
                "user-service", 
                "important"
            );
            
            // 添加回调
            future.thenAccept(result -> {
                log.info("标签任务执行完成: {}", result);
            }).exceptionally(throwable -> {
                log.error("标签任务执行失败", throwable);
                return null;
            });
            
        } catch (Exception e) {
            log.error("带标签的任务示例执行失败", e);
        }
    }

    /**
     * 手动运行示例的方法（供外部调用）
     */
    public void runManualExamples() {
        log.info("手动运行执行器示例...");
        
        try {
            runSingleTaskExample();
            runAsyncTaskExample();
            runTaggedTaskExample();
        } catch (Exception e) {
            log.error("手动运行示例失败", e);
        }
    }
}
