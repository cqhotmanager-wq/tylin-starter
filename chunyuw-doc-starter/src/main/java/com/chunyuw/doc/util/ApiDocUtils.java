package com.chunyuw.doc.util;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.tags.Tag;

import java.util.ArrayList;
import java.util.List;

/**
 * Swagger 工具类 - 使用 SpringDoc OpenAPI
 * 提供常用的 OpenAPI 配置方法
 *
 * @author reagan
 */
public class ApiDocUtils {

    /**
     * 创建默认的 OpenAPI 配置
     */
    public static OpenAPI createDefaultOpenAPI() {
        return new OpenAPI()
                .info(createDefaultInfo())
                .tags(createCommonTags());
    }

    /**
     * 创建带自定义信息的 OpenAPI 配置
     */
    public static OpenAPI createCustomOpenAPI(String title, String description, String version,
                                              String contactName, String contactUrl, String contactEmail,
                                              String license, String licenseUrl, String termsOfServiceUrl) {
        return new OpenAPI()
                .info(createCustomInfo(title, description, version, contactName, contactUrl, contactEmail, license, licenseUrl, termsOfServiceUrl))
                .tags(createCommonTags());
    }

    /**
     * 创建默认的 API 信息
     */
    public static Info createDefaultInfo() {
        return new Info()
                .title("API Documentation")
                .description("API Documentation for chunyuw Application")
                .version("1.0.0")
                .contact(new Contact()
                        .name("chunyuw Team")
                        .url("https://www.chunyuw.com")
                        .email("contact@chunyuw.com"))
                .license(new License()
                        .name("Apache License 2.0")
                        .url("https://www.apache.org/licenses/LICENSE-2.0"))
                .termsOfService("https://www.chunyuw.com/terms");
    }

    /**
     * 创建自定义的 API 信息
     */
    public static Info createCustomInfo(String title, String description, String version,
                                        String contactName, String contactUrl, String contactEmail,
                                        String license, String licenseUrl, String termsOfServiceUrl) {
        return new Info()
                .title(title)
                .description(description)
                .version(version)
                .contact(new Contact()
                        .name(contactName)
                        .url(contactUrl)
                        .email(contactEmail))
                .license(new License()
                        .name(license)
                        .url(licenseUrl))
                .termsOfService(termsOfServiceUrl);
    }

    /**
     * 创建常用的标签列表
     */
    public static List<Tag> createCommonTags() {
        List<Tag> tags = new ArrayList<>();
        tags.add(new Tag().name("用户管理").description("用户相关接口"));
        tags.add(new Tag().name("系统管理").description("系统相关接口"));
        tags.add(new Tag().name("文件管理").description("文件上传下载接口"));
        tags.add(new Tag().name("权限管理").description("权限相关接口"));
        tags.add(new Tag().name("数据管理").description("数据相关接口"));
        tags.add(new Tag().name("配置管理").description("配置相关接口"));
        return tags;
    }

    /**
     * 创建带自定义标签的 OpenAPI 配置
     */
    public static OpenAPI createOpenAPIWithTags(String title, String description, String version,
                                                String contactName, String contactUrl, String contactEmail,
                                                String license, String licenseUrl, String termsOfServiceUrl,
                                                List<Tag> customTags) {
        OpenAPI openAPI = new OpenAPI()
                .info(createCustomInfo(title, description, version, contactName, contactUrl, contactEmail, license, licenseUrl, termsOfServiceUrl));

        if (customTags != null && !customTags.isEmpty()) {
            openAPI.tags(customTags);
        } else {
            openAPI.tags(createCommonTags());
        }

        return openAPI;
    }

    /**
     * 添加标签到现有的 OpenAPI 配置
     */
    public static OpenAPI addTagsToOpenAPI(OpenAPI openAPI, List<Tag> tags) {
        if (tags != null && !tags.isEmpty()) {
            openAPI.tags(tags);
        }
        return openAPI;
    }

    /**
     * 创建单个标签
     */
    public static Tag createTag(String name, String description) {
        return new Tag().name(name).description(description);
    }
}
