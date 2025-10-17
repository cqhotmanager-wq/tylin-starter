package com.tylin.oss.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
import com.tylin.oss.config.OssProperties;
import com.tylin.oss.exception.OssErrorCode;
import com.tylin.oss.exception.OssException;
import com.tylin.oss.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;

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
public class AliyunOssServiceImpl implements OssService {

    private final OssProperties ossProperties;

    private OSS ossClient;

    public AliyunOssServiceImpl(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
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
            if (config.getBucketName() == null || config.getBucketName().trim().isEmpty()) {
                throw OssException.configurationError("阿里云OSS bucketName 配置缺失");
            }
            
            ossClient = new OSSClientBuilder().build(
                    config.getEndpoint(),
                    config.getAccessKeyId(),
                    config.getAccessKeySecret()
            );
            
            // 验证存储桶是否存在
            if (!ossClient.doesBucketExist(config.getBucketName())) {
                throw OssException.configurationError("存储桶不存在: " + config.getBucketName());
            }
            
            log.info("阿里云OSS客户端初始化成功，endpoint: {}, bucket: {}", 
                    config.getEndpoint(), config.getBucketName());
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

    @Override
    public String uploadFile(String objectKey, InputStream inputStream, String contentType) throws OssException {
        try {
            // 验证参数
            if (objectKey == null || objectKey.trim().isEmpty()) {
                throw new OssException(OssErrorCode.FILE_PATH_INVALID, "对象键不能为空");
            }
            if (inputStream == null) {
                throw new OssException(OssErrorCode.FILE_UPLOAD_FAILED, "输入流不能为空");
            }
            
            ossClient.putObject(ossProperties.getAliyun().getBucketName(), objectKey, inputStream);
            log.info("阿里云OSS文件上传成功: {}", objectKey);
            return getFileUrl(objectKey);
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS上传文件失败，objectKey: {}", objectKey, e);
            throw OssException.uploadFailed(objectKey, e);
        }
    }

    @Override
    public String uploadFile(String objectKey, byte[] data, String contentType) throws OssException {
        try {
            // 验证参数
            if (objectKey == null || objectKey.trim().isEmpty()) {
                throw new OssException(OssErrorCode.FILE_PATH_INVALID, "对象键不能为空");
            }
            if (data == null || data.length == 0) {
                throw new OssException(OssErrorCode.FILE_UPLOAD_FAILED, "文件数据不能为空");
            }
            
            ossClient.putObject(ossProperties.getAliyun().getBucketName(), objectKey, new java.io.ByteArrayInputStream(data));
            log.info("阿里云OSS文件上传成功: {}", objectKey);
            return getFileUrl(objectKey);
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS上传文件失败，objectKey: {}", objectKey, e);
            throw OssException.uploadFailed(objectKey, e);
        }
    }

    @Override
    public InputStream downloadFile(String objectKey) throws OssException {
        try {
            // 验证参数
            if (objectKey == null || objectKey.trim().isEmpty()) {
                throw new OssException(OssErrorCode.FILE_PATH_INVALID, "对象键不能为空");
            }
            
            // 检查文件是否存在
            if (!ossClient.doesObjectExist(ossProperties.getAliyun().getBucketName(), objectKey)) {
                throw OssException.fileNotFound(objectKey);
            }
            
            OSSObject ossObject = ossClient.getObject(ossProperties.getAliyun().getBucketName(), objectKey);
            log.info("阿里云OSS文件下载成功: {}", objectKey);
            return ossObject.getObjectContent();
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS下载文件失败，objectKey: {}", objectKey, e);
            throw OssException.downloadFailed(objectKey, e);
        }
    }

    @Override
    public void downloadFile(String objectKey, OutputStream outputStream) throws OssException {
        try (InputStream inputStream = downloadFile(objectKey)) {
            IOUtils.copy(inputStream, outputStream);
            log.info("阿里云OSS文件下载到输出流成功: {}", objectKey);
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS下载文件到输出流失败，objectKey: {}", objectKey, e);
            throw OssException.downloadFailed(objectKey, e);
        }
    }

    @Override
    public void deleteFile(String objectKey) throws OssException {
        try {
            // 验证参数
            if (objectKey == null || objectKey.trim().isEmpty()) {
                throw new OssException(OssErrorCode.FILE_PATH_INVALID, "对象键不能为空");
            }
            
            // 检查文件是否存在
            if (!ossClient.doesObjectExist(ossProperties.getAliyun().getBucketName(), objectKey)) {
                throw OssException.fileNotFound(objectKey);
            }
            
            ossClient.deleteObject(ossProperties.getAliyun().getBucketName(), objectKey);
            log.info("阿里云OSS文件删除成功: {}", objectKey);
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云OSS删除文件失败，objectKey: {}", objectKey, e);
            throw OssException.deleteFailed(objectKey, e);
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
