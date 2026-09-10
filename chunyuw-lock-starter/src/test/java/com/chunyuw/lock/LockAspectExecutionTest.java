package com.chunyuw.lock;

import com.chunyuw.lock.annotation.DistributedLock;
import com.chunyuw.lock.service.DistributedLockAspect;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LockAspectExecutionTest {
    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == long.class) return 0L;
        if (type == int.class) return 0;
        return null;
    }

    @Test
    void rejectsNewRequestsAfterClose() {
        var aspect = new DistributedLockAspect(null);
        aspect.close();
        var annotation = (DistributedLock) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{DistributedLock.class}, (proxy, method, args) -> switch (method.getName()) {
            case "key" -> "fixed";
            case "waitTime" -> 1L;
            case "leaseTime" -> -1L;
            case "annotationType" -> DistributedLock.class;
            default -> defaultValue(method.getReturnType());
        });
        var point = (ProceedingJoinPoint) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{ProceedingJoinPoint.class}, (proxy, method, args) -> method.getName().equals("getArgs") ? new Object[0] : null);
        var error = assertThrows(IllegalStateException.class, () -> aspect.around(point, annotation));
        assertEquals("分布式锁服务已关闭", error.getMessage());
    }

    @Test
    void releasesLockWhenBusinessMethodFails() throws Throwable {
        var unlocked = new AtomicBoolean();
        var lock = (RLock) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{RLock.class}, (proxy, method, args) -> switch (method.getName()) {
            case "tryLock", "isHeldByCurrentThread" -> true;
            case "unlock" -> {
                unlocked.set(true);
                yield null;
            }
            default -> defaultValue(method.getReturnType());
        });
        var client = (RedissonClient) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{RedissonClient.class}, (proxy, method, args) -> method.getName().equals("getLock") ? lock : defaultValue(method.getReturnType()));
        var point = (ProceedingJoinPoint) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{ProceedingJoinPoint.class}, (proxy, method, args) -> switch (method.getName()) {
            case "getArgs" -> new Object[0];
            case "proceed" -> throw new IllegalStateException("boom");
            default -> defaultValue(method.getReturnType());
        });
        var annotation = (DistributedLock) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{DistributedLock.class}, (proxy, method, args) -> switch (method.getName()) {
            case "key" -> "fixed";
            case "waitTime" -> 3L;
            case "leaseTime" -> -1L;
            case "annotationType" -> DistributedLock.class;
            default -> defaultValue(method.getReturnType());
        });
        assertThrows(IllegalStateException.class, () -> new DistributedLockAspect(client).around(point, annotation));
        org.junit.jupiter.api.Assertions.assertTrue(unlocked.get());
    }
}
