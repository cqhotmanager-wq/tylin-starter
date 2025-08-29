package com.tylin.scheduler.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tech.powerjob.worker.PowerJobWorker;
import tech.powerjob.worker.common.PowerJobWorkerConfig;
import tech.powerjob.worker.core.processor.ProcessResult;
import tech.powerjob.worker.core.processor.TaskContext;
import tech.powerjob.worker.core.processor.sdk.BasicProcessor;

/**
 * PowerJob配置类
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "app.scheduler.powerjob", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(SchedulerProperties.class)
public class PowerJobConfig {
    
    @Autowired
    private SchedulerProperties schedulerProperties;
    
    /**
     * 配置PowerJob Worker
     */
    @Bean
    public PowerJobWorker powerJobWorker() {
        SchedulerProperties.PowerJobProperties config = schedulerProperties.getPowerjob();
        
        PowerJobWorkerConfig workerConfig = new PowerJobWorkerConfig();
        
        // 设置基本配置
        workerConfig.setAppName(config.getAppName());
        workerConfig.setPort(config.getPort());
        workerConfig.setServerAddress(config.getServerAddress());
        
        // 设置协议配置
        if (config.getProtocol() != null) {
            try {
                // 这里需要根据PowerJob的Protocol枚举来设置
                // 暂时使用字符串，实际使用时可能需要转换为枚举
                log.info("设置协议: {}", config.getProtocol());
            } catch (Exception e) {
                log.warn("设置协议失败: {}", config.getProtocol(), e);
            }
        }
        
        // 设置性能配置
        workerConfig.setMaxResultLength(config.getMaxResultLength());
        workerConfig.setAllowLazyConnectServer(config.isAllowLazyConnectServer());
        workerConfig.setMaxAppendedWfContextLength(config.getMaxAppendedWfContextLength());
        
        // 设置标签
        if (config.getTag() != null && !config.getTag().trim().isEmpty()) {
            workerConfig.setTag(config.getTag());
        }
        
        // 设置任务数量限制
        if (config.getMaxLightweightTaskNum() != null) {
            workerConfig.setMaxLightweightTaskNum(config.getMaxLightweightTaskNum());
        }
        if (config.getMaxHeavyweightTaskNum() != null) {
            workerConfig.setMaxHeavyweightTaskNum(config.getMaxHeavyweightTaskNum());
        }
        
        // 设置健康报告间隔
        if (config.getHealthReportInterval() != null) {
            workerConfig.setHealthReportInterval(config.getHealthReportInterval());
        }
        
        log.info("PowerJob Worker配置完成: appName={}, serverAddress={}, port={}, maxResultLength={}, tag={}", 
                config.getAppName(), config.getServerAddress(), config.getPort(), 
                config.getMaxResultLength(), config.getTag());
        
        return new PowerJobWorker(workerConfig);
    }
    
    /**
     * 示例处理器
     */
    @Bean
    public BasicProcessor exampleProcessor() {
        return new BasicProcessor() {
            @Override
            public ProcessResult process(TaskContext context) throws Exception {
                log.info("执行示例任务，任务ID: {}, 任务参数: {}", 
                        context.getJobId(), context.getJobParams());
                
                // 模拟任务执行
                Thread.sleep(1000);
                
                return new ProcessResult(true, "任务执行成功");
            }
        };
    }
}
