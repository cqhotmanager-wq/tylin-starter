package com.chunyuw.doc.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Swagger 配置属性
 *
 * @author reagan
 */
@ConfigurationProperties(prefix = "app.doc")
@Data
public class ApiDocProperties {


    /**
     * API 文档标题
     */
    private String title = "API Documentation";

    /**
     * API 文档描述
     */
    private String description = "API Documentation for chunyuw Application";

    /**
     * API 版本
     */
    private String version = "1.0.0";

    /**
     * 联系人姓名
     */
    private String contactName = "chunyuw Team";

    /**
     * 联系人邮箱
     */
    private String contactEmail = "contact@chunyuw.com";

    /**
     * 联系人网址
     */
    private String contactUrl = "https://www.chunyuw.com";

    /**
     * 许可证名称
     */
    private String license = "Apache License 2.0";

    /**
     * 许可证网址
     */
    private String licenseUrl = "https://www.apache.org/licenses/LICENSE-2.0";

    /**
     * 服务条款网址
     */
    private String termsOfServiceUrl = "https://www.chunyuw.com/terms";

    /**
     * 扫描的基础包路径
     */
    private String basePackage = "com.chunyuw";

    /**
     * 扫描的路径
     */
    private String pathMapping = "/";

    /**
     * 是否启用 Swagger UI
     */
    private boolean uiEnabled = true;

    /**
     * Swagger UI 访问路径
     */
    private String uiPath = "/swagger-ui.html";

    /**
     * API 文档 JSON 路径
     */
    private String apiDocsPath = "/v2/api-docs";

}
