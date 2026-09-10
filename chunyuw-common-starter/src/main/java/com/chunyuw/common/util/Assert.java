package com.chunyuw.common.util;

import com.chunyuw.common.constant.HttpStatus;
import com.chunyuw.common.exception.ServiceException;

/**
 * 常用业务断言工具，失败时抛出统一业务异常。
 */
public final class Assert {
    private Assert() {
    }

    public static <T> T notNull(T value, String message) {
        if (value == null) throw new ServiceException(message, HttpStatus.BAD_REQUEST);
        return value;
    }

    public static String notBlank(String value, String message) {
        if (value == null || value.isBlank()) throw new ServiceException(message, HttpStatus.BAD_REQUEST);
        return value;
    }

    public static void isTrue(boolean condition, String message) {
        if (!condition) throw new ServiceException(message, HttpStatus.BAD_REQUEST);
    }
}
