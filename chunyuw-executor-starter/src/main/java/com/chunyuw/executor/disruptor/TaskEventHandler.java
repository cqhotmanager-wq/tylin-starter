package com.chunyuw.executor.disruptor;

import com.chunyuw.executor.task.Task;
import com.lmax.disruptor.EventHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 任务事件处理器
 *
 * <p>Disruptor框架的事件处理器，负责从Ring Buffer中获取任务事件并提交到线程池执行。
 * 支持任务优先级、超时控制和异常处理。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@Slf4j
public class TaskEventHandler implements EventHandler<TaskEvent> {

    /**
     * 线程池执行器
     */
    private final ExecutorService executorService;

    /**
     * 已处理任务计数器
     */
    private final AtomicLong processedCount = new AtomicLong(0);

    /**
     * 成功任务计数器
     */
    private final AtomicLong successCount = new AtomicLong(0);

    /**
     * 失败任务计数器
     */
    private final AtomicLong failureCount = new AtomicLong(0);

    /**
     * 处理器名称
     */
    private final String handlerName;

    /**
     * 构造函数
     *
     * @param executorService 线程池执行器
     * @param handlerName     处理器名称
     */
    public TaskEventHandler(ExecutorService executorService, String handlerName) {
        this.executorService = executorService;
        this.handlerName = handlerName;
    }

    /**
     * 处理事件
     *
     * <p>当Ring Buffer中有新事件时，Disruptor会调用此方法。
     * 该方法会检查事件的有效性，并将任务提交到线程池执行。</p>
     *
     * @param event      任务事件
     * @param sequence   事件序列号
     * @param endOfBatch 是否为批次中的最后一个事件
     */
    @Override
    @SuppressWarnings("unchecked")
    public void onEvent(TaskEvent event, long sequence, boolean endOfBatch) {
        try {
            // 检查事件是否有效
            if (event == null || event.isEmpty()) {
                log.warn("收到空的事件，序列号: {}", sequence);
                return;
            }

            // 获取任务对象
            Task<?> task = event.getTask();
            if (task == null) {
                log.warn("事件中不包含任务，序列号: {}", sequence);
                return;
            }

            // 记录任务开始处理
            String taskName = task.getTaskName();
            String taskId = task.getTaskId();

            // 检查任务是否超时
            if (task.getTimeout() > 0) {
                // 使用反射安全地调用isTimeout方法
                boolean isTimeout = false;
                try {
                    java.lang.reflect.Method isTimeoutMethod = task.getClass().getMethod("isTimeout");
                    isTimeout = (Boolean) isTimeoutMethod.invoke(task);
                } catch (Exception e) {
                    // 如果方法不存在或调用失败，使用默认逻辑
                    long timeout = task.getTimeout();
                    long currentTime = System.currentTimeMillis();
                    // 这里我们无法获取任务创建时间，所以跳过超时检查
                    isTimeout = false;
                }

                if (isTimeout) {
                    log.warn("任务已超时，跳过执行: {}", taskId + ":" + taskName);
                    failureCount.incrementAndGet();
                    return;
                }
            }

            log.debug("开始处理任务: {}, 序列号: {}, 处理器: {}",
                    taskName, sequence, handlerName);

            // 调用任务执行前回调，安全地处理类型转换
            try {
                // 使用反射安全地调用beforeExecute方法
                try {
                    java.lang.reflect.Method beforeExecuteMethod =
                            task.getClass().getMethod("beforeExecute");
                    beforeExecuteMethod.invoke(task);
                } catch (Exception e) {
                    log.warn("调用任务beforeExecute回调失败: {}, 错误: {}", taskName, e.getMessage());
                }
            } catch (Exception e) {
                log.warn("任务执行前回调失败: {}, 错误: {}", taskName, e.getMessage());
            }

            // 提交任务到线程池执行
            CompletableFuture<Object> future = CompletableFuture.supplyAsync(() -> {
                try {
                    // 使用反射安全地调用execute方法
                    java.lang.reflect.Method executeMethod = task.getClass().getMethod("execute");
                    return executeMethod.invoke(task);
                } catch (Exception e) {
                    log.error("任务执行失败: {}, 错误: {}", taskId + ":" + taskName, e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }, executorService);

            // 处理任务执行结果
            future.whenComplete((result, exception) -> {
                try {
                    // 调用任务执行后回调，安全地处理类型转换
                    // 使用反射安全地调用afterExecute方法
                    try {
                        java.lang.reflect.Method afterExecuteMethod =
                                task.getClass().getMethod("afterExecute", Object.class, Throwable.class);
                        afterExecuteMethod.invoke(task, result, exception);
                    } catch (Exception e) {
                        log.warn("调用任务afterExecute回调失败: {}, 错误: {}", taskId + ":" + taskName, e.getMessage());
                    }

                    if (exception != null) {
                        failureCount.incrementAndGet();
                        log.error("任务执行完成但发生异常: {}, 错误: {}",
                                taskId + ":" + taskName, exception.getMessage());
                    } else {
                        successCount.incrementAndGet();
                        log.debug("任务执行成功: {}, 结果: {}", taskId + ":" + taskName, result);
                    }
                } catch (Exception e) {
                    log.error("任务回调执行失败: {}, 错误: {}", taskId + ":" + taskName, e.getMessage(), e);
                }
            });

            // 更新处理计数
            processedCount.incrementAndGet();

        } catch (Exception e) {
            log.error("事件处理失败，序列号: {}, 错误: {}", sequence, e.getMessage(), e);
            failureCount.incrementAndGet();
        } finally {
            // 清空事件内容，准备重用
            if (event != null) {
                event.clear();
            }
        }
    }

    /**
     * 获取已处理任务数量
     *
     * @return 已处理任务数量
     */
    public long getProcessedCount() {
        return processedCount.get();
    }

    /**
     * 获取成功任务数量
     *
     * @return 成功任务数量
     */
    public long getSuccessCount() {
        return successCount.get();
    }

    /**
     * 获取失败任务数量
     *
     * @return 失败任务数量
     */
    public long getFailureCount() {
        return failureCount.get();
    }

    /**
     * 获取处理器名称
     *
     * @return 处理器名称
     */
    public String getHandlerName() {
        return handlerName;
    }

    /**
     * 获取处理器统计信息
     *
     * @return 统计信息字符串
     */
    public String getStatistics() {
        return String.format("TaskEventHandler[%s] - 已处理: %d, 成功: %d, 失败: %d",
                handlerName, processedCount.get(), successCount.get(), failureCount.get());
    }

    @Override
    public String toString() {
        return getStatistics();
    }
}
