package com.chunyuw.generator.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * CosId 唯一 ID 生成配置。
 *
 * <p>该配置既支持基础 ID 生成，也支持按业务场景定义前缀、后缀和格式模板，从而生成更具语义的主键
 * 编号。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@Data
@Validated
@ConfigurationProperties(prefix = "app.generator")
public class IdProperties {
    private boolean enabled = true;
    /**
     * 支持 snowflake、segment、segment-chain。
     */
    @NotBlank
    private String mode = "snowflake";
    @Min(0)
    @Max(1023)
    private int nodeId;
    @NotBlank
    private String clockBackwards = "exception";
    @Min(1)
    @Max(1000)
    private int maxBatchSize = 100;
    private long segmentStep = 1000;

    /**
     * 按业务场景定义的编号模板。
     */
    @Valid
    private Map<String, SceneTemplate> scenes = new LinkedHashMap<>();

    /**
     * 业务场景编号模板。
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SceneTemplate {
        /**
         * 编号前缀。
         */
        @Size(max = 32)
        private String prefix;

        /**
         * 编号后缀。
         */
        @Size(max = 32)
        private String suffix;

        /**
         * 日期格式。
         */
        @Size(max = 32)
        private String datePattern = "yyyyMMdd";

        /**
         * 分隔符。
         */
        @NotBlank
        private String separator = "-";

        /**
         * 最小补零宽度。
         */
        @Min(0)
        @Max(32)
        private int sequenceWidth = 0;

        /**
         * 是否启用该场景模板。
         */
        private boolean enabled = true;
    }

}
