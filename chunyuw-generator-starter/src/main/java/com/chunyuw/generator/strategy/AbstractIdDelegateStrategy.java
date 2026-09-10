package com.chunyuw.generator.strategy;

import com.chunyuw.generator.config.IdProperties;
import me.ahoo.cosid.segment.DefaultIdSegment;
import me.ahoo.cosid.segment.IdSegment;
import me.ahoo.cosid.segment.IdSegmentDistributor;
import me.ahoo.cosid.segment.grouped.GroupedKey;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * CosId 生成策略公共基类。
 *
 * <p>提供统一的模式判断、Redis 号段分配器和参数校验逻辑。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
abstract class AbstractIdDelegateStrategy implements IdDelegateStrategy {
    private final String[] aliases;

    AbstractIdDelegateStrategy(String... aliases) {
        this.aliases = aliases;
    }

    @Override
    public final boolean supports(String mode) {
        String normalized = normalize(mode);
        for (String alias : aliases) {
            if (normalize(alias).equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    protected final RedisSegmentDistributor createDistributor(IdProperties properties,
                                                              RedisTemplate<String, Object> redisTemplate) {
        if (properties.getSegmentStep() < 1) {
            throw new IllegalArgumentException("app.generator.segment-step 必须大于 0");
        }
        if (redisTemplate == null) {
            throw new IllegalStateException("CosId 号段模式需要 RedisTemplate");
        }
        return new RedisSegmentDistributor(redisTemplate, properties.getSegmentStep());
    }

    protected final String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    /**
     * Redis 号段分配器。
     */
    static final class RedisSegmentDistributor implements IdSegmentDistributor {
        private final long step;
        private final RedisTemplate<String, Object> redisTemplate;

        RedisSegmentDistributor(RedisTemplate<String, Object> redisTemplate, long step) {
            this.redisTemplate = redisTemplate;
            this.step = step;
        }

        @Override
        public String getNamespace() {
            return "chunyuw";
        }

        @Override
        public String getName() {
            return "generator";
        }

        @Override
        public long getStep() {
            return step;
        }

        @Override
        public long nextMaxId(long requestedStep) {
            Long value = redisTemplate.opsForValue().increment("chunyuw:generator:segment", requestedStep);
            if (value == null) {
                throw new IllegalStateException("Redis 号段递增失败");
            }
            return value;
        }

        @Override
        public GroupedKey group() {
            return GroupedKey.NEVER;
        }

        @Override
        public IdSegment nextIdSegment(long requestedStep) {
            long actualStep = requestedStep > 0 ? requestedStep : step;
            long max = nextMaxId(actualStep);
            return new DefaultIdSegment(max, actualStep);
        }
    }
}
