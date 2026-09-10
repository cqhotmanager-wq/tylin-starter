package com.chunyuw.timeseries.exception;

import com.chunyuw.timeseries.client.TimeseriesBackendFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 时序数据库异常。
 *
 * @author reagan
 */
public final class TimeseriesException extends RuntimeException {

    /**
     * 创建一个时序数据库异常。
     *
     * @param message 异常信息
     * @param cause 根因
     */
    public TimeseriesException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 创建一个时序数据库异常。
     *
     * @param message 异常信息
     */
    public TimeseriesException(String message) {
        super(message);
    }

    /**
     * 创建不支持的后端异常。
     *
     * @param backend 后端名称
     * @param factories 可用工厂
     * @return 异常
     */
    public static TimeseriesException unsupportedBackend(String backend, List<TimeseriesBackendFactory> factories) {
        String supported = factories.stream()
                .map(TimeseriesBackendFactory::backend)
                .collect(Collectors.joining(", "));
        return new TimeseriesException("不支持的时序数据库后端：" + backend + "，当前可用后端：" + supported);
    }

    /**
     * 创建初始化失败异常。
     *
     * @param message 异常信息
     * @param cause 根因
     * @return 异常
     */
    public static TimeseriesException initializationFailed(String message, Throwable cause) {
        return new TimeseriesException(message, cause);
    }

    /**
     * 创建运行失败异常。
     *
     * @param message 异常信息
     * @param cause 根因
     * @return 异常
     */
    public static TimeseriesException operationFailed(String message, Throwable cause) {
        return new TimeseriesException(message, cause);
    }
}
