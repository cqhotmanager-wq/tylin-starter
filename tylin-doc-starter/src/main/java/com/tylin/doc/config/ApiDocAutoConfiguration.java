package com.tylin.doc.config;

import com.tylin.doc.properties.ApiDocProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * ApiDoc 自动配置类 - 使用 SpringDoc OpenAPI
 *
 * @author reagan
 */
@Configuration
@ConditionalOnClass({ApiDocConfiguration.class})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "app.doc", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(ApiDocProperties.class)
@Import({ApiDocConfiguration.class})
public class ApiDocAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ApiDocProperties ApiDocProperties() {
        return new ApiDocProperties();
    }
}
