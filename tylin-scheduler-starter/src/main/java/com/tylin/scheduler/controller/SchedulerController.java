package com.tylin.scheduler.controller;

import com.tylin.scheduler.service.SimpleSchedulerService;
import com.tylin.scheduler.task.ExampleTasks;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 调度器控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/scheduler")
@ConditionalOnProperty(prefix = "app.scheduler", name = "enabled", havingValue = "true")
public class SchedulerController {
    
    @Autowired
    private SimpleSchedulerService simpleSchedulerService;
    
    @Autowired
    private ExampleTasks exampleTasks;
    
    /**
     * 获取调度器状态
     */
    @GetMapping("/status")
    public Object getStatus() {
        return new Object() {
            public final boolean isShutdown = simpleSchedulerService.isShutdown();
            public final boolean isTerminated = simpleSchedulerService.isTerminated();
            public final String status = simpleSchedulerService.isShutdown() ? "已关闭" : "运行中";
        };
    }
    
    /**
     * 执行延迟任务
     */
    @PostMapping("/task/delayed")
    public String executeDelayedTask(@RequestParam String message, 
                                   @RequestParam(defaultValue = "5") long delaySeconds) {
        try {
            exampleTasks.executeDelayedTask(message, delaySeconds);
            return "延迟任务已调度，将在 " + delaySeconds + " 秒后执行";
        } catch (Exception e) {
            log.error("调度延迟任务失败", e);
            return "调度延迟任务失败: " + e.getMessage();
        }
    }
    
    /**
     * 执行固定频率任务
     */
    @PostMapping("/task/fixed-rate")
    public String executeFixedRateTask(@RequestParam String message,
                                     @RequestParam(defaultValue = "0") long initialDelay,
                                     @RequestParam(defaultValue = "10") long period) {
        try {
            ScheduledFuture<?> future = simpleSchedulerService.scheduleAtFixedRate(
                    () -> log.info("固定频率任务执行: {}", message),
                    initialDelay,
                    period,
                    TimeUnit.SECONDS
            );
            return "固定频率任务已启动，初始延迟: " + initialDelay + "秒，周期: " + period + "秒";
        } catch (Exception e) {
            log.error("启动固定频率任务失败", e);
            return "启动固定频率任务失败: " + e.getMessage();
        }
    }
    
    /**
     * 执行固定延迟任务
     */
    @PostMapping("/task/fixed-delay")
    public String executeFixedDelayTask(@RequestParam String message,
                                      @RequestParam(defaultValue = "0") long initialDelay,
                                      @RequestParam(defaultValue = "10") long delay) {
        try {
            ScheduledFuture<?> future = simpleSchedulerService.scheduleWithFixedDelay(
                    () -> log.info("固定延迟任务执行: {}", message),
                    initialDelay,
                    delay,
                    TimeUnit.SECONDS
            );
            return "固定延迟任务已启动，初始延迟: " + initialDelay + "秒，延迟: " + delay + "秒";
        } catch (Exception e) {
            log.error("启动固定延迟任务失败", e);
            return "启动固定延迟任务失败: " + e.getMessage();
        }
    }
    
    /**
     * 启动示例定时任务
     */
    @PostMapping("/task/example/start")
    public String startExampleTask() {
        try {
            exampleTasks.startCustomTask();
            return "示例定时任务已启动";
        } catch (Exception e) {
            log.error("启动示例定时任务失败", e);
            return "启动示例定时任务失败: " + e.getMessage();
        }
    }
    
    /**
     * 停止示例定时任务
     */
    @PostMapping("/task/example/stop")
    public String stopExampleTask() {
        try {
            exampleTasks.stopCustomTask();
            return "示例定时任务已停止";
        } catch (Exception e) {
            log.error("停止示例定时任务失败", e);
            return "停止示例定时任务失败: " + e.getMessage();
        }
    }
    
    /**
     * 关闭调度器
     */
    @PostMapping("/shutdown")
    public String shutdown() {
        try {
            simpleSchedulerService.shutdown();
            return "调度器已关闭";
        } catch (Exception e) {
            log.error("关闭调度器失败", e);
            return "关闭调度器失败: " + e.getMessage();
        }
    }
    
    /**
     * 立即关闭调度器
     */
    @PostMapping("/shutdown-now")
    public String shutdownNow() {
        try {
            simpleSchedulerService.shutdownNow();
            return "调度器已立即关闭";
        } catch (Exception e) {
            log.error("立即关闭调度器失败", e);
            return "立即关闭调度器失败: " + e.getMessage();
        }
    }
}
