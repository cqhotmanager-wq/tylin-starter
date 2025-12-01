package com.tylin.scheduler.example;

import com.tylin.scheduler.service.SimpleSchedulerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 调度器使用示例
 */
@Slf4j
@Component
public class SchedulerUsageExample {
    
    @Autowired
    private SimpleSchedulerService simpleSchedulerService;
    
    private ScheduledFuture<?> periodicTask;
    private ScheduledFuture<?> delayedTask;
    
    @PostConstruct
    public void init() {
        log.info("调度器使用示例初始化开始");
        
        // 启动各种示例任务
        startPeriodicTask();
        scheduleDelayedTask();
        
        log.info("调度器使用示例初始化完成");
    }
    
    /**
     * 使用Spring @Scheduled注解的定时任务
     */
    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    public void springScheduledTask() {
        log.info("Spring定时任务执行 - 当前时间: {}", System.currentTimeMillis());
        
        // 这里可以添加具体的业务逻辑
        // 例如：数据同步、缓存清理、日志归档等
    }
    
    /**
     * 使用cron表达式的定时任务
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void dailyMaintenanceTask() {
        log.info("每日维护任务执行 - 开始数据清理");
        
        // 执行数据清理逻辑
        cleanupOldData();
        
        log.info("每日维护任务执行完成");
    }
    
    /**
     * 启动周期性任务
     */
    public void startPeriodicTask() {
        if (periodicTask != null && !periodicTask.isCancelled()) {
            periodicTask.cancel(false);
        }
        
        periodicTask = simpleSchedulerService.scheduleAtFixedRate(
                () -> {
                    log.info("周期性任务执行 - 执行时间: {}", System.currentTimeMillis());
                    
                    // 执行具体的业务逻辑
                    performBusinessLogic();
                    
                },
                0, // 立即开始
                30, // 每30秒执行一次
                TimeUnit.SECONDS
        );
        
        log.info("周期性任务已启动，执行间隔: 30秒");
    }
    
    /**
     * 调度延迟任务
     */
    public void scheduleDelayedTask() {
        delayedTask = simpleSchedulerService.schedule(
                () -> {
                    log.info("延迟任务执行 - 延迟5秒后执行");
                    
                    // 执行延迟逻辑
                    performDelayedLogic();
                    
                },
                5, // 延迟5秒
                TimeUnit.SECONDS
        );
        
        log.info("延迟任务已调度，将在5秒后执行");
    }
    
    /**
     * 执行业务逻辑
     */
    private void performBusinessLogic() {
        try {
            // 模拟业务逻辑执行
            log.debug("执行业务逻辑...");
            
            // 这里可以添加具体的业务代码
            // 例如：调用外部API、处理队列消息、更新缓存等
            
            Thread.sleep(100); // 模拟执行时间
            
        } catch (Exception e) {
            log.error("执行业务逻辑时发生错误", e);
        }
    }
    
    /**
     * 执行延迟逻辑
     */
    private void performDelayedLogic() {
        try {
            log.debug("执行延迟逻辑...");
            
            // 这里可以添加延迟执行的逻辑
            // 例如：发送通知、清理临时文件、更新状态等
            
        } catch (Exception e) {
            log.error("执行延迟逻辑时发生错误", e);
        }
    }
    
    /**
     * 数据清理
     */
    private void cleanupOldData() {
        try {
            log.info("开始清理旧数据...");
            
            // 模拟数据清理过程
            Thread.sleep(2000);
            
            log.info("旧数据清理完成");
            
        } catch (Exception e) {
            log.error("清理旧数据时发生错误", e);
        }
    }
    
    /**
     * 停止周期性任务
     */
    public void stopPeriodicTask() {
        if (periodicTask != null && !periodicTask.isCancelled()) {
            simpleSchedulerService.cancelTask(periodicTask, false);
            log.info("周期性任务已停止");
        }
    }
    
    /**
     * 重新启动周期性任务
     */
    public void restartPeriodicTask() {
        stopPeriodicTask();
        startPeriodicTask();
        log.info("周期性任务已重新启动");
    }
    
    /**
     * 获取任务状态
     */
    public Object getTaskStatus() {
        return new Object() {
            public final boolean periodicTaskRunning = periodicTask != null && !periodicTask.isCancelled();
            public final boolean delayedTaskRunning = delayedTask != null && !delayedTask.isCancelled();
            public final String periodicTaskStatus = periodicTaskRunning ? "运行中" : "已停止";
            public final String delayedTaskStatus = delayedTaskRunning ? "运行中" : "已完成";
        };
    }
}
