package com.tylin.request.resolver;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.common.annotation.Encrypted;
import com.tylin.request.dto.EncryptedRequest;
import com.tylin.request.service.EncryptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.servlet.http.HttpServletRequest;

/**
 * 加密请求参数解析器
 * 用于自动解析加密参数并转换为指定的DTO类型
 * 
 * @author reagan
 */
@Slf4j
@RequiredArgsConstructor
public class EncryptedRequestArgumentResolver implements HandlerMethodArgumentResolver {
    
    private final EncryptService encryptService;
    private final ObjectMapper objectMapper;
    
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 检查方法或类是否有@Encrypted注解
        return parameter.hasMethodAnnotation(Encrypted.class) || 
               parameter.getContainingClass().isAnnotationPresent(Encrypted.class);
    }
    
    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        
        // 获取@Encrypted注解
        Encrypted encrypted = parameter.getMethodAnnotation(Encrypted.class);
        if (encrypted == null) {
            encrypted = parameter.getContainingClass().getAnnotation(Encrypted.class);
        }
        
        // 检查是否启用加密
        if (!encrypted.enabled()) {
            return null;
        }
        
        try {
            // 读取请求体
            String requestBody = getRequestBody(request);
            if (requestBody == null || requestBody.trim().isEmpty()) {
                throw new RuntimeException("请求体不能为空");
            }
            
            // 解析加密请求
            EncryptedRequest encryptedRequest = objectMapper.readValue(requestBody, EncryptedRequest.class);
            
            // 解密数据
            String decryptedJson = encryptService.decryptRequest(encryptedRequest);
            
            // 转换为目标类型
            Class<?> targetType = parameter.getParameterType();
            if (targetType == String.class) {
                return decryptedJson;
            } else {
                return objectMapper.readValue(decryptedJson, targetType);
            }
            
        } catch (Exception e) {
            log.error("解析加密参数失败", e);
            throw new RuntimeException("解析加密参数失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 获取请求体内容
     * 
     * @param request HTTP请求
     * @return 请求体内容
     */
    private String getRequestBody(HttpServletRequest request) {
        try {
            // 这里可以根据实际需求实现请求体读取逻辑
            // 例如使用InputStreamReader读取
            return request.getReader().lines().reduce("", String::concat);
        } catch (Exception e) {
            log.error("读取请求体失败", e);
            throw new RuntimeException("读取请求体失败", e);
        }
    }
}
