package com.tylin.common.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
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


}
