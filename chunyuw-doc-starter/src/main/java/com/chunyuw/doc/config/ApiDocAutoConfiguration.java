package com.chunyuw.doc.config;

import com.chunyuw.doc.properties.ApiDocProperties;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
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
@ConditionalOnClass({OpenAPI.class})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(ApiDocProperties.class)
public class ApiDocAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ApiDocProperties ApiDocProperties() {
        return new ApiDocProperties();
    }

    /**
     * 只有在 OpenAPI 类存在时才导入 ApiDocConfiguration
     */
    @Configuration
    @ConditionalOnClass({OpenAPI.class})
    @Import({ApiDocConfiguration.class})
    static class ApiDocConfigurationImport {
    }
}
