package com.tylin.executor.config;

import com.tylin.executor.core.TaskExecutor;
import com.tylin.executor.core.impl.DisruptorTaskExecutor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 执行器自动配置类
 * 
 * <p>Spring Boot自动配置类，负责根据配置自动创建和配置执行器相关的Bean。
 * 支持条件化配置，只有在启用执行器功能时才会生效。</p>
 * 
 * <p>主要功能：
 * <ul>
 *   <li>自动配置执行器属性</li>
 *   <li>创建任务执行器Bean</li>
 *   <li>配置线程池和Disruptor参数</li>
 * </ul></p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(ExecutorProperties.class)
@ConditionalOnProperty(prefix = "app.executor", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ExecutorAutoConfiguration {

    /**
     * 创建任务执行器Bean
     * 
     * <p>创建DisruptorTaskExecutor实例，该执行器结合了Disruptor的高性能事件处理
     * 和ThreadPoolExecutor的灵活线程管理能力。</p>
     * 
     * <p>只有在Spring容器中不存在TaskExecutor Bean时才会创建。</p>
     * 
     * @return 配置好的任务执行器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public TaskExecutor taskExecutor() {
        return new DisruptorTaskExecutor();
    }
}
