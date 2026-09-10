package com.chunyuw.encrypt.config;

import com.chunyuw.encrypt.handler.EncryptedResponseBodyAdvice;
import com.chunyuw.encrypt.resolver.EncryptedRequestArgumentResolver;
import com.chunyuw.encrypt.service.EncryptService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 加密自动配置类。
 *
 * <p>负责注册请求解密参数解析器和响应加密处理器；仅在 Web MVC 场景下启用，
 * 并且依赖容器中已有的 {@link ObjectMapper}。</p>
 *
 * @author reagan
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(ObjectMapper.class)
@EnableConfigurationProperties(EncryptConfig.class)
public class EncryptAutoConfiguration implements WebMvcConfigurer {

    private EncryptedRequestArgumentResolver encryptedRequestArgumentResolver;

    /**
     * 注册加密服务
     *
     * @param encryptConfig 加密配置
     * @return 加密服务
     */
    @Bean
    public EncryptService encryptService(EncryptConfig encryptConfig) {
        return new EncryptService(encryptConfig);
    }

    /**
     * 注册加密请求参数解析器
     *
     * @param encryptService 加密服务
     * @param objectMapper 对象映射器
     * @return 请求参数解析器
     */
    @Bean
    @ConditionalOnBean(ObjectMapper.class)
    public EncryptedRequestArgumentResolver encryptedRequestArgumentResolver(
            EncryptService encryptService,
            ObjectMapper objectMapper) {
        EncryptedRequestArgumentResolver resolver = new EncryptedRequestArgumentResolver(encryptService, objectMapper);
        this.encryptedRequestArgumentResolver = resolver;
        return resolver;
    }

    /**
     * 注册加密响应体处理器
     *
     * @param encryptService 加密服务
     * @param objectMapper 对象映射器
     * @return 响应体处理器
     */
    @Bean
    @ConditionalOnBean(ObjectMapper.class)
    public EncryptedResponseBodyAdvice encryptedResponseBodyAdvice(
            EncryptService encryptService,
            ObjectMapper objectMapper) {
        return new EncryptedResponseBodyAdvice(encryptService, objectMapper);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        if (encryptedRequestArgumentResolver != null) {
            resolvers.add(encryptedRequestArgumentResolver);
        }
    }
}

