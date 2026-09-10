package com.chunyuw.timeseries.client;

import com.chunyuw.timeseries.model.TimeseriesBatchWriteResult;
import com.chunyuw.timeseries.model.TimeseriesPoint;
import com.chunyuw.timeseries.model.TimeseriesQuery;
import com.chunyuw.timeseries.model.TimeseriesWriteResult;

import java.util.Collection;
import java.util.List;

/**
 * 时序数据库统一访问接口。
 * <p>
 * 业务代码只需要依赖此接口即可完成写入、批量写入和查询，不应直接依赖具体时序库客户端。
 *
 * @author reagan
 */
public interface TimeseriesClient extends AutoCloseable {

    /**
     * 获取当前客户端后端名称。
     *
     * @return 后端名称
     */
    String backend();

    /**
     * 写入一条时序点。
     *
     * @param point 时序点
     * @return 写入结果
     */
    TimeseriesWriteResult write(TimeseriesPoint point);

    /**
     * 批量写入时序点。
     *
     * @param points 时序点集合
     * @return 批量写入结果
     */
    TimeseriesBatchWriteResult writeBatch(Collection<TimeseriesPoint> points);

    /**
     * 查询时序点。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<TimeseriesPoint> query(TimeseriesQuery query);

    @Override
    void close();
}
