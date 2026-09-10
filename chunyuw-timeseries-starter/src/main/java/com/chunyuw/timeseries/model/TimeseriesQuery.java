package com.chunyuw.timeseries.model;

import java.time.Instant;

/**
 * 时序查询条件。
 *
 * @param metric 指标名，可为空表示查询所有指标
 * @param startTime 起始时间
 * @param endTime 结束时间
 * @param limit 返回条数上限
 * @author reagan
 */
public record TimeseriesQuery(String metric, Instant startTime, Instant endTime, int limit) {

    public TimeseriesQuery {
        if (startTime == null) {
            throw new IllegalArgumentException("startTime 不能为空");
        }
        if (endTime == null) {
            throw new IllegalArgumentException("endTime 不能为空");
        }
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("startTime 不能晚于 endTime");
        }
        if (limit <= 0) {
            throw new IllegalArgumentException("limit 必须大于 0");
        }
    }
}
