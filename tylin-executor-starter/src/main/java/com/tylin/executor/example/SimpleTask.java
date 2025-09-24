package com.tylin.executor.example;

import com.tylin.executor.task.AbstractTask;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * 简单任务示例
 * 
 * <p>演示如何创建和实现任务接口的简单示例。
 * 该任务模拟一个需要一定时间处理的业务操作。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@Slf4j
public class SimpleTask extends AbstractTask<String> {

    /**
     * 任务处理时间（毫秒）
     */
    private final long processingTime;

    /**
     * 任务数据
     */
    private final String data;

    /**
     * 构造函数
     * 
     * @param taskName 任务名称
     * @param processingTime 处理时间（毫秒）
     * @param data 任务数据
     */
    public SimpleTask(String taskName, long processingTime, String data) {
        super(taskName);
        this.processingTime = processingTime;
        this.data = data;
    }

    /**
     * 构造函数（带优先级）
     * 
     * @param taskName 任务名称
     * @param priority 任务优先级
     * @param processingTime 处理时间（毫秒）
     * @param data 任务数据
     */
    public SimpleTask(String taskName, int priority, long processingTime, String data) {
        super(taskName, priority);
        this.processingTime = processingTime;
        this.data = data;
    }

    /**
     * 构造函数（带超时时间）
     * 
     * @param taskName 任务名称
     * @param priority 任务优先级
     * @param timeout 超时时间（毫秒）
     * @param processingTime 处理时间（毫秒）
     * @param data 任务数据
     */
    public SimpleTask(String taskName, int priority, long timeout, long processingTime, String data) {
        super(taskName, priority, timeout);
        this.processingTime = processingTime;
        this.data = data;
    }

    @Override
    public String execute() throws RuntimeException {
        log.info("开始执行任务: {}, 数据: {}, 处理时间: {}ms", getTaskName(), data, processingTime);
        
        try {
            // 模拟任务处理时间
            TimeUnit.MILLISECONDS.sleep(processingTime);
            
            // 模拟任务处理逻辑
            String result = "任务[" + getTaskName() + "]处理完成，数据: " + data + 
                           ", 处理时间: " + processingTime + "ms";
            
            log.info("任务执行完成: {}", result);
            return result;
            
        } catch (InterruptedException e) {
            log.warn("任务被中断: {}", getTaskName());
            Thread.currentThread().interrupt();
            throw new RuntimeException("任务被中断", e);
        } catch (Exception e) {
            log.error("任务执行失败: {}", getTaskName(), e);
            throw new RuntimeException("任务执行失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void beforeExecute() {
        log.debug("任务执行前准备: {}", getTaskName());
    }

    @Override
    public void afterExecute(String result, Throwable exception) {
        if (exception != null) {
            log.error("任务执行后处理异常: {}, 异常: {}", getTaskName(), exception.getMessage());
        } else {
            log.debug("任务执行后处理完成: {}, 结果: {}", getTaskName(), result);
        }
    }

    /**
     * 获取任务数据
     * 
     * @return 任务数据
     */
    public String getData() {
        return data;
    }

    /**
     * 获取处理时间
     * 
     * @return 处理时间（毫秒）
     */
    public long getProcessingTime() {
        return processingTime;
    }
}
