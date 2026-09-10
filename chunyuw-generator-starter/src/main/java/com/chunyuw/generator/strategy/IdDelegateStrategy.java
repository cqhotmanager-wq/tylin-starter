package com.chunyuw.generator.strategy;

import com.chunyuw.generator.config.IdProperties;
import me.ahoo.cosid.IdGenerator;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * CosId 生成策略。
 *
 * <p>不同的 CosId 模式通过各自的策略实现创建底层生成器，避免在统一入口中堆叠条件分支。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public interface IdDelegateStrategy {

    /**
     * 判断是否支持指定模式。
     *
     * @param mode 模式名称
     * @return 是否支持
     */
    boolean supports(String mode);

    /**
     * 创建底层 CosId 生成器。
     *
     * @param properties 配置
     * @param redisTemplate Redis 模板
     * @return CosId 生成器
     */
    IdGenerator create(IdProperties properties, RedisTemplate<String, Object> redisTemplate);
}
