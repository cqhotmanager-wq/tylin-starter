package com.tylin.oss.service.impl;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.GetObjectRequest;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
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
 * 腾讯云COS服务实现
 */
@Slf4j
public class TencentOssServiceImpl implements OssService {

    private final OssProperties ossProperties;

    private COSClient cosClient;

    public TencentOssServiceImpl(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
    }

    @PostConstruct
    public void init() {
        OssProperties.Tencent config = ossProperties.getTencent();
        COSCredentials credentials = new BasicCOSCredentials(config.getSecretId(), config.getSecretKey());
        ClientConfig clientConfig = new ClientConfig(new Region(config.getRegion()));
        cosClient = new COSClient(credentials, clientConfig);
        log.info("腾讯云COS客户端初始化成功，region: {}", config.getRegion());
    }

    @PreDestroy
    public void destroy() {
        if (cosClient != null) {
            cosClient.shutdown();
            log.info("腾讯云COS客户端已关闭");
        }
    }

    @Override
    public String uploadFile(String objectKey, InputStream inputStream, String contentType) {
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossProperties.getTencent().getBucketName(), 
                    objectKey, 
                    inputStream, 
                    metadata
            );
            cosClient.putObject(putObjectRequest);
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("腾讯云COS上传文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public String uploadFile(String objectKey, byte[] data, String contentType) {
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(data.length);
            
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossProperties.getTencent().getBucketName(), 
                    objectKey, 
                    new java.io.ByteArrayInputStream(data), 
                    metadata
            );
            cosClient.putObject(putObjectRequest);
            return getFileUrl(objectKey);
        } catch (Exception e) {
            log.error("腾讯云COS上传文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public InputStream downloadFile(String objectKey) {
        try {
            GetObjectRequest getObjectRequest = new GetObjectRequest(
                    ossProperties.getTencent().getBucketName(), 
                    objectKey
            );
            COSObject cosObject = cosClient.getObject(getObjectRequest);
            return cosObject.getObjectContent();
        } catch (Exception e) {
            log.error("腾讯云COS下载文件失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public void downloadFile(String objectKey, OutputStream outputStream) {
        try (InputStream inputStream = downloadFile(objectKey)) {
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            log.error("腾讯云COS下载文件到输出流失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public void deleteFile(String objectKey) throws OssException {
        try {
            cosClient.deleteObject(ossProperties.getTencent().getBucketName(), objectKey);
            log.info("腾讯云COS文件删除成功: {}", objectKey);
        } catch (Exception e) {
            log.error("腾讯云COS删除文件失败，objectKey: {}", objectKey, e);
            throw new OssException(OssErrorCode.FILE_DELETE_FAILED, "文件删除失败", objectKey, null, e);
        }
    }

    @Override
    public String getFileUrl(String objectKey) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000); // 1小时后过期
            URL url = cosClient.generatePresignedUrl(
                    ossProperties.getTencent().getBucketName(), 
                    objectKey, 
                    expiration
            );
            return url.toString();
        } catch (Exception e) {
            log.error("腾讯云COS生成文件URL失败，objectKey: {}", objectKey, e);
            throw new RuntimeException("生成文件URL失败", e);
        }
    }

    @Override
    public String getFileUrl(String objectKey, long expireSeconds) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000);
            URL url = cosClient.generatePresignedUrl(
                    ossProperties.getTencent().getBucketName(), 
                    objectKey, 
                    expiration
            );
            return url.toString();
        } catch (Exception e) {
            log.error("腾讯云COS生成文件URL失败，objectKey: {}, expireSeconds: {}", objectKey, expireSeconds, e);
            throw new RuntimeException("生成文件URL失败", e);
        }
    }

    @Override
    public boolean fileExists(String objectKey) {
        try {
            // 使用getObjectMetadata来检查文件是否存在
            cosClient.getObjectMetadata(ossProperties.getTencent().getBucketName(), objectKey);
            return true;
        } catch (Exception e) {
            // 如果文件不存在，会抛出异常
            return false;
        }
    }

    @Override
    public long getFileSize(String objectKey) {
        try {
            ObjectMetadata metadata = cosClient.getObjectMetadata(
                    ossProperties.getTencent().getBucketName(), 
                    objectKey
            );
            return metadata.getContentLength();
        } catch (Exception e) {
            log.error("腾讯云COS获取文件大小失败，objectKey: {}", objectKey, e);
            return -1;
        }
    }

    @Override
    public String getContentType(String objectKey) {
        try {
            ObjectMetadata metadata = cosClient.getObjectMetadata(
                    ossProperties.getTencent().getBucketName(), 
                    objectKey
            );
            return metadata.getContentType();
        } catch (Exception e) {
            log.error("腾讯云COS获取文件内容类型失败，objectKey: {}", objectKey, e);
            return null;
        }
    }

    @Override
    public String getOssType() {
        return "tencent";
    }
}
