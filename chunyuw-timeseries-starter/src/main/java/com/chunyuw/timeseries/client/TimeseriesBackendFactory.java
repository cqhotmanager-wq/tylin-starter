package com.chunyuw.timeseries.client;

import com.chunyuw.timeseries.config.TimeseriesProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 时序数据库后端工厂。
 * <p>
 * 通过工厂模式和多态扩展不同的时序库实现，调用方始终只面向 {@link TimeseriesClient}。
 *
 * @author reagan
 */
public interface TimeseriesBackendFactory {

    /**
     * 获取后端标识。
     *
     * @return 后端标识
     */
    String backend();

    /**
     * 创建对应后端的时序客户端。
     *
     * @param properties 时序配置
     * @param objectMapper JSON 序列化器
     * @return 时序客户端
     */
    TimeseriesClient create(TimeseriesProperties properties, ObjectMapper objectMapper);
}
