package com.tylin.swagger.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Swagger 配置属性
 *
 * @author tylin
 */
@ConfigurationProperties(prefix = "app.swagger")
public class SwaggerProperties {

    /**
     * 是否启用 Swagger
     */
    private boolean enabled = true;

    /**
     * API 文档标题
     */
    private String title = "API Documentation";

    /**
     * API 文档描述
     */
    private String description = "API Documentation for Tylin Application";

    /**
     * API 版本
     */
    private String version = "1.0.0";

    /**
     * 联系人姓名
     */
    private String contactName = "Tylin Team";

    /**
     * 联系人邮箱
     */
    private String contactEmail = "contact@tylin.com";

    /**
     * 联系人网址
     */
    private String contactUrl = "https://www.tylin.com";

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
    private String termsOfServiceUrl = "https://www.tylin.com/terms";

    /**
     * 扫描的基础包路径
     */
    private String basePackage = "com.tylin";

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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactUrl() {
        return contactUrl;
    }

    public void setContactUrl(String contactUrl) {
        this.contactUrl = contactUrl;
    }

    public String getLicense() {
        return license;
    }

    public void setLicense(String license) {
        this.license = license;
    }

    public String getLicenseUrl() {
        return licenseUrl;
    }

    public void setLicenseUrl(String licenseUrl) {
        this.licenseUrl = licenseUrl;
    }

    public String getTermsOfServiceUrl() {
        return termsOfServiceUrl;
    }

    public void setTermsOfServiceUrl(String termsOfServiceUrl) {
        this.termsOfServiceUrl = termsOfServiceUrl;
    }

    public String getBasePackage() {
        return basePackage;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }

    public String getPathMapping() {
        return pathMapping;
    }

    public void setPathMapping(String pathMapping) {
        this.pathMapping = pathMapping;
    }

    public boolean isUiEnabled() {
        return uiEnabled;
    }

    public void setUiEnabled(boolean uiEnabled) {
        this.uiEnabled = uiEnabled;
    }

    public String getUiPath() {
        return uiPath;
    }

    public void setUiPath(String uiPath) {
        this.uiPath = uiPath;
    }

    public String getApiDocsPath() {
        return apiDocsPath;
    }

    public void setApiDocsPath(String apiDocsPath) {
        this.apiDocsPath = apiDocsPath;
    }
}
