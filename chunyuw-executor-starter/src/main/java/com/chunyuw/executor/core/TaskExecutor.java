package com.chunyuw.executor.core;

import com.chunyuw.executor.task.Task;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

/**
 * 任务执行器接口
 *
 * <p>定义了任务执行器的核心契约，提供任务的提交、执行、监控等功能。
 * 支持同步和异步两种执行方式，以及批量任务处理。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public interface TaskExecutor {

    /**
     * 提交任务执行
     *
     * <p>异步提交任务到执行器，立即返回Future对象。
     * 任务将在后台线程中执行，可以通过Future获取执行结果。</p>
     *
     * @param task 要执行的任务
     * @param <T>  任务执行结果的类型
     * @return 包含任务执行结果的Future对象
     */
    <T> Future<T> submit(Task<T> task);

    /**
     * 提交任务执行（带任务类型）
     *
     * <p>异步提交任务到执行器，指定任务类型以影响处理策略。</p>
     *
     * @param task     要执行的任务
     * @param taskType 任务类型
     * @param <T>      任务执行结果的类型
     * @return 包含任务执行结果的Future对象
     */
    <T> Future<T> submit(Task<T> task, String taskType);

    /**
     * 提交任务执行（带任务类型和来源）
     *
     * @param task     要执行的任务
     * @param taskType 任务类型
     * @param source   任务来源
     * @param <T>      任务执行结果的类型
     * @return 包含任务执行结果的Future对象
     */
    <T> Future<T> submit(Task<T> task, String taskType, String source);

    /**
     * 提交任务执行（带任务类型、来源和标签）
     *
     * @param task     要执行的任务
     * @param taskType 任务类型
     * @param source   任务来源
     * @param tag      任务标签
     * @param <T>      任务执行结果的类型
     * @return 包含任务执行结果的Future对象
     */
    <T> Future<T> submit(Task<T> task, String taskType, String source, String tag);

    /**
     * 提交任务并获取CompletableFuture
     *
     * <p>提交任务并返回CompletableFuture，支持链式调用和异常处理。</p>
     *
     * @param task 要执行的任务
     * @param <T>  任务执行结果的类型
     * @return CompletableFuture对象
     */
    <T> CompletableFuture<T> submitAsync(Task<T> task);

    /**
     * 提交任务并获取CompletableFuture（带任务类型）
     *
     * @param task     要执行的任务
     * @param taskType 任务类型
     * @param <T>      任务执行结果的类型
     * @return CompletableFuture对象
     */
    <T> CompletableFuture<T> submitAsync(Task<T> task, String taskType);

    /**
     * 提交任务并获取CompletableFuture（带完整参数）
     *
     * @param task     要执行的任务
     * @param taskType 任务类型
     * @param source   任务来源
     * @param tag      任务标签
     * @param <T>      任务执行结果的类型
     * @return CompletableFuture对象
     */
    <T> CompletableFuture<T> submitAsync(Task<T> task, String taskType, String source, String tag);

    /**
     * 批量提交任务
     *
     * <p>批量提交多个任务，返回所有任务的Future列表。</p>
     *
     * @param tasks 任务列表
     * @param <T>   任务执行结果的类型
     * @return Future列表
     */
    <T> List<Future<T>> submitBatch(List<Task<T>> tasks);

    /**
     * 批量提交任务（带任务类型）
     *
     * @param tasks    任务列表
     * @param taskType 任务类型
     * @param <T>      任务执行结果的类型
     * @return Future列表
     */
    <T> List<Future<T>> submitBatch(List<Task<T>> tasks, String taskType);

    /**
     * 批量提交任务（带完整参数）
     *
     * @param tasks    任务列表
     * @param taskType 任务类型
     * @param source   任务来源
     * @param tag      任务标签
     * @param <T>      任务执行结果的类型
     * @return Future列表
     */
    <T> List<Future<T>> submitBatch(List<Task<T>> tasks, String taskType, String source, String tag);

    /**
     * 执行任务并等待结果
     *
     * <p>同步执行任务，等待任务完成并返回结果。
     * 如果任务执行失败，会抛出异常。</p>
     *
     * @param task 要执行的任务
     * @param <T>  任务执行结果的类型
     * @return 任务执行结果
     * @throws Exception 当任务执行失败时抛出
     */
    <T> T execute(Task<T> task) throws Exception;

    /**
     * 执行任务并等待结果（带任务类型）
     *
     * @param task     要执行的任务
     * @param taskType 任务类型
     * @param <T>      任务执行结果的类型
     * @return 任务执行结果
     * @throws Exception 当任务执行失败时抛出
     */
    <T> T execute(Task<T> task, String taskType) throws Exception;

    /**
     * 获取执行器统计信息
     *
     * @return 统计信息字符串
     */
    String getStatistics();

    /**
     * 获取执行器名称
     *
     * @return 执行器名称
     */
    String getExecutorName();

    /**
     * 检查执行器是否已关闭
     *
     * @return true表示已关闭，false表示正在运行
     */
    boolean isShutdown();

    /**
     * 关闭执行器
     *
     * <p>优雅关闭执行器，等待正在执行的任务完成。</p>
     */
    void shutdown();

    /**
     * 立即关闭执行器
     *
     * <p>强制关闭执行器，不等待任务完成。</p>
     */
    void shutdownNow();
}
