package com.chunyuw.generator.strategy;

import com.chunyuw.generator.config.IdProperties;
import me.ahoo.cosid.IdGenerator;
import me.ahoo.cosid.segment.IdSegment;
import me.ahoo.cosid.segment.SegmentChainId;
import me.ahoo.cosid.segment.concurrent.PrefetchWorkerExecutorService;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 号段链模式策略。
 *
 * @author reagan
 * @since 1.0.0
 */
public final class SegmentChainIdDelegateStrategy extends AbstractIdDelegateStrategy {

    public SegmentChainIdDelegateStrategy() {
        super("segment-chain", "segmentchain");
    }

    @Override
    public IdGenerator create(IdProperties properties, RedisTemplate<String, Object> redisTemplate) {
        return new SegmentChainId(
                IdSegment.TIME_TO_LIVE_FOREVER,
                SegmentChainId.DEFAULT_SAFE_DISTANCE,
                createDistributor(properties, redisTemplate),
                new PrefetchWorkerExecutorService(
                        PrefetchWorkerExecutorService.DEFAULT_PREFETCH_PERIOD, 1, true));
    }
}
