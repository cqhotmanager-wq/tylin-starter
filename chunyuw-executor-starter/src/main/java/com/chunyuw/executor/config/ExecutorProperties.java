package com.chunyuw.executor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 执行器配置属性类
 *
 * <p>定义了线程池和Disruptor的配置参数，支持通过配置文件或环境变量进行配置。
 * 配置前缀为 {@code app.executor}，支持热更新。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "app.executor")
@Data
public class ExecutorProperties {

    /**
     * 线程池配置
     */
    private final ThreadPool threadPool = new ThreadPool();
    /**
     * Disruptor配置
     */
    private final Disruptor disruptor = new Disruptor();
    /**
     * 是否启用执行器功能
     * <p>默认值为true，设置为false时整个执行器功能将被禁用</p>
     */
    private boolean enabled = true;

    /**
     * 线程池配置类
     */
    @Data
    public static class ThreadPool {
        /**
         * 核心线程数
         * <p>线程池中保持活跃的最小线程数，默认值为CPU核心数</p>
         */
        private int corePoolSize = Runtime.getRuntime().availableProcessors();

        /**
         * 最大线程数
         * <p>线程池中允许的最大线程数，默认值为CPU核心数 * 2</p>
         */
        private int maxPoolSize = Runtime.getRuntime().availableProcessors() * 2;

        /**
         * 线程空闲时间（秒）
         * <p>超过核心线程数的线程在空闲时的最大存活时间，默认值为60秒</p>
         */
        private long keepAliveTime = 60L;

        /**
         * 队列容量
         * <p>任务队列的最大容量，默认值为1000</p>
         */
        private int queueCapacity = 1000;

        /**
         * 线程名前缀
         * <p>线程池中线程的名称前缀，默认值为"chunyuw-executor-"</p>
         */
        private String threadNamePrefix = "chunyuw-executor-";

        /**
         * 是否允许核心线程超时
         * <p>是否允许核心线程在空闲时超时，默认值为false</p>
         */
        private boolean allowCoreThreadTimeOut = false;

        /**
         * 拒绝策略
         * <p>任务被拒绝时的处理策略，可选值：abort、caller_runs、discard、discard_oldest</p>
         */
        private String rejectionPolicy = "caller_runs";
    }

    /**
     * Disruptor配置类
     */
    @Data
    public static class Disruptor {
        /**
         * Ring Buffer大小
         * <p>必须是2的幂次方，默认值为1024</p>
         */
        private int bufferSize = 1024;

        /**
         * 消费者线程数
         * <p>处理事件的消费者线程数，默认值为CPU核心数</p>
         */
        private int consumerThreads = Runtime.getRuntime().availableProcessors();

        /**
         * 生产者类型
         * <p>生产者类型：single（单生产者）、multi（多生产者），默认值为single</p>
         */
        private String producerType = "single";

        /**
         * 等待策略
         * <p>等待策略：blocking、yielding、sleeping、busy_spin，默认值为blocking</p>
         */
        private String waitStrategy = "blocking";

        /**
         * 是否启用多生产者
         * <p>是否启用多生产者模式，默认值为false</p>
         */
        private boolean multiProducer = false;
    }
}
