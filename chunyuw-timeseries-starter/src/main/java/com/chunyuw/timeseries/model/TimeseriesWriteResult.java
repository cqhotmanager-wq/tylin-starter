package com.chunyuw.timeseries.model;

import java.time.Instant;

/**
 * 单条时序写入结果。
 *
 * @param backend 后端名称
 * @param metric 指标名
 * @param timestamp 时间戳
 * @param success 是否成功
 * @author reagan
 */
public record TimeseriesWriteResult(String backend, String metric, Instant timestamp, boolean success) {
}
