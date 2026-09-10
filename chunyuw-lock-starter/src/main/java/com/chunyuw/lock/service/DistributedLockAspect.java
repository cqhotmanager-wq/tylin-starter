package com.chunyuw.lock.service;

import com.chunyuw.lock.annotation.DistributedLock;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 注解锁切面，负责 key 解析、获取和所有权释放。
 */
@Aspect
public class DistributedLockAspect implements AutoCloseable {
    private final RedissonClient client;
    private final SpelExpressionParser parser = new SpelExpressionParser();
    private final AtomicBoolean accepting = new AtomicBoolean(true);

    public DistributedLockAspect(RedissonClient client) {
        this.client = client;
    }

    @Around("@annotation(lock)")
    public Object around(ProceedingJoinPoint point, DistributedLock lock) throws Throwable {
        if (!accepting.get()) {
            throw new IllegalStateException("分布式锁服务已关闭");
        }
        Object[] args = point.getArgs();
        String key = resolveKey(lock.key(), args);
        if (key == null || key.isBlank()) throw new IllegalArgumentException("分布式锁 key 不能为空");
        RLock redisLock = client.getLock(key);
        boolean acquired = redisLock.tryLock(lock.waitTime(), lock.leaseTime(), TimeUnit.SECONDS);
        if (!acquired) throw new IllegalStateException("获取分布式锁超时");
        try {
            return point.proceed();
        } finally {
            if (redisLock.isHeldByCurrentThread()) redisLock.unlock();
        }
    }

    /**
     * 关闭期间拒绝新的加锁请求；已进入业务方法的请求由 finally 正常释放。
     */
    @Override
    public void close() {
        accepting.set(false);
    }

    public String resolveKey(String expression, Object[] args) {
        if (!expression.contains("#")) return expression;
        StandardEvaluationContext context = new StandardEvaluationContext();
        for (int i = 0; i < args.length; i++) context.setVariable("arg" + i, args[i]);
        return parser.parseExpression(expression).getValue(context, String.class);
    }
}
