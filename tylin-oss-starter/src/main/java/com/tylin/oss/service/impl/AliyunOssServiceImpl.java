package com.tylin.oss.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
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
import java.net.URL;
import java.util.Date;

/**
 * 阿里云OSS服务实现
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "tylin.oss.type", havingValue = "aliyun")
public class AliyunOssServiceImpl implements OssService {

    @Autowired
    private OssProperties ossProperties;

    private OSS ossClient;

    @PostConstruct
    public void init() {
        OssProperties.Aliyun config = ossProperties.getAliyun();
        ossClient = new OSSClientBuilder().build(
                config.getEndpoint(),
                config.getAccessKeyId(),
                config.getAccessKeySecret()
        );
        log.info("阿里云OSS客户端初始化成功，endpoint: {}", config.getEndpoint());
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
            log.info("阿里云OSS客户端已关闭");
        }
    }

    @Override
    public String uploadFile(String objectKey, InputStream inputStream, String contentType) {
        try {
            ossClient.putObject(ossProperties.getAliyun().getBucketName(), objectKey, inputStream);
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("阿里云OSS上传文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public String uploadFile(String objectKey, byte[] data, String contentType) {
        try {
            ossClient.putObject(ossProperties.getAliyun().getBucketName(), objectKey, new java.io.ByteArrayInputStream(data));
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("阿里云OSS上传文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public InputStream downloadFile(String objectKey) {
        try {
            OSSObject ossObject = ossClient.getObject(ossProperties.getAliyun().getBucketName(), objectKey);
            return ossObject.getObjectContent();
        } catch (Exception e) {
            log.error("阿里云OSS下载文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public void downloadFile(String objectKey, OutputStream outputStream) {
        try (InputStream inputStream = downloadFile(objectKey)) {
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            log.error("阿里云OSS下载文件到输出流失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public boolean deleteFile(String objectKey) {
        try {
            ossClient.deleteObject(ossProperties.getAliyun().getBucketName(), objectKey);
            return true;
        } catch (Exception e) {
            log.error("阿里云OSS删除文件失败，objectKey: {}", objectKey, e);
            return false;
        }
    }

    @Override
    public String getFileUrl(String objectKey) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000); // 1小时后过期
            URL url = ossClient.generatePresignedUrl(ossProperties.getAliyun().getBucketName(), objectKey, expiration);
            return url.toString();
        } catch (Exception e) {
            log.error("阿里云OSS生成文件URL失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("生成文件URL失败", e);
        }
    }

    @Override
    public String getFileUrl(String objectKey, long expireSeconds) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000);
            URL url = ossClient.generatePresignedUrl(ossProperties.getAliyun().getBucketName(), objectKey, expiration);
            return url.toString();
        } catch (Exception e) {
            log.error("阿里云OSS生成文件URL失败，objectKey: {}, expireSeconds: {}", objectKey, expireSeconds, e);
            throw new RuntimeException("生成文件URL失败", e);
        }
    }

    @Override
    public boolean fileExists(String objectKey) {
        try {
            return ossClient.doesObjectExist(ossProperties.getAliyun().getBucketName(), objectKey);
        } catch (Exception e) {
            log.error("阿里云OSS检查文件是否存在失败，objectKey: {}", objectKey, e);
            return false;
        }
    }

    @Override
    public long getFileSize(String objectKey) {
        try {
            OSSObject ossObject = ossClient.getObject(ossProperties.getAliyun().getBucketName(), objectKey);
            return ossObject.getObjectMetadata().getContentLength();
        } catch (Exception e) {
            log.error("阿里云OSS获取文件大小失败，objectKey: {}", objectKey, e);
            return -1;
        }
    }

    @Override
    public String getContentType(String objectKey) {
        try {
            OSSObject ossObject = ossClient.getObject(ossProperties.getAliyun().getBucketName(), objectKey);
            return ossObject.getObjectMetadata().getContentType();
        } catch (Exception e) {
            log.error("阿里云OSS获取文件内容类型失败，objectKey: {}", objectKey, e);
            return null;
        }
    }

    @Override
    public String getOssType() {
        return "aliyun";
    }
}
