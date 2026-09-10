package com.chunyuw.generator.strategy;

import com.chunyuw.generator.config.IdProperties;
import me.ahoo.cosid.IdGenerator;
import me.ahoo.cosid.snowflake.MillisecondSnowflakeId;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 雪花模式策略。
 *
 * @author reagan
 * @since 1.0.0
 */
public final class SnowflakeIdDelegateStrategy extends AbstractIdDelegateStrategy {

    public SnowflakeIdDelegateStrategy() {
        super("snowflake");
    }

    @Override
    public IdGenerator create(IdProperties properties, RedisTemplate<String, Object> redisTemplate) {
        return new MillisecondSnowflakeId(properties.getNodeId());
    }
}
