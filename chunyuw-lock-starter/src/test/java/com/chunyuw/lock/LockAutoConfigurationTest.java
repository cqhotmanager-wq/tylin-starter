package com.chunyuw.lock;

import com.chunyuw.lock.autoconfigure.LockAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class LockAutoConfigurationTest {
    @Test
    void disabledPropertyDoesNotCreateClient() {
        new ApplicationContextRunner().withUserConfiguration(LockAutoConfiguration.class)
                .withPropertyValues("app.lock.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(org.redisson.api.RedissonClient.class));
    }
}
