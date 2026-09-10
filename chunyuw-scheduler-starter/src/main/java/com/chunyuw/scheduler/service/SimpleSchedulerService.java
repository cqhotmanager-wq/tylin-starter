package com.chunyuw.scheduler.service;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 简单定时任务服务接口
 */
public interface SimpleSchedulerService {

    /**
     * 延迟执行任务
     *
     * @param task  任务
     * @param delay 延迟时间
     * @param unit  时间单位
     * @return ScheduledFuture
     */
    ScheduledFuture<?> schedule(Runnable task, long delay, TimeUnit unit);

    /**
     * 固定频率执行任务
     *
     * @param task         任务
     * @param initialDelay 初始延迟时间
     * @param period       执行周期
     * @param unit         时间单位
     * @return ScheduledFuture
     */
    ScheduledFuture<?> scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit);

    /**
     * 固定延迟执行任务
     *
     * @param task         任务
     * @param initialDelay 初始延迟时间
     * @param delay        延迟时间
     * @param unit         时间单位
     * @return ScheduledFuture
     */
    ScheduledFuture<?> scheduleWithFixedDelay(Runnable task, long initialDelay, long delay, TimeUnit unit);

    /**
     * 取消任务
     *
     * @param task                  任务
     * @param mayInterruptIfRunning 是否中断正在运行的任务
     * @return 是否取消成功
     */
    boolean cancelTask(ScheduledFuture<?> task, boolean mayInterruptIfRunning);

    /**
     * 关闭调度器
     */
    void shutdown();

    /**
     * 立即关闭调度器
     */
    void shutdownNow();

    /**
     * 检查调度器是否已关闭
     *
     * @return 是否已关闭
     */
    boolean isShutdown();

    /**
     * 检查调度器是否已终止
     *
     * @return 是否已终止
     */
    boolean isTerminated();
}
