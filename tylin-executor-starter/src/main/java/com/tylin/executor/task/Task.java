package com.tylin.executor.task;

import java.util.concurrent.CompletableFuture;

/**
 * 任务接口
 * 
 * <p>定义了任务的基本契约，所有需要并发执行的任务都应该实现此接口。
 * 支持同步和异步两种执行方式。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public interface Task<T> {

    /**
     * 获取任务ID
     * 
     * @return 任务的唯一标识
     */
    String getTaskId();

    /**
     * 获取任务名称
     * 
     * @return 任务的名称描述
     */
    String getTaskName();

    /**
     * 获取任务优先级
     * 
     * @return 任务优先级，数值越大优先级越高
     */
    int getPriority();

    /**
     * 执行任务
     * 
     * <p>同步执行任务，返回执行结果。如果任务执行过程中发生异常，
     * 应该抛出RuntimeException或将其包装为RuntimeException。</p>
     * 
     * @return 任务执行结果
     * @throws RuntimeException 当任务执行失败时抛出
     */
    T execute() throws RuntimeException;

    /**
     * 异步执行任务
     * 
     * <p>异步执行任务，返回CompletableFuture对象，可以通过该对象
     * 获取执行结果或添加回调处理。</p>
     * 
     * @return 包含任务执行结果的CompletableFuture
     */
    default CompletableFuture<T> executeAsync() {
        return CompletableFuture.supplyAsync(this::execute);
    }

    /**
     * 任务执行前的回调
     * 
     * <p>在任务执行前调用，可以用于初始化资源、记录日志等。</p>
     */
    default void beforeExecute() {
        // 默认空实现，子类可以重写
    }

    /**
     * 任务执行后的回调
     * 
     * <p>在任务执行后调用，可以用于清理资源、记录日志等。</p>
     * 
     * @param result 任务执行结果
     * @param exception 执行过程中发生的异常，如果没有异常则为null
     */
    default void afterExecute(T result, Throwable exception) {
        // 默认空实现，子类可以重写
    }

    /**
     * 获取任务超时时间（毫秒）
     * 
     * @return 任务超时时间，-1表示不设置超时
     */
    default long getTimeout() {
        return -1L;
    }

    /**
     * 任务是否可以被中断
     * 
     * @return true表示可以被中断，false表示不能被中断
     */
    default boolean isInterruptible() {
        return true;
    }
}
