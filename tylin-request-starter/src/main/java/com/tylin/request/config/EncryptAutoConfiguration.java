package com.tylin.request.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.request.handler.EncryptedResponseBodyAdvice;
import com.tylin.request.resolver.EncryptedRequestArgumentResolver;
import com.tylin.request.service.EncryptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 加密自动配置类
 * 用于注册加密相关的组件
 * 
 * @author reagan
 */
@Configuration
@EnableConfigurationProperties(EncryptConfig.class)
public class EncryptAutoConfiguration implements WebMvcConfigurer {
    
    private final ObjectMapper objectMapper;
    private EncryptedRequestArgumentResolver encryptedRequestArgumentResolver;
    
    public EncryptAutoConfiguration(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    /**
     * 注册加密服务
     */
    @Bean
    public EncryptService encryptService(EncryptConfig encryptConfig) {
        return new EncryptService(encryptConfig);
    }
    
    /**
     * 注册加密请求参数解析器
     */
    @Bean
    public EncryptedRequestArgumentResolver encryptedRequestArgumentResolver(
            EncryptService encryptService) {
        EncryptedRequestArgumentResolver resolver = new EncryptedRequestArgumentResolver(encryptService, objectMapper);
        this.encryptedRequestArgumentResolver = resolver;
        return resolver;
    }
    
    /**
     * 注册加密响应体处理器
     */
    @Bean
    public EncryptedResponseBodyAdvice encryptedResponseBodyAdvice(
            EncryptService encryptService) {
        return new EncryptedResponseBodyAdvice(encryptService, objectMapper);
    }
    
    @Autowired
    public void setEncryptedRequestArgumentResolver(EncryptedRequestArgumentResolver encryptedRequestArgumentResolver) {
        this.encryptedRequestArgumentResolver = encryptedRequestArgumentResolver;
    }
    
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        if (encryptedRequestArgumentResolver != null) {
            resolvers.add(encryptedRequestArgumentResolver);
        }
    }
}
