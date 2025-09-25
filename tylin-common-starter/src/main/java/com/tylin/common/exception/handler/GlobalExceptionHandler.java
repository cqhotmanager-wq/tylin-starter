package com.tylin.common.exception.handler;

import com.tylin.common.constant.HttpStatus;
import com.tylin.common.exception.GlobalException;
import com.tylin.common.exception.ServiceException;
import com.tylin.common.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 处理自定义业务异常
    @ExceptionHandler(GlobalException.class)
    public ApiResponse<?> handleGlobalException(GlobalException e) {
        log.warn("业务异常: {}", e.getMessage());
        return ApiResponse.error(HttpStatus.ERROR, e.getMessage());
    }

    // 处理参数校验异常（例如 @Valid 校验失败）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<?> handleValidationException(MethodArgumentNotValidException e) {
        String errorMsg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数校验异常: {}", errorMsg);
        return ApiResponse.error(400, errorMsg);
    }

    // 处理系统异常
    /*@ExceptionHandler(Exception.class)
    public ApiResponse<?> handleException(Exception e) {
        log.error("系统异常", e);
        return ApiResponse.error(HttpStatus.ERROR, "服务器内部错误，请联系管理员");
    }
*/
    // 处理系统异常
    @ExceptionHandler(ServiceException.class)
    public ApiResponse<?> handleException(ServiceException e) {
        log.error("服务器异常", e);
        return ApiResponse.error(e.getCode(), e.getMessage());
    }


}

