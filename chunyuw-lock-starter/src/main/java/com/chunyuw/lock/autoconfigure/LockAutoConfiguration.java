package com.chunyuw.lock.autoconfigure;

import com.chunyuw.lock.config.LockProperties;
import com.chunyuw.lock.service.DistributedLockAspect;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 分布式锁自动配置。
 */
@AutoConfiguration
@ConditionalOnClass(RedissonClient.class)
@ConditionalOnProperty(prefix = "app.lock", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(LockProperties.class)
public class LockAutoConfiguration {
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnMissingBean
    public RedissonClient redissonClient(LockProperties properties) {
        properties.validate();
        Config config = new Config();
        config.useSingleServer().setAddress(properties.getAddress()).setPassword(properties.getPassword());
        return Redisson.create(config);
    }

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean
    public DistributedLockAspect distributedLockAspect(RedissonClient client) {
        return new DistributedLockAspect(client);
    }
}
