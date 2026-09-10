package com.chunyuw.oss.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
import com.chunyuw.oss.config.OssProperties;
import com.chunyuw.oss.exception.OssException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.net.URL;
import java.util.Date;

/**
 * 阿里云 OSS 服务实现。
 */
@Slf4j
public class AliyunOssServiceImpl extends AbstractOssService {

    private OSS ossClient;

    public AliyunOssServiceImpl(OssProperties ossProperties) {
        super(ossProperties);
    }

    @PostConstruct
    public void init() {
        try {
            OssProperties.Aliyun config = ossProperties.getAliyun();

            // 验证配置参数
            if (config.getEndpoint() == null || config.getEndpoint().trim().isEmpty()) {
                throw OssException.configurationError("阿里云OSS endpoint 配置缺失");
            }
            if (config.getAccessKeyId() == null || config.getAccessKeyId().trim().isEmpty()) {
                throw OssException.configurationError("阿里云OSS accessKeyId 配置缺失");
            }
            if (config.getAccessKeySecret() == null || config.getAccessKeySecret().trim().isEmpty()) {
                throw OssException.configurationError("阿里云OSS accessKeySecret 配置缺失");
            }
            if (ossProperties.getBucketName() == null || ossProperties.getBucketName().trim().isEmpty()) {
                throw OssException.configurationError("阿里云OSS bucketName 配置缺失");
            }

            ossClient = new OSSClientBuilder().build(
                    config.getEndpoint(),
                    config.getAccessKeyId(),
                    config.getAccessKeySecret()
            );

            // 验证存储桶是否存在
            if (!ossClient.doesBucketExist(ossProperties.getBucketName())) {
                throw OssException.configurationError("存储桶不存在: " + ossProperties.getBucketName());
            }

            log.info("阿里云OSS客户端初始化成功，endpoint: {}, bucket: {}",
                    config.getEndpoint(), ossProperties.getBucketName());
        } catch (Exception e) {
            if (e instanceof OssException) {
                throw e;
            }
            throw OssException.connectionFailed("阿里云OSS客户端初始化失败", e);
        }
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
            log.info("阿里云OSS客户端已关闭");
        }
    }

    protected String doUploadFile(String objectKey, InputStream inputStream, String contentType) throws OssException {
        try {
            ossClient.putObject(ossProperties.getBucketName(), objectKey, inputStream);
            log.info("阿里云OSS文件上传成功: {}", objectKey);
            return getFileUrl(objectKey);
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS上传文件失败，objectKey: {}", objectKey, e);
            throw OssException.uploadFailed(objectKey, e);
        }
    }

    protected InputStream doDownloadFile(String objectKey) throws OssException {
        try {
            if (!ossClient.doesObjectExist(ossProperties.getBucketName(), objectKey)) {
                throw OssException.fileNotFound(objectKey);
            }

            OSSObject ossObject = ossClient.getObject(ossProperties.getBucketName(), objectKey);
            log.info("阿里云OSS文件下载成功: {}", objectKey);
            return ossObject.getObjectContent();
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS下载文件失败，objectKey: {}", objectKey, e);
            throw OssException.downloadFailed(objectKey, e);
        }
    }

    protected void doDeleteFile(String objectKey) throws OssException {
        try {
            if (!ossClient.doesObjectExist(ossProperties.getBucketName(), objectKey)) {
                throw OssException.fileNotFound(objectKey);
            }

            ossClient.deleteObject(ossProperties.getBucketName(), objectKey);
            log.info("阿里云OSS文件删除成功: {}", objectKey);
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS删除文件失败，objectKey: {}", objectKey, e);
            throw OssException.deleteFailed(objectKey, e);
        }
    }

    protected String doGetFileUrl(String objectKey, long expireSeconds) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000);
            URL url = ossClient.generatePresignedUrl(ossProperties.getBucketName(), objectKey, expiration);
            return url.toString();
        } catch (Exception e) {
            log.error("阿里云OSS生成文件URL失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("生成文件URL失败", e);
        }
    }

    protected boolean doFileExists(String objectKey) {
        try {
            return ossClient.doesObjectExist(ossProperties.getBucketName(), objectKey);
        } catch (Exception e) {
            log.error("阿里云OSS检查文件是否存在失败，objectKey: {}", objectKey, e);
            return false;
        }
    }

    protected long doGetFileSize(String objectKey) {
        try {
            OSSObject ossObject = ossClient.getObject(ossProperties.getBucketName(), objectKey);
            return ossObject.getObjectMetadata().getContentLength();
        } catch (Exception e) {
            log.error("阿里云OSS获取文件大小失败，objectKey: {}", objectKey, e);
            return -1;
        }
    }

    protected String doGetContentType(String objectKey) {
        try {
            OSSObject ossObject = ossClient.getObject(ossProperties.getBucketName(), objectKey);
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
