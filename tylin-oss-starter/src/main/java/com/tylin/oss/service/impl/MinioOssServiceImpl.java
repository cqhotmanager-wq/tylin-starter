package com.tylin.oss.service.impl;

import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.http.Method;
import com.tylin.oss.config.OssProperties;
import com.tylin.oss.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.TimeUnit;

/**
 * MinIO服务实现
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "tylin.oss.type", havingValue = "minio")
public class MinioOssServiceImpl implements OssService {

    @Autowired
    private OssProperties ossProperties;

    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        OssProperties.Minio config = ossProperties.getMinio();
        minioClient = MinioClient.builder()
                .endpoint(config.getEndpoint())
                .credentials(config.getAccessKey(), config.getSecretKey())
                .build();
        log.info("MinIO客户端初始化成功，endpoint: {}", config.getEndpoint());
    }

    @PreDestroy
    public void destroy() {
        // MinIO客户端不需要显式关闭
        log.info("MinIO客户端已关闭");
    }

    @Override
    public String uploadFile(String objectKey, InputStream inputStream, String contentType) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(ossProperties.getMinio().getBucketName())
                            .object(objectKey)
                            .stream(inputStream, inputStream.available(), -1)
                            .contentType(contentType)
                            .build()
            );
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("MinIO上传文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public String uploadFile(String objectKey, byte[] data, String contentType) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(ossProperties.getMinio().getBucketName())
                            .object(objectKey)
                            .stream(new java.io.ByteArrayInputStream(data), data.length, -1)
                            .contentType(contentType)
                            .build()
            );
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("MinIO上传文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public InputStream downloadFile(String objectKey) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(ossProperties.getMinio().getBucketName())
                            .object(objectKey)
                            .build()
            );
        } catch (Exception e) {
            log.error("MinIO下载文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public void downloadFile(String objectKey, OutputStream outputStream) {
        try (InputStream inputStream = downloadFile(objectKey)) {
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            log.error("MinIO下载文件到输出流失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public boolean deleteFile(String objectKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(ossProperties.getMinio().getBucketName())
                            .object(objectKey)
                            .build()
            );
            return true;
        } catch (Exception e) {
            log.error("MinIO删除文件失败，objectKey: {}", objectKey, e);
            return false;
        }
    }

    @Override
    public String getFileUrl(String objectKey) {
        try {
            // MinIO直接构造访问URL，因为MinIO通常不需要预签名
            String endpoint = ossProperties.getMinio().getEndpoint();
            String bucketName = ossProperties.getMinio().getBucketName();
            
            // 移除http://或https://前缀
            if (endpoint.startsWith("http://")) {
                endpoint = endpoint.substring(7);
            } else if (endpoint.startsWith("https://")) {
                endpoint = endpoint.substring(8);
            }
            
            return String.format("http://%s/%s/%s", endpoint, bucketName, objectKey);
        } catch (Exception e) {
            log.error("MinIO生成文件URL失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("生成文件URL失败", e);
        }
    }

    @Override
    public String getFileUrl(String objectKey, long expireSeconds) {
        try {
            // MinIO直接构造访问URL，忽略过期时间参数
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("MinIO生成文件URL失败，objectKey: {}, expireSeconds: {}", objectKey, expireSeconds, e);
            throw new RuntimeException("生成文件URL失败", e);
        }
    }

    @Override
    public boolean fileExists(String objectKey) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(ossProperties.getMinio().getBucketName())
                            .object(objectKey)
                            .build()
            );
            return true;
        } catch (ErrorResponseException e) {
            if (e.errorResponse().code().equals("NoSuchKey")) {
                return false;
            }
            log.error("MinIO检查文件是否存在失败，objectKey: {}", objectKey, e);
            return false;
        } catch (Exception e) {
            log.error("MinIO检查文件是否存在失败，objectKey: {}", objectKey, e);
            return false;
        }
    }

    @Override
    public long getFileSize(String objectKey) {
        try {
            StatObjectResponse stat = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(ossProperties.getMinio().getBucketName())
                            .object(objectKey)
                            .build()
            );
            return stat.size();
        } catch (Exception e) {
            log.error("MinIO获取文件大小失败，objectKey: {}", objectKey, e);
            return -1;
        }
    }

    @Override
    public String getContentType(String objectKey) {
        try {
            StatObjectResponse stat = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(ossProperties.getMinio().getBucketName())
                            .object(objectKey)
                            .build()
            );
            return stat.contentType();
        } catch (Exception e) {
            log.error("MinIO获取文件内容类型失败，objectKey: {}", objectKey, e);
            return null;
        }
    }

    @Override
    public String getOssType() {
        return "minio";
    }
}
