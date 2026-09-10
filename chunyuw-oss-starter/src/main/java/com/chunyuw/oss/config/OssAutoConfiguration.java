package com.chunyuw.oss.config;

import com.chunyuw.oss.service.OssService;
import com.chunyuw.oss.service.impl.AliyunOssServiceImpl;
import com.chunyuw.oss.service.impl.MinioOssServiceImpl;
import com.chunyuw.oss.service.impl.TencentOssServiceImpl;
import com.chunyuw.oss.util.OssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OSS自动配置类
 */
@Slf4j
@Configuration
@ConditionalOnClass(OssService.class)
@EnableConfigurationProperties(OssProperties.class)
public class OssAutoConfiguration {

    public OssAutoConfiguration() {
        log.info("OssAutoConfiguration initialized");
    }

    /**
     * 阿里云OSS服务实现
     */
    @Bean
    @ConditionalOnProperty(name = "app.oss.type", havingValue = "aliyun", matchIfMissing = true)
    @ConditionalOnMissingBean(OssService.class)
    public OssService aliyunOssService(OssProperties ossProperties) {
        log.info("Creating AliyunOssService bean");
        return new AliyunOssServiceImpl(ossProperties);
    }

    /**
     * 腾讯云COS服务实现
     */
    @Bean
    @ConditionalOnProperty(name = "app.oss.type", havingValue = "tencent")
    @ConditionalOnMissingBean(OssService.class)
    public OssService tencentOssService(OssProperties ossProperties) {
        log.info("Creating TencentOssService bean");
        return new TencentOssServiceImpl(ossProperties);
    }

    /**
     * MinIO服务实现
     */
    @Bean
    @ConditionalOnProperty(name = "app.oss.type", havingValue = "minio")
    @ConditionalOnMissingBean(OssService.class)
    public OssService minioOssService(OssProperties ossProperties) {
        log.info("Creating MinioOssService bean");
        return new MinioOssServiceImpl(ossProperties);
    }

    /**
     * OSS工具类
     */
    @Bean
    @ConditionalOnBean(OssService.class)
    @ConditionalOnMissingBean(OssUtil.class)
    public OssUtil ossUtil(OssService ossService) {
        log.info("Creating OssUtil bean with OssService: {}", ossService.getClass().getSimpleName());
        return new OssUtil(ossService);
    }
}
