package com.chunyuw.lock;

import com.chunyuw.lock.service.DistributedLockAspect;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LockAspectKeyTest {
    @Test
    void resolvesSpelArgumentKey() {
        var client = (RedissonClient) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{RedissonClient.class}, (proxy, method, args) -> null);
        var aspect = new DistributedLockAspect(client);
        assertEquals("order-42", aspect.resolveKey("'order-' + #arg0", new Object[]{42}));
        assertEquals("fixed", aspect.resolveKey("fixed", new Object[0]));
    }
}
