package com.chunyuw.generator;

import com.chunyuw.generator.config.IdProperties;
import com.chunyuw.generator.model.IdGenerationRequest;
import com.chunyuw.generator.strategy.IdDelegateStrategy;
import com.chunyuw.generator.strategy.SegmentChainIdDelegateStrategy;
import com.chunyuw.generator.strategy.SegmentIdDelegateStrategy;
import com.chunyuw.generator.strategy.SnowflakeIdDelegateStrategy;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 基于 CosId 的统一 ID 生成器。
 *
 * <p>该实现支持雪花、号段和号段链模式，同时在不暴露底层实现的前提下，允许调用方通过业务场景参数
 * 生成带语义的主键编号。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public final class CosIdGenerator implements IdGenerator {
    private static final String DEFAULT_SEPARATOR = "-";
    private static final String DEFAULT_DATE_PATTERN = "yyyyMMdd";
    private final me.ahoo.cosid.IdGenerator delegate;
    private final int maxBatchSize;
    private final Map<String, IdProperties.SceneTemplate> sceneTemplates;
    private final List<IdDelegateStrategy> strategies = List.of(
            new SnowflakeIdDelegateStrategy(),
            new SegmentIdDelegateStrategy(),
            new SegmentChainIdDelegateStrategy());

    /**
     * 根据配置创建 CosId 生成器。
     *
     * @param properties 生成器配置
     */
    public CosIdGenerator(IdProperties properties) {
        this(properties, null);
    }

    /**
     * 根据配置创建 CosId 生成器，并为号段模式注入 Redis。
     *
     * @param properties 生成器配置
     * @param redisTemplate Redis 模板，号段模式使用
     */
    public CosIdGenerator(IdProperties properties, RedisTemplate<String, Object> redisTemplate) {
        this.maxBatchSize = properties.getMaxBatchSize();
        this.delegate = createDelegate(properties, redisTemplate);
        this.sceneTemplates = Collections.unmodifiableMap(normalizeSceneTemplates(properties.getScenes()));
    }

    private me.ahoo.cosid.IdGenerator createDelegate(IdProperties properties,
                                                     RedisTemplate<String, Object> redisTemplate) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(properties.getMode()))
                .findFirst()
                .map(strategy -> strategy.create(properties, redisTemplate))
                .orElseThrow(() -> new IllegalArgumentException("app.generator.mode 仅支持 snowflake、segment 或 segment-chain"));
    }

    @Override
    public long generate() {
        return delegate.generate();
    }

    @Override
    public String generateAsString() {
        return delegate.generateAsString();
    }

    @Override
    public String generateBusinessId(IdGenerationRequest request) {
        BusinessTemplate template = resolveTemplate(request);
        String uniquePart = formatUniquePart(delegate.generate(), template.sequenceWidth());
        List<String> segments = new ArrayList<>(5);

        if (hasText(template.prefix())) {
            segments.add(template.prefix());
        }
        if (hasText(template.sceneCode())) {
            segments.add(template.sceneCode());
        }
        if (hasText(template.datePattern())) {
            segments.add(formatBusinessTime(template.businessTime(), template.datePattern()));
        }
        segments.add(uniquePart);
        if (hasText(template.suffix())) {
            segments.add(template.suffix());
        }
        return String.join(template.separator(), segments);
    }

    @Override
    public List<Long> generateBatch(int size) {
        if (size < 1 || size > maxBatchSize) {
            throw new IllegalArgumentException("批量数量必须在 1 到 " + maxBatchSize + " 之间");
        }
        List<Long> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add(generate());
        }
        return result;
    }

    private Map<String, IdProperties.SceneTemplate> normalizeSceneTemplates(Map<String, IdProperties.SceneTemplate> scenes) {
        if (scenes == null || scenes.isEmpty()) {
            return Map.of();
        }
        Map<String, IdProperties.SceneTemplate> normalized = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, IdProperties.SceneTemplate> entry : scenes.entrySet()) {
            String sceneCode = normalizeSceneCode(entry.getKey());
            IdProperties.SceneTemplate template = entry.getValue();
            if (template == null) {
                throw new IllegalArgumentException("app.generator.scenes." + sceneCode + " 不能为空");
            }
            if (!hasText(sceneCode)) {
                throw new IllegalArgumentException("app.generator.scenes 的场景编码不能为空");
            }
            if (!template.isEnabled()) {
                continue;
            }
            validateSceneTemplate(sceneCode, template);
            normalized.put(sceneCode, template);
        }
        return normalized;
    }

    private void validateSceneTemplate(String sceneCode, IdProperties.SceneTemplate template) {
        if (template.getSequenceWidth() < 0 || template.getSequenceWidth() > 32) {
            throw new IllegalArgumentException("app.generator.scenes." + sceneCode + ".sequence-width 必须在 0 到 32 之间");
        }
        if (hasText(template.getDatePattern())) {
            try {
                DateTimeFormatter.ofPattern(template.getDatePattern());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("app.generator.scenes." + sceneCode + ".date-pattern 非法", ex);
            }
        }
        if (!hasText(template.getSeparator())) {
            throw new IllegalArgumentException("app.generator.scenes." + sceneCode + ".separator 不能为空");
        }
    }

    private BusinessTemplate resolveTemplate(IdGenerationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("业务场景请求不能为空");
        }
        String sceneCode = normalizeSceneCode(request.getSceneCode());
        if (!hasText(sceneCode)) {
            throw new IllegalArgumentException("业务场景编码不能为空");
        }

        IdProperties.SceneTemplate configured = sceneTemplates.get(sceneCode);
        String prefix = firstText(request.getPrefix(), configured == null ? null : configured.getPrefix());
        String suffix = firstText(request.getSuffix(), configured == null ? null : configured.getSuffix());
        String separator = firstText(request.getSeparator(), configured == null ? null : configured.getSeparator(), DEFAULT_SEPARATOR);
        String datePattern = firstText(request.getDatePattern(), configured == null ? null : configured.getDatePattern(), DEFAULT_DATE_PATTERN);
        int sequenceWidth = resolveSequenceWidth(request.getSequenceWidth(), configured);
        LocalDateTime businessTime = request.getBusinessTime() == null ? LocalDateTime.now() : request.getBusinessTime();

        validateResolvedTemplate(sceneCode, separator, datePattern, sequenceWidth);
        return new BusinessTemplate(sceneCode, prefix, suffix, separator, datePattern, sequenceWidth, businessTime);
    }

    private void validateResolvedTemplate(String sceneCode, String separator, String datePattern, int sequenceWidth) {
        if (!hasText(separator)) {
            throw new IllegalArgumentException("业务场景 " + sceneCode + " 的分隔符不能为空");
        }
        if (sequenceWidth < 0 || sequenceWidth > 32) {
            throw new IllegalArgumentException("业务场景 " + sceneCode + " 的补零宽度必须在 0 到 32 之间");
        }
        try {
            DateTimeFormatter.ofPattern(datePattern);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("业务场景 " + sceneCode + " 的日期格式非法", ex);
        }
    }

    private int resolveSequenceWidth(Integer sequenceWidth, IdProperties.SceneTemplate configured) {
        if (sequenceWidth != null) {
            return sequenceWidth;
        }
        return configured == null ? 0 : configured.getSequenceWidth();
    }

    private String formatBusinessTime(LocalDateTime businessTime, String datePattern) {
        return businessTime.format(DateTimeFormatter.ofPattern(datePattern));
    }

    private String formatUniquePart(long uniqueId, int sequenceWidth) {
        String uniquePart = Long.toString(uniqueId);
        if (sequenceWidth <= 0 || uniquePart.length() >= sequenceWidth) {
            return uniquePart;
        }
        return "0".repeat(sequenceWidth - uniquePart.length()) + uniquePart;
    }

    private String firstText(String primary, String secondary) {
        return firstText(primary, secondary, null);
    }

    private String firstText(String primary, String secondary, String fallback) {
        if (hasText(primary)) {
            return primary.trim();
        }
        if (hasText(secondary)) {
            return secondary.trim();
        }
        return fallback;
    }

    private String normalizeSceneCode(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * 业务场景模板解析结果。
     *
     * @param sceneCode 场景编码
     * @param prefix 编号前缀
     * @param suffix 编号后缀
     * @param separator 分隔符
     * @param datePattern 日期格式
     * @param sequenceWidth 唯一序号宽度
     * @param businessTime 业务时间
     */
    private record BusinessTemplate(String sceneCode,
                                    String prefix,
                                    String suffix,
                                    String separator,
                                    String datePattern,
                                    int sequenceWidth,
                                    LocalDateTime businessTime) {
    }
}
