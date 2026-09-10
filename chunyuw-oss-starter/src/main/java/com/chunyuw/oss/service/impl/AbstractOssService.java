package com.chunyuw.oss.service.impl;

import com.chunyuw.oss.config.OssProperties;
import com.chunyuw.oss.exception.OssException;
import com.chunyuw.oss.service.OssService;
import org.apache.commons.io.IOUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 对象存储服务模板基类。
 *
 * <p>公共的参数校验、流复制和默认 URL 行为由父类统一处理，具体存储实现只关心各自客户端差异。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public abstract class AbstractOssService implements OssService {

    protected final OssProperties ossProperties;

    protected AbstractOssService(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
    }

    @Override
    public final String uploadFile(String objectKey, InputStream inputStream, String contentType) throws OssException {
        validateObjectKey(objectKey);
        validateInputStream(inputStream);
        return doUploadFile(objectKey, inputStream, contentType);
    }

    @Override
    public final String uploadFile(String objectKey, byte[] data, String contentType) throws OssException {
        validateObjectKey(objectKey);
        validateData(data);
        return doUploadFile(objectKey, new ByteArrayInputStream(data), contentType);
    }

    @Override
    public final InputStream downloadFile(String objectKey) throws OssException {
        validateObjectKey(objectKey);
        return doDownloadFile(objectKey);
    }

    @Override
    public final void downloadFile(String objectKey, OutputStream outputStream) throws OssException {
        validateObjectKey(objectKey);
        validateOutputStream(outputStream);
        try (InputStream inputStream = downloadFile(objectKey)) {
            IOUtils.copy(inputStream, outputStream);
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            throw com.chunyuw.oss.exception.OssException.downloadFailed(objectKey, e);
        }
    }

    @Override
    public final void deleteFile(String objectKey) throws OssException {
        validateObjectKey(objectKey);
        doDeleteFile(objectKey);
    }

    @Override
    public final String getFileUrl(String objectKey) throws OssException {
        return getFileUrl(objectKey, defaultExpireSeconds());
    }

    @Override
    public final String getFileUrl(String objectKey, long expireSeconds) throws OssException {
        validateObjectKey(objectKey);
        if (expireSeconds < 1) {
            throw new IllegalArgumentException("文件 URL 过期时间必须大于 0");
        }
        return doGetFileUrl(objectKey, expireSeconds);
    }

    @Override
    public final boolean fileExists(String objectKey) throws OssException {
        validateObjectKey(objectKey);
        return doFileExists(objectKey);
    }

    @Override
    public final long getFileSize(String objectKey) throws OssException {
        validateObjectKey(objectKey);
        return doGetFileSize(objectKey);
    }

    @Override
    public final String getContentType(String objectKey) throws OssException {
        validateObjectKey(objectKey);
        return doGetContentType(objectKey);
    }

    protected long defaultExpireSeconds() {
        return 3600;
    }

    protected abstract String doUploadFile(String objectKey, InputStream inputStream, String contentType) throws OssException;

    protected abstract InputStream doDownloadFile(String objectKey) throws OssException;

    protected abstract void doDeleteFile(String objectKey) throws OssException;

    protected abstract String doGetFileUrl(String objectKey, long expireSeconds) throws OssException;

    protected abstract boolean doFileExists(String objectKey) throws OssException;

    protected abstract long doGetFileSize(String objectKey) throws OssException;

    protected abstract String doGetContentType(String objectKey) throws OssException;

    protected final void validateObjectKey(String objectKey) throws OssException {
        if (objectKey == null || objectKey.trim().isEmpty()) {
            throw new IllegalArgumentException("对象键不能为空");
        }
    }

    protected final void validateInputStream(InputStream inputStream) throws OssException {
        if (inputStream == null) {
            throw new IllegalArgumentException("输入流不能为空");
        }
    }

    protected final void validateData(byte[] data) throws OssException {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("文件数据不能为空");
        }
    }

    protected final void validateOutputStream(OutputStream outputStream) throws OssException {
        if (outputStream == null) {
            throw new IllegalArgumentException("输出流不能为空");
        }
    }
}
