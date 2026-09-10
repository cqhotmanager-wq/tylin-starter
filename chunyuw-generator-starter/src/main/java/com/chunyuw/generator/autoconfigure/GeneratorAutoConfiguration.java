package com.chunyuw.generator.autoconfigure;

import com.chunyuw.generator.CosIdGenerator;
import com.chunyuw.generator.IdGenerator;
import com.chunyuw.generator.config.IdProperties;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 唯一 ID 生成器自动配置类。
 *
 * <p>Spring Boot 自动配置类，负责在默认条件下创建基于 CosId 的统一 ID 生成器，
 * 并保持用户自定义实现优先。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@AutoConfiguration
@EnableConfigurationProperties(IdProperties.class)
@ConditionalOnProperty(prefix = "app.generator", name = "enabled", havingValue = "true", matchIfMissing = true)
public class GeneratorAutoConfiguration {
    /**
     * 创建唯一 ID 生成器 Bean。
     *
     * <p>仅当容器中不存在 `IdGenerator` 实现时才会创建默认实现。</p>
     *
     * @param properties    ID 生成器配置
     * @param redisTemplate Redis 模板，号段模式使用
     * @return CosId 生成器实例
     */
    @Bean
    @ConditionalOnMissingBean(IdGenerator.class)
    public IdGenerator idGenerator(IdProperties properties,
                                   ObjectProvider<RedisTemplate<String, Object>> redisTemplate) {
        return new CosIdGenerator(properties, redisTemplate.getIfAvailable());
    }
}
