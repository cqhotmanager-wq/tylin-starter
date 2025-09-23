package com.tylin.common.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    /**
     * 应用名称
     */
    private static String appName;

    /**
     * 版本号
     */
    private static String appVersion;

    /**
     * 唯一编码
     */
    private static String appCode;

    /**
     * 上传根目录
     */
    private static String uploadRoot;

    /**
     * 图片文件路径
     */
    private static String imageRoot;

    /**
     * 文档文件路径
     */
    private static String docRoot;

    public static String getAppName() {
        return appName;
    }

    public static void setAppName(String appName) {
        AppConfig.appName = appName;
    }

    public static String getAppVersion() {
        return appVersion;
    }

    public static void setAppVersion(String appVersion) {
        AppConfig.appVersion = appVersion;
    }

    public static String getAppCode() {
        return appCode;
    }

    public static void setAppCode(String appCode) {
        AppConfig.appCode = appCode;
    }

    public static String getUploadRoot() {
        return uploadRoot;
    }

    public static void setUploadRoot(String uploadRoot) {
        AppConfig.uploadRoot = uploadRoot;
    }

    public static String getImageRoot() {
        return imageRoot;
    }

    public static void setImageRoot(String imageRoot) {
        AppConfig.imageRoot = imageRoot;
    }

    public static String getDocRoot() {
        return docRoot;
    }

    public static void setDocRoot(String docRoot) {
        AppConfig.docRoot = docRoot;
    }
}
