package com.chunyuw.common.response;

/**
 * 统一 API 响应模型。
 */
public record Result<T>(boolean success, int code, String message, T data) {
    public static <T> Result<T> success(T data) {
        return new Result<>(true, 0, "成功", data);
    }

    public static <T> Result<T> failure(int code, String message) {
        return new Result<>(false, code, message, null);
    }
}
