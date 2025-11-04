package com.tylin.request.config;

import com.tylin.request.filter.DuplicateSubmitFilter;
import com.tylin.request.service.RequestFingerprintService;
import com.tylin.request.storage.DuplicateSubmitStorage;
import com.tylin.request.storage.MemoryDuplicateSubmitStorage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 防重复提交自动配置类
 * 
 * @author tylin
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(DuplicateSubmitConfig.class)
@ConditionalOnProperty(prefix = "app.duplicate-submit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DuplicateSubmitAutoConfiguration {
    
    /**
     * 注册请求指纹生成服务
     */
    @Bean
    public RequestFingerprintService requestFingerprintService() {
        return new RequestFingerprintService();
    }
    
    /**
     * 注册内存存储
     */
    @Bean
    @ConditionalOnMissingBean(DuplicateSubmitStorage.class)
    public DuplicateSubmitStorage memoryDuplicateSubmitStorage() {
        return new MemoryDuplicateSubmitStorage();
    }
    
    /**
     * 注册防重复提交过滤器
     */
    @Bean
    public FilterRegistrationBean<DuplicateSubmitFilter> duplicateSubmitFilterRegistration(
            DuplicateSubmitConfig config,
            RequestFingerprintService fingerprintService,
            DuplicateSubmitStorage storage) {
        
        FilterRegistrationBean<DuplicateSubmitFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new DuplicateSubmitFilter(config, fingerprintService, storage));
        registration.addUrlPatterns("/*");
        registration.setName("duplicateSubmitFilter");
        registration.setOrder(1); // 设置过滤器顺序，确保在其他过滤器之前执行
        
        return registration;
    }
}

