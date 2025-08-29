package com.tylin.scheduler.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Arrays;

/**
 * 调度器配置属性
 */
@Data
@ConfigurationProperties(prefix = "app.scheduler")
public class SchedulerProperties {
    
    /**
     * 是否启用调度器
     */
    private boolean enabled = true;
    
    /**
     * PowerJob配置
     */
    private PowerJobProperties powerjob = new PowerJobProperties();
    
    /**
     * 简单定时任务配置
     */
    private SimpleTaskProperties simpleTask = new SimpleTaskProperties();
    
    /**
     * PowerJob配置属性
     * 基于PowerJobWorkerConfig的真实属性
     */
    @Data
    public static class PowerJobProperties {
        
        /**
         * 是否启用PowerJob
         */
        private boolean enabled = true;
        
        /**
         * 应用名称
         */
        private String appName = "app-scheduler";
        
        /**
         * Worker端口
         */
        private int port = 27777;
        
        /**
         * PowerJob服务器地址列表
         * 支持多个服务器地址配置
         */
        private List<String> serverAddress = Arrays.asList("127.0.0.1:7700");
        
        /**
         * 协议类型
         */
        private String protocol = "HTTP";
        
        /**
         * 最大结果长度
         */
        private int maxResultLength = 8192;
        
        /**
         * 是否允许延迟连接服务器
         */
        private boolean allowLazyConnectServer = false;
        
        /**
         * 最大追加工作流上下文长度
         */
        private int maxAppendedWfContextLength = 1024;
        
        /**
         * 标签
         */
        private String tag = "";
        
        /**
         * 最大轻量级任务数量
         */
        private Integer maxLightweightTaskNum = 100;
        
        /**
         * 最大重量级任务数量
         */
        private Integer maxHeavyweightTaskNum = 10;
        
        /**
         * 健康报告间隔（毫秒）
         */
        private Integer healthReportInterval = 10000;
        
        /**
         * 获取第一个服务器地址（兼容性方法）
         */
        public String getFirstServerAddress() {
            if (serverAddress != null && !serverAddress.isEmpty()) {
                return serverAddress.get(0);
            }
            return "127.0.0.1:7700";
        }
        
        /**
         * 检查是否配置了服务器地址
         */
        public boolean hasServerAddress() {
            return serverAddress != null && !serverAddress.isEmpty();
        }
    }
    
    /**
     * 简单定时任务配置属性
     * 注意：某些配置项在ScheduledThreadPoolExecutor中不存在
     */
    @Data
    public static class SimpleTaskProperties {
        
        /**
         * 是否启用简单定时任务
         */
        private boolean enabled = true;
        
        /**
         * 线程池大小
         */
        private int threadPoolSize = 5;
        
        /**
         * 线程名称前缀
         */
        private String threadNamePrefix = "simple-scheduler-";
        
        /**
         * 核心线程超时时间（秒）
         * 通过setKeepAliveTime和allowCoreThreadTimeOut实现
         */
        private int coreThreadTimeOut = 60;
        
        /**
         * 等待终止时间（秒）
         * 在shutdown时通过awaitTermination实现
         */
        private int awaitTerminationSeconds = 30;
    }
}
