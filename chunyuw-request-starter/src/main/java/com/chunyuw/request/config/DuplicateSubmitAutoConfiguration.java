package com.chunyuw.request.config;

import com.chunyuw.request.filter.DuplicateSubmitFilter;
import com.chunyuw.request.service.RequestFingerprintService;
import com.chunyuw.request.storage.DuplicateSubmitStorage;
import com.chunyuw.request.storage.MemoryDuplicateSubmitStorage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 防重复提交自动配置类
 *
 * @author chunyuw
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(DuplicateSubmitConfig.class)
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

