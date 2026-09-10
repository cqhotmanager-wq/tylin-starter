package com.chunyuw.timeseries.model;

import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Map;

/**
 * 单条时序点。
 *
 * @param metric 指标名
 * @param timestamp 时间戳
 * @param tags 标签
 * @param fields 指标值
 * @author reagan
 */
public record TimeseriesPoint(String metric, Instant timestamp, Map<String, String> tags, Map<String, Object> fields) {

    public TimeseriesPoint {
        if (!StringUtils.hasText(metric)) {
            throw new IllegalArgumentException("metric 不能为空");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp 不能为空");
        }
        tags = tags == null ? Map.of() : Map.copyOf(tags);
        fields = fields == null ? Map.of() : Map.copyOf(fields);
    }
}
