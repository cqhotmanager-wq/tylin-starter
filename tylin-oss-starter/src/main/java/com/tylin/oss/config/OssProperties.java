package com.tylin.oss.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * OSS配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.oss")
public class OssProperties {

    /**
     * OSS类型：aliyun, tencent, minio
     */
    private String type = "aliyun";

    /**
     * 阿里云OSS配置
     */
    private Aliyun aliyun = new Aliyun();

    /**
     * 腾讯云COS配置
     */
    private Tencent tencent = new Tencent();

    /**
     * MinIO配置
     */
    private Minio minio = new Minio();

    @Data
    public static class Aliyun {
        /**
         * 访问密钥ID
         */
        private String accessKeyId;
        
        /**
         * 访问密钥Secret
         */
        private String accessKeySecret;
        
        /**
         * OSS服务端点
         */
        private String endpoint;
        
        /**
         * 存储桶名称
         */
        private String bucketName;
        
        /**
         * 区域
         */
        private String region;
    }

    @Data
    public static class Tencent {
        /**
         * 访问密钥ID
         */
        private String secretId;
        
        /**
         * 访问密钥Key
         */
        private String secretKey;
        
        /**
         * 存储桶名称
         */
        private String bucketName;
        
        /**
         * 区域
         */
        private String region;
        
        /**
         * 应用ID
         */
        private String appId;
    }

    @Data
    public static class Minio {
        /**
         * 访问密钥ID
         */
        private String accessKey;
        
        /**
         * 访问密钥Secret
         */
        private String secretKey;
        
        /**
         * 服务端点
         */
        private String endpoint;
        
        /**
         * 存储桶名称
         */
        private String bucketName;
        
        /**
         * 是否使用HTTPS
         */
        private boolean secure = false;
    }
}
