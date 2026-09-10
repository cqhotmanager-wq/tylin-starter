package com.chunyuw.generator.strategy;

import com.chunyuw.generator.config.IdProperties;
import me.ahoo.cosid.IdGenerator;
import me.ahoo.cosid.segment.DefaultSegmentId;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 号段模式策略。
 *
 * @author reagan
 * @since 1.0.0
 */
public final class SegmentIdDelegateStrategy extends AbstractIdDelegateStrategy {

    public SegmentIdDelegateStrategy() {
        super("segment");
    }

    @Override
    public IdGenerator create(IdProperties properties, RedisTemplate<String, Object> redisTemplate) {
        return new DefaultSegmentId(createDistributor(properties, redisTemplate));
    }
}
