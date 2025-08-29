package com.tylin.scheduler.processor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.powerjob.worker.core.processor.ProcessResult;
import tech.powerjob.worker.core.processor.TaskContext;
import tech.powerjob.worker.core.processor.sdk.BasicProcessor;

/**
 * PowerJob示例处理器
 */
@Slf4j
@Component
public class ExamplePowerJobProcessor implements BasicProcessor {
    
    @Override
    public ProcessResult process(TaskContext context) throws Exception {
        log.info("开始执行PowerJob任务，任务ID: {}, 任务参数: {}", 
                context.getJobId(), context.getJobParams());
        
        try {
            // 模拟任务执行
            String jobParams = context.getJobParams();
            if (jobParams != null && jobParams.contains("sleep")) {
                // 如果参数包含sleep，则模拟长时间执行
                Thread.sleep(5000);
                log.info("任务执行完成（包含sleep）");
            } else {
                // 普通任务执行
                Thread.sleep(1000);
                log.info("任务执行完成");
            }
            
            // 返回成功结果
            return new ProcessResult(true, "任务执行成功，时间: " + System.currentTimeMillis());
            
        } catch (Exception e) {
            log.error("任务执行失败", e);
            return new ProcessResult(false, "任务执行失败: " + e.getMessage());
        }
    }
}
