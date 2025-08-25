package com.tylin.oss.config;

import com.tylin.oss.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * OSS自动配置类
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(OssProperties.class)
@ConditionalOnClass(OssService.class)
public class OssAutoConfiguration {

    @PostConstruct
    public void init() {
        log.info("OSS自动配置初始化完成");
        log.info("支持的OSS类型: aliyun, tencent, minio");
        log.info("请通过配置 tylin.oss.type 来选择具体的OSS实现");
    }
}
