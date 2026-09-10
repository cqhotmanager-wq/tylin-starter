package com.chunyuw.common.response;

import com.chunyuw.common.constant.HttpStatus;
import org.slf4j.MDC;

/**
 * 统一 API 响应结果封装。
 *
 * <p>使用 record 表达纯数据载体，便于在 JDK 25 下保持不可变语义和简洁序列化。</p>
 *
 * @param code 响应状态码
 * @param message 响应消息
 * @param data 响应数据
 * @param traceId 链路追踪标识
 * @param <T> 响应数据类型
 * @author reagan
 */
public record ApiResponse<T>(Integer code, String message, T data, String traceId) {

    /**
     * 创建成功响应。
     *
     * @param data 响应数据
     * @param <T> 数据类型
     * @return 成功响应对象
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(HttpStatus.SUCCESS, "success", data, currentTraceId());
    }

    /**
     * 创建错误响应。
     *
     * @param code 错误状态码
     * @param message 错误消息
     * @param <T> 数据类型
     * @return 错误响应对象
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        return new ApiResponse<>(code, message, null, currentTraceId());
    }

    /**
     * 创建带显式链路标识的成功响应。
     *
     * @param data 响应数据
     * @param traceId 链路追踪标识
     * @param <T> 数据类型
     * @return 成功响应对象
     */
    public static <T> ApiResponse<T> success(T data, String traceId) {
        return new ApiResponse<>(HttpStatus.SUCCESS, "success", data, traceId);
    }

    /**
     * 创建带显式链路标识的错误响应。
     *
     * @param code 错误状态码
     * @param message 错误消息
     * @param traceId 链路追踪标识
     * @param <T> 数据类型
     * @return 错误响应对象
     */
    public static <T> ApiResponse<T> error(Integer code, String message, String traceId) {
        return new ApiResponse<>(code, message, null, traceId);
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 响应状态码
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 响应消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 响应数据
     */
    public T getData() {
        return data;
    }

    /**
     * 兼容旧式 JavaBean 读取方式。
     *
     * @return 链路追踪标识
     */
    public String getTraceId() {
        return traceId;
    }

    private static String currentTraceId() {
        String traceId = MDC.get("traceId");
        return traceId == null || traceId.isBlank() ? null : traceId;
    }
}
