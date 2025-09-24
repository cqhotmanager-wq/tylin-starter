package com.tylin.doc.config;

import com.tylin.doc.properties.ApiDocProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger 配置类 - 使用 SpringDoc OpenAPI
 *
 * @author reagan
 */
@Configuration
@EnableConfigurationProperties(ApiDocProperties.class)
@ConditionalOnProperty(prefix = "app.doc", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ApiDocConfiguration {

    @Autowired
    private ApiDocProperties swaggerProperties;

    /**
     * 创建 OpenAPI 配置
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(swaggerProperties.getTitle())
                        .description(swaggerProperties.getDescription())
                        .version(swaggerProperties.getVersion())
                        .contact(new Contact()
                                .name(swaggerProperties.getContactName())
                                .email(swaggerProperties.getContactEmail())
                                .url(swaggerProperties.getContactUrl()))
                        .license(new License()
                                .name(swaggerProperties.getLicense())
                                .url(swaggerProperties.getLicenseUrl()))
                        .termsOfService(swaggerProperties.getTermsOfServiceUrl()));
    }
}
