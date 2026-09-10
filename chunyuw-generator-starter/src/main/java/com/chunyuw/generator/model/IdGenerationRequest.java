package com.chunyuw.generator.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 业务场景主键生成请求。
 *
 * <p>该对象用于承载订单、工单、设备、任务等不同业务场景的编号参数，调用方可以通过前缀、场景码、
 * 日期片段、补零宽度和后缀组合生成更具语义的唯一主键。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdGenerationRequest {
    /**
     * 业务场景编码。
     */
    private String sceneCode;

    /**
     * 编号前缀。
     */
    private String prefix;

    /**
     * 编号后缀。
     */
    private String suffix;

    /**
     * 各段之间的分隔符。
     */
    @Builder.Default
    private String separator = "-";

    /**
     * 日期格式。
     */
    @Builder.Default
    private String datePattern = "yyyyMMdd";

    /**
     * 唯一序号的最小宽度。
     */
    @Builder.Default
    private Integer sequenceWidth = 0;

    /**
     * 用于格式化日期的业务时间。
     */
    private LocalDateTime businessTime;

    /**
     * 创建仅包含场景码的请求。
     *
     * @param sceneCode 业务场景编码
     * @return 请求对象
     */
    public static IdGenerationRequest ofScene(String sceneCode) {
        return builder().sceneCode(sceneCode).build();
    }
}
