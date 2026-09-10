package com.chunyuw.common.exception.handler;

import com.chunyuw.common.constant.HttpStatus;
import com.chunyuw.common.exception.GlobalException;
import com.chunyuw.common.exception.ServiceException;
import com.chunyuw.common.response.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器。
 *
 * <p>将业务异常、校验异常和系统异常统一转换为项目标准响应，避免控制层重复处理异常。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     *
     * @param e 业务异常
     * @return 统一错误响应
     */
    @ExceptionHandler(GlobalException.class)
    public Result<?> handleGlobalException(GlobalException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.failure(e.getCode() == null ? HttpStatus.ERROR : e.getCode(), e.getMessage());
    }

    /**
     * 处理请求参数校验失败。
     *
     * @param e 参数校验异常
     * @return 统一错误响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        String errorMsg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数校验异常: {}", errorMsg);
        return Result.failure(HttpStatus.BAD_REQUEST, errorMsg);
    }

    /**
     * 处理未分类系统异常，避免向客户端暴露堆栈。
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.failure(HttpStatus.ERROR, "服务器内部错误，请联系管理员");
    }

    /**
     * 处理服务异常。
     *
     * @param e 服务异常
     * @return 统一错误响应
     */
    @ExceptionHandler(ServiceException.class)
    public Result<?> handleServiceException(ServiceException e) {
        log.error("服务器异常", e);
        return Result.failure(e.getCode() == null ? HttpStatus.ERROR : e.getCode(), e.getMessage());
    }
}

