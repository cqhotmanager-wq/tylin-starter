package com.tylin.request.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.request.handler.EncryptedResponseBodyAdvice;
import com.tylin.request.resolver.EncryptedRequestArgumentResolver;
import com.tylin.request.service.EncryptService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.encrypt", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EncryptAutoConfiguration implements WebMvcConfigurer {
    
    private final EncryptService encryptService;
    private final ObjectMapper objectMapper;
    
    /**
     * 注册加密请求参数解析器
     */
    @Bean
    public EncryptedRequestArgumentResolver encryptedRequestArgumentResolver() {
        return new EncryptedRequestArgumentResolver(encryptService, objectMapper);
    }
    
    /**
     * 注册加密响应体处理器
     */
    @Bean
    public EncryptedResponseBodyAdvice encryptedResponseBodyAdvice() {
        return new EncryptedResponseBodyAdvice(encryptService, objectMapper);
    }
    
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(encryptedRequestArgumentResolver());
    }
}
