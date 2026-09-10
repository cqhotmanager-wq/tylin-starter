package com.chunyuw.timeseries.model;

import java.util.List;

/**
 * 批量时序写入结果。
 *
 * @param backend 后端名称
 * @param total 总数
 * @param successCount 成功数
 * @param failedIndexes 失败下标
 * @author reagan
 */
public record TimeseriesBatchWriteResult(String backend, int total, int successCount, List<Integer> failedIndexes) {

    public TimeseriesBatchWriteResult {
        failedIndexes = failedIndexes == null ? List.of() : List.copyOf(failedIndexes);
    }

    /**
     * 获取失败数量。
     *
     * @return 失败数量
     */
    public int failedCount() {
        return failedIndexes.size();
    }
}
