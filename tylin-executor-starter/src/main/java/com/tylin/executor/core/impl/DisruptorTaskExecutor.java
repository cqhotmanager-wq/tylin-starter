package com.tylin.executor.core.impl;

import com.lmax.disruptor.EventFactory;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.tylin.executor.config.ExecutorProperties;
import com.tylin.executor.core.TaskExecutor;
import com.tylin.executor.disruptor.TaskEvent;
import com.tylin.executor.disruptor.TaskEventFactory;
import com.tylin.executor.disruptor.TaskEventHandler;
import com.tylin.executor.disruptor.TaskType;
import com.tylin.executor.task.Task;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 基于Disruptor和ThreadPoolExecutor的任务执行器实现
 * 
 * <p>结合了Disruptor的高性能事件处理能力和ThreadPoolExecutor的灵活线程管理，
 * 提供了高性能、低延迟的任务执行服务。</p>
 * 
 * <p>主要特性：
 * <ul>
 *   <li>高性能：使用Disruptor的Ring Buffer实现无锁队列</li>
 *   <li>灵活配置：支持多种线程池配置和Disruptor参数</li>
 *   <li>任务分类：支持按类型、来源、标签等维度分类任务</li>
 *   <li>监控统计：提供详细的执行统计信息</li>
 * </ul></p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@Slf4j
@Component
public class DisruptorTaskExecutor implements TaskExecutor {

    /**
     * 执行器配置属性
     */
    @Autowired
    private ExecutorProperties properties;

    /**
     * Disruptor实例
     */
    private Disruptor<TaskEvent> disruptor;

    /**
     * Ring Buffer
     */
    private RingBuffer<TaskEvent> ringBuffer;

    /**
     * 线程池执行器
     */
    private ThreadPoolExecutor threadPoolExecutor;

    /**
     * 任务事件处理器列表
     */
    private List<TaskEventHandler> eventHandlers;

    /**
     * 已提交任务计数器
     */
    private final AtomicLong submittedCount = new AtomicLong(0);

    /**
     * 已执行任务计数器
     */
    private final AtomicLong executedCount = new AtomicLong(0);

    /**
     * 执行器名称
     */
    private final String executorName = "DisruptorTaskExecutor";

    /**
     * 初始化执行器
     */
    @PostConstruct
    public void init() {
        try {
            // 创建线程池
            createThreadPool();
            
            // 创建Disruptor
            createDisruptor();
            
            // 启动Disruptor
            startDisruptor();
            
            log.info("DisruptorTaskExecutor初始化完成，配置: {}", properties);
        } catch (Exception e) {
            log.error("DisruptorTaskExecutor初始化失败", e);
            throw new RuntimeException("执行器初始化失败", e);
        }
    }

    /**
     * 创建线程池
     */
    private void createThreadPool() {
        ExecutorProperties.ThreadPool tp = properties.getThreadPool();
        
        // 创建任务队列
        BlockingQueue<Runnable> workQueue = new LinkedBlockingQueue<>(tp.getQueueCapacity());
        
        // 创建线程工厂
        ThreadFactory threadFactory = new ThreadFactory() {
            private final AtomicLong threadNumber = new AtomicLong(1);
            
            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r, tp.getThreadNamePrefix() + threadNumber.getAndIncrement());
                thread.setDaemon(false);
                return thread;
            }
        };
        
        // 创建拒绝策略
        RejectedExecutionHandler rejectedHandler = createRejectedExecutionHandler(tp.getRejectionPolicy());
        
        // 创建线程池
        threadPoolExecutor = new ThreadPoolExecutor(
                tp.getCorePoolSize(),
                tp.getMaxPoolSize(),
                tp.getKeepAliveTime(),
                TimeUnit.SECONDS,
                workQueue,
                threadFactory,
                rejectedHandler
        );
        
        // 设置核心线程超时
        if (tp.isAllowCoreThreadTimeOut()) {
            threadPoolExecutor.allowCoreThreadTimeOut(true);
        }
        
        log.info("线程池创建完成: coreSize={}, maxSize={}, queueCapacity={}", 
                tp.getCorePoolSize(), tp.getMaxPoolSize(), tp.getQueueCapacity());
    }

    /**
     * 创建拒绝策略
     */
    private RejectedExecutionHandler createRejectedExecutionHandler(String policy) {
        switch (policy.toLowerCase()) {
            case "abort":
                return new ThreadPoolExecutor.AbortPolicy();
            case "caller_runs":
                return new ThreadPoolExecutor.CallerRunsPolicy();
            case "discard":
                return new ThreadPoolExecutor.DiscardPolicy();
            case "discard_oldest":
                return new ThreadPoolExecutor.DiscardOldestPolicy();
            default:
                log.warn("未知的拒绝策略: {}，使用默认的CallerRunsPolicy", policy);
                return new ThreadPoolExecutor.CallerRunsPolicy();
        }
    }

    /**
     * 创建Disruptor
     */
    private void createDisruptor() {
        ExecutorProperties.Disruptor dp = properties.getDisruptor();
        
        // 创建事件工厂
        TaskEventFactory eventFactory = new TaskEventFactory();
        
        // 创建Disruptor - 使用原始类型避免泛型问题
        disruptor = new Disruptor<TaskEvent>(
                (EventFactory<TaskEvent>) eventFactory,
                dp.getBufferSize(),
                (Executor) Thread::new,
                "single".equals(dp.getProducerType()) ? 
                        com.lmax.disruptor.dsl.ProducerType.SINGLE : 
                        com.lmax.disruptor.dsl.ProducerType.MULTI,
                createWaitStrategy(dp.getWaitStrategy())
        );
        
        // 创建事件处理器
        createEventHandlers(dp.getConsumerThreads());
        
        // 设置异常处理器
        disruptor.setDefaultExceptionHandler(new DisruptorExceptionHandler());
        
        log.info("Disruptor创建完成: bufferSize={}, consumerThreads={}, producerType={}", 
                dp.getBufferSize(), dp.getConsumerThreads(), dp.getProducerType());
    }

    /**
     * 创建等待策略
     */
    private com.lmax.disruptor.WaitStrategy createWaitStrategy(String strategy) {
        switch (strategy.toLowerCase()) {
            case "blocking":
                return new com.lmax.disruptor.BlockingWaitStrategy();
            case "yielding":
                return new com.lmax.disruptor.YieldingWaitStrategy();
            case "sleeping":
                return new com.lmax.disruptor.SleepingWaitStrategy();
            case "busy_spin":
                return new com.lmax.disruptor.BusySpinWaitStrategy();
            default:
                log.warn("未知的等待策略: {}，使用默认的BlockingWaitStrategy", strategy);
                return new com.lmax.disruptor.BlockingWaitStrategy();
        }
    }

    /**
     * 创建事件处理器
     */
    private void createEventHandlers(int consumerThreads) {
        eventHandlers = new ArrayList<>();
        
        for (int i = 0; i < consumerThreads; i++) {
            TaskEventHandler handler = new TaskEventHandler(
                    threadPoolExecutor, 
                    "TaskEventHandler-" + i
            );
            eventHandlers.add(handler);
        }
        
        // 设置事件处理器
        disruptor.handleEventsWith(eventHandlers.toArray(new TaskEventHandler[0]));
    }

    /**
     * 启动Disruptor
     */
    private void startDisruptor() {
        ringBuffer = disruptor.start();
        log.info("Disruptor启动完成，Ring Buffer已就绪");
    }

    @Override
    public <T> Future<T> submit(Task<T> task) {
        return submit(task, TaskType.NORMAL.getCode(), "default", null);
    }

    @Override
    public <T> Future<T> submit(Task<T> task, String taskType) {
        return submit(task, taskType, "default", null);
    }

    @Override
    public <T> Future<T> submit(Task<T> task, String taskType, String source) {
        return submit(task, taskType, source, null);
    }

    @Override
    public <T> Future<T> submit(Task<T> task, String taskType, String source, String tag) {
        try {
            // 创建CompletableFuture
            CompletableFuture<T> future = new CompletableFuture<>();
            
            // 包装任务以支持Future，使用原始类型避免泛型警告
            @SuppressWarnings("unchecked")
            Task<Object> wrappedTask = new FutureWrapperTask<>(task, future);
            
            // 发布到Disruptor
            publishTask(wrappedTask, taskType, source, tag);
            
            // 更新计数
            submittedCount.incrementAndGet();
            
            return future;
        } catch (Exception e) {
            String taskInfo = task.getTaskId() + ":" + task.getTaskName();
            log.error("任务提交失败: {}", taskInfo, e);
            throw new RuntimeException("任务提交失败", e);
        }
    }

    @Override
    public <T> CompletableFuture<T> submitAsync(Task<T> task) {
        return submitAsync(task, TaskType.NORMAL.getCode(), "default", null);
    }

    @Override
    public <T> CompletableFuture<T> submitAsync(Task<T> task, String taskType) {
        return submitAsync(task, taskType, "default", null);
    }

    @Override
    public <T> CompletableFuture<T> submitAsync(Task<T> task, String taskType, String source, String tag) {
        try {
            // 创建CompletableFuture
            CompletableFuture<T> future = new CompletableFuture<>();
            
            // 包装任务以支持CompletableFuture，使用原始类型避免泛型警告
            @SuppressWarnings("unchecked")
            Task<Object> wrappedTask = new CompletableFutureWrapperTask<>(task, future);
            
            // 发布到Disruptor
            publishTask(wrappedTask, taskType, source, tag);
            
            // 更新计数
            submittedCount.incrementAndGet();
            
            return future;
        } catch (Exception e) {
            String taskInfo = task.getTaskId() + ":" + task.getTaskName();
            log.error("异步任务提交失败: {}", taskInfo, e);
            throw new RuntimeException("异步任务提交失败", e);
        }
    }

    @Override
    public <T> List<Future<T>> submitBatch(List<Task<T>> tasks) {
        return submitBatch(tasks, TaskType.BATCH.getCode(), "batch", null);
    }

    @Override
    public <T> List<Future<T>> submitBatch(List<Task<T>> tasks, String taskType) {
        return submitBatch(tasks, taskType, "batch", null);
    }

    @Override
    public <T> List<Future<T>> submitBatch(List<Task<T>> tasks, String taskType, String source, String tag) {
        List<Future<T>> futures = new ArrayList<>();
        
        for (Task<T> task : tasks) {
            try {
                Future<T> future = submit(task, taskType, source, tag);
                futures.add(future);
            } catch (Exception e) {
                String taskInfo = task.getTaskId() + ":" + task.getTaskName();
                log.error("批量任务提交失败: {}", taskInfo, e);
                // 创建失败的Future
                CompletableFuture<T> failedFuture = new CompletableFuture<>();
                failedFuture.completeExceptionally(e);
                futures.add(failedFuture);
            }
        }
        
        return futures;
    }

    @Override
    public <T> T execute(Task<T> task) throws Exception {
        return execute(task, TaskType.NORMAL.getCode());
    }

    @Override
    public <T> T execute(Task<T> task, String taskType) throws Exception {
        try {
            // 直接在线程池中执行
            Future<T> future = threadPoolExecutor.submit(() -> {
                try {
                    return task.execute();
                } catch (Exception e) {
                    log.error("任务执行过程中发生异常: {}", e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            });
            T result = future.get();
            executedCount.incrementAndGet();
            return result;
        } catch (Exception e) {
            String taskInfo = task.getTaskId() + ":" + task.getTaskName();
            log.error("任务执行失败: {}", taskInfo, e);
            throw e;
        }
    }

    /**
     * 发布任务到Disruptor
     */
    private void publishTask(Task<Object> task, String taskType, String source, String tag) {
        long sequence = ringBuffer.next();
        try {
            TaskEvent event = ringBuffer.get(sequence);
            // 使用专门的方法设置Object类型任务
            event.setTaskObject(task);
            event.setTaskType(TaskType.fromCode(taskType));
            event.setSource(source);
            event.setTag(tag);
        } finally {
            ringBuffer.publish(sequence);
        }
    }

    @Override
    public String getStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("DisruptorTaskExecutor统计信息:\n");
        stats.append("  已提交任务: ").append(submittedCount.get()).append("\n");
        stats.append("  已执行任务: ").append(executedCount.get()).append("\n");
        stats.append("  线程池状态: ").append(getThreadPoolStats()).append("\n");
        stats.append("  事件处理器: ").append(getEventHandlerStats());
        return stats.toString();
    }

    /**
     * 获取线程池统计信息
     */
    private String getThreadPoolStats() {
        if (threadPoolExecutor == null) {
            return "未初始化";
        }
        
        return String.format("活跃线程: %d, 核心线程: %d, 最大线程: %d, 队列大小: %d",
                threadPoolExecutor.getActiveCount(),
                threadPoolExecutor.getCorePoolSize(),
                threadPoolExecutor.getMaximumPoolSize(),
                threadPoolExecutor.getQueue().size());
    }

    /**
     * 获取事件处理器统计信息
     */
    private String getEventHandlerStats() {
        if (eventHandlers == null) {
            return "未初始化";
        }
        
        StringBuilder stats = new StringBuilder();
        for (TaskEventHandler handler : eventHandlers) {
            stats.append("\n    ").append(handler.getStatistics());
        }
        return stats.toString();
    }

    @Override
    public String getExecutorName() {
        return executorName;
    }

    @Override
    public boolean isShutdown() {
        return threadPoolExecutor != null && threadPoolExecutor.isShutdown();
    }

    @Override
    public void shutdown() {
        log.info("正在关闭DisruptorTaskExecutor...");
        
        if (disruptor != null) {
            disruptor.shutdown();
        }
        
        if (threadPoolExecutor != null) {
            threadPoolExecutor.shutdown();
            try {
                if (!threadPoolExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                    log.warn("线程池等待关闭超时，强制关闭");
                    threadPoolExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                log.warn("等待线程池关闭时被中断", e);
                threadPoolExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        log.info("DisruptorTaskExecutor已关闭");
    }

    @Override
    public void shutdownNow() {
        log.info("正在强制关闭DisruptorTaskExecutor...");
        
        if (disruptor != null) {
            disruptor.shutdown();
        }
        
        if (threadPoolExecutor != null) {
            threadPoolExecutor.shutdownNow();
        }
        
        log.info("DisruptorTaskExecutor已强制关闭");
    }

    /**
     * 清理资源
     */
    @PreDestroy
    public void destroy() {
        shutdown();
    }

    /**
     * Disruptor异常处理器
     */
    private static class DisruptorExceptionHandler implements com.lmax.disruptor.ExceptionHandler<TaskEvent> {
        @Override
        public void handleEventException(Throwable ex, long sequence, TaskEvent event) {
            log.error("Disruptor事件处理异常，序列号: {}, 事件: {}", sequence, event, ex);
        }

        @Override
        public void handleOnStartException(Throwable ex) {
            log.error("Disruptor启动异常", ex);
        }

        @Override
        public void handleOnShutdownException(Throwable ex) {
            log.error("Disruptor关闭异常", ex);
        }
    }

    /**
     * Future包装任务
     */
    private static class FutureWrapperTask<T> implements Task<Object> {
        private final Task<T> originalTask;
        private final CompletableFuture<T> future;
        private final String taskId;
        private final String taskName;
        private final int priority;
        private final long timeout;
        private final boolean interruptible;

        public FutureWrapperTask(Task<T> originalTask, CompletableFuture<T> future) {
            this.originalTask = originalTask;
            this.future = future;
            this.taskId = originalTask.getTaskId();
            this.taskName = originalTask.getTaskName();
            this.priority = originalTask.getPriority();
            this.timeout = originalTask.getTimeout();
            this.interruptible = originalTask.isInterruptible();
        }

        @Override
        public String getTaskId() {
            return taskId;
        }

        @Override
        public String getTaskName() {
            return taskName;
        }

        @Override
        public int getPriority() {
            return priority;
        }

        @Override
        public Object execute() throws RuntimeException {
            try {
                T result = originalTask.execute();
                future.complete(result);
                return result;
            } catch (Exception e) {
                future.completeExceptionally(e);
                throw new RuntimeException(e);
            }
        }

        @Override
        public long getTimeout() {
            return timeout;
        }

        @Override
        public boolean isInterruptible() {
            return interruptible;
        }

        @Override
        public void beforeExecute() {
            originalTask.beforeExecute();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void afterExecute(Object result, Throwable exception) {
            try {
                // 安全地转换结果类型
                T typedResult = null;
                if (result != null) {
                    try {
                        typedResult = (T) result;
                    } catch (ClassCastException e) {
                        log.warn("结果类型转换失败，使用null作为结果: {}", e.getMessage());
                        typedResult = null;
                    }
                }
                originalTask.afterExecute(typedResult, exception);
            } catch (Exception e) {
                // 如果类型转换失败，使用null作为结果
                log.warn("调用原始任务afterExecute失败，使用null作为结果: {}", e.getMessage());
                originalTask.afterExecute(null, exception);
            }
        }

        @Override
        public CompletableFuture<Object> executeAsync() {
            return CompletableFuture.supplyAsync(this::execute);
        }
    }

    /**
     * CompletableFuture包装任务
     */
    private static class CompletableFutureWrapperTask<T> implements Task<Object> {
        private final Task<T> originalTask;
        private final CompletableFuture<T> future;
        private final String taskId;
        private final String taskName;
        private final int priority;
        private final long timeout;
        private final boolean interruptible;

        public CompletableFutureWrapperTask(Task<T> originalTask, CompletableFuture<T> future) {
            this.originalTask = originalTask;
            this.future = future;
            this.taskId = originalTask.getTaskId();
            this.taskName = originalTask.getTaskName();
            this.priority = originalTask.getPriority();
            this.timeout = originalTask.getTimeout();
            this.interruptible = originalTask.isInterruptible();
        }

        @Override
        public String getTaskId() {
            return taskId;
        }

        @Override
        public String getTaskName() {
            return taskName;
        }

        @Override
        public int getPriority() {
            return priority;
        }

        @Override
        public Object execute() throws RuntimeException {
            try {
                T result = originalTask.execute();
                future.complete(result);
                return result;
            } catch (Exception e) {
                future.completeExceptionally(e);
                throw new RuntimeException(e);
            }
        }

        @Override
        public long getTimeout() {
            return timeout;
        }

        @Override
        public boolean isInterruptible() {
            return interruptible;
        }

        @Override
        public void beforeExecute() {
            originalTask.beforeExecute();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void afterExecute(Object result, Throwable exception) {
            try {
                // 安全地转换结果类型
                T typedResult = null;
                if (result != null) {
                    try {
                        typedResult = (T) result;
                    } catch (ClassCastException e) {
                        log.warn("结果类型转换失败，使用null作为结果: {}", e.getMessage());
                        typedResult = null;
                    }
                }
                originalTask.afterExecute(typedResult, exception);
            } catch (Exception e) {
                // 如果类型转换失败，使用null作为结果
                log.warn("调用原始任务afterExecute失败，使用null作为结果: {}", e.getMessage());
                originalTask.afterExecute(null, exception);
            }
        }

        @Override
        public CompletableFuture<Object> executeAsync() {
            return CompletableFuture.supplyAsync(this::execute);
        }
    }
}
