package com.tylin.scheduler.service.impl;

import com.tylin.scheduler.config.SchedulerProperties;
import com.tylin.scheduler.service.SimpleSchedulerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 简单定时任务服务实现类
 */
@Slf4j
@Service
public class SimpleSchedulerServiceImpl implements SimpleSchedulerService, InitializingBean, DisposableBean {
    
    @Autowired
    private SchedulerProperties schedulerProperties;
    
    private ScheduledExecutorService scheduledExecutorService;
    

    public void afterPropertiesSet() {
        if (schedulerProperties.getSimpleTask().isEnabled()) {
            SchedulerProperties.SimpleTaskProperties config = schedulerProperties.getSimpleTask();
            
            scheduledExecutorService = new ScheduledThreadPoolExecutor(
                    config.getThreadPoolSize(),
                    r -> {
                        Thread thread = new Thread(r);
                        thread.setName(config.getThreadNamePrefix() + thread.getId());
                        thread.setDaemon(false);
                        return thread;
                    }
            );
            
            // 配置线程池参数
            if (scheduledExecutorService instanceof ScheduledThreadPoolExecutor) {
                ScheduledThreadPoolExecutor executor = (ScheduledThreadPoolExecutor) scheduledExecutorService;
                // 设置核心线程超时时间
                executor.setKeepAliveTime(config.getCoreThreadTimeOut(), TimeUnit.SECONDS);
                // 注意：allowCoreThreadTimeOut方法需要boolean参数，但配置中已移除此项
                // 如果需要启用核心线程超时，可以设置为true
                executor.allowCoreThreadTimeOut(true);
            }
            
            log.info("简单定时任务调度器初始化完成，线程池大小: {}", config.getThreadPoolSize());
        }
    }
    

    public void destroy() {
        if (scheduledExecutorService != null && !scheduledExecutorService.isShutdown()) {
            log.info("正在关闭简单定时任务调度器...");
            shutdown();
        }
    }
    
    @Override
    public ScheduledFuture<?> schedule(Runnable task, long delay, TimeUnit unit) {
        if (scheduledExecutorService == null || scheduledExecutorService.isShutdown()) {
            log.warn("调度器未启用或已关闭，无法执行任务");
            return null;
        }
        
        log.debug("调度延迟任务，延迟时间: {} {}", delay, unit);
        return scheduledExecutorService.schedule(task, delay, unit);
    }
    
    @Override
    public ScheduledFuture<?> scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
        if (scheduledExecutorService == null || scheduledExecutorService.isShutdown()) {
            log.warn("调度器未启用或已关闭，无法执行任务");
            return null;
        }
        
        log.debug("调度固定频率任务，初始延迟: {} {}, 周期: {} {}", initialDelay, unit, period, unit);
        return scheduledExecutorService.scheduleAtFixedRate(task, initialDelay, period, unit);
    }
    
    @Override
    public ScheduledFuture<?> scheduleWithFixedDelay(Runnable task, long initialDelay, long delay, TimeUnit unit) {
        if (scheduledExecutorService == null || scheduledExecutorService.isShutdown()) {
            log.warn("调度器未启用或已关闭，无法执行任务");
            return null;
        }
        
        log.debug("调度固定延迟任务，初始延迟: {} {}, 延迟: {} {}", initialDelay, unit, delay, unit);
        return scheduledExecutorService.scheduleWithFixedDelay(task, initialDelay, delay, unit);
    }
    
    @Override
    public boolean cancelTask(ScheduledFuture<?> task, boolean mayInterruptIfRunning) {
        if (task == null) {
            return false;
        }
        
        boolean cancelled = task.cancel(mayInterruptIfRunning);
        if (cancelled) {
            log.debug("任务取消成功");
        } else {
            log.warn("任务取消失败");
        }
        return cancelled;
    }
    
    @Override
    public void shutdown() {
        if (scheduledExecutorService != null && !scheduledExecutorService.isShutdown()) {
            log.info("正在关闭调度器...");
            scheduledExecutorService.shutdown();
            
            try {
                // 使用配置的等待时间
                SchedulerProperties.SimpleTaskProperties config = schedulerProperties.getSimpleTask();
                long awaitTime = config.getAwaitTerminationSeconds();
                
                if (!scheduledExecutorService.awaitTermination(awaitTime, TimeUnit.SECONDS)) {
                    log.warn("调度器关闭超时，强制关闭");
                    scheduledExecutorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                log.warn("等待调度器关闭时被中断");
                scheduledExecutorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    
    @Override
    public void shutdownNow() {
        if (scheduledExecutorService != null && !scheduledExecutorService.isShutdown()) {
            log.info("立即关闭调度器");
            scheduledExecutorService.shutdownNow();
        }
    }
    
    @Override
    public boolean isShutdown() {
        return scheduledExecutorService == null || scheduledExecutorService.isShutdown();
    }
    
    @Override
    public boolean isTerminated() {
        return scheduledExecutorService == null || scheduledExecutorService.isTerminated();
    }
    
    /**
     * 获取调度器实例
     */
    public ScheduledExecutorService getScheduledExecutorService() {
        return scheduledExecutorService;
    }
}
