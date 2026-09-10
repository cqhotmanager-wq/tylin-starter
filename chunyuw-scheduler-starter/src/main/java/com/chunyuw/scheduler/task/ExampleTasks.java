package com.chunyuw.scheduler.task;

import com.chunyuw.scheduler.service.SimpleSchedulerService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 示例任务类
 */
@Slf4j
@Component
public class ExampleTasks {

    private final SimpleSchedulerService simpleSchedulerService;
    private ScheduledFuture<?> customTask;

    public ExampleTasks(SimpleSchedulerService simpleSchedulerService) {
        this.simpleSchedulerService = simpleSchedulerService;
    }

    @PostConstruct
    public void init() {
        // 启动自定义定时任务
        startCustomTask();
    }

    /**
     * 使用Spring的@Scheduled注解的定时任务
     */
    @Scheduled(fixedRate = 30000) // 每30秒执行一次
    public void springScheduledTask() {
        log.info("Spring定时任务执行: {}", System.currentTimeMillis());
    }

    /**
     * 使用cron表达式的定时任务
     */
    @Scheduled(cron = "0 */1 * * * ?") // 每分钟执行一次
    public void cronScheduledTask() {
        log.info("Cron定时任务执行: {}", System.currentTimeMillis());
    }

    /**
     * 启动自定义定时任务
     */
    public void startCustomTask() {
        if (customTask != null && !customTask.isCancelled()) {
            customTask.cancel(false);
        }

        customTask = simpleSchedulerService.scheduleAtFixedRate(
                () -> {
                    log.info("自定义定时任务执行: {}", System.currentTimeMillis());
                    // 这里可以添加具体的业务逻辑
                },
                0, // 立即开始
                60, // 每60秒执行一次
                TimeUnit.SECONDS
        );

        log.info("自定义定时任务已启动");
    }

    /**
     * 停止自定义定时任务
     */
    public void stopCustomTask() {
        if (customTask != null && !customTask.isCancelled()) {
            simpleSchedulerService.cancelTask(customTask, false);
            log.info("自定义定时任务已停止");
        }
    }

    /**
     * 执行一次性延迟任务
     */
    public void executeDelayedTask(String message, long delaySeconds) {
        simpleSchedulerService.schedule(
                () -> log.info("延迟任务执行: {}", message),
                delaySeconds,
                TimeUnit.SECONDS
        );
        log.info("延迟任务已调度，将在 {} 秒后执行", delaySeconds);
    }

    /**
     * 执行固定延迟任务
     */
    public ScheduledFuture<?> executeFixedDelayTask(String message, long initialDelay, long delay) {
        return simpleSchedulerService.scheduleWithFixedDelay(
                () -> log.info("固定延迟任务执行: {}", message),
                initialDelay,
                delay,
                TimeUnit.SECONDS
        );
    }
}
