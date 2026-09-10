package com.chunyuw.encrypt.handler;

import com.chunyuw.encrypt.annotation.Encrypted;
import com.chunyuw.encrypt.dto.EncryptedResponse;
import com.chunyuw.encrypt.service.EncryptService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 加密响应体处理器
 * 用于自动加密返回的数据
 *
 * @author reagan
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class EncryptedResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private final EncryptService encryptService;
    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 检查方法或类是否有@Encrypted注解
        return returnType.hasMethodAnnotation(Encrypted.class) ||
                returnType.getContainingClass().isAnnotationPresent(Encrypted.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {

        try {
            // 获取@Encrypted注解
            Encrypted encrypted = returnType.getMethodAnnotation(Encrypted.class);
            if (encrypted == null) {
                encrypted = returnType.getContainingClass().getAnnotation(Encrypted.class);
            }

            // 检查是否启用加密
            if (!encrypted.enabled()) {
                return body;
            }

            // 如果body已经是EncryptedResponse，直接返回
            // 使用 JDK 16+ Pattern Matching for instanceof
            if (body instanceof EncryptedResponse) {
                return body;
            }

            // 将响应对象转换为JSON字符串
            // 使用 JDK 16+ Pattern Matching for instanceof
            String jsonString;
            if (body instanceof String str) {
                jsonString = str;
            } else {
                jsonString = objectMapper.writeValueAsString(body);
            }

            // 加密响应数据
            return encryptService.encryptResponse(jsonString);

        } catch (Exception e) {
            log.error("加密响应数据失败", e);
            // 如果加密失败，返回原始响应
            return body;
        }
    }
}

