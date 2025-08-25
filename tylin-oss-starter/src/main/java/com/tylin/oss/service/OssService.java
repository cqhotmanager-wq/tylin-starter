package com.tylin.oss.service;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * OSS服务接口
 * 定义对象存储服务的基本操作
 */
public interface OssService {

    /**
     * 上传文件
     *
     * @param objectKey 对象键（文件路径）
     * @param inputStream 输入流
     * @param contentType 内容类型
     * @return 文件访问URL
     */
    String uploadFile(String objectKey, InputStream inputStream, String contentType);

    /**
     * 上传文件（字节数组）
     *
     * @param objectKey 对象键（文件路径）
     * @param data 文件数据
     * @param contentType 内容类型
     * @return 文件访问URL
     */
    String uploadFile(String objectKey, byte[] data, String contentType);

    /**
     * 下载文件
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件输入流
     */
    InputStream downloadFile(String objectKey);

    /**
     * 下载文件到输出流
     *
     * @param objectKey 对象键（文件路径）
     * @param outputStream 输出流
     */
    void downloadFile(String objectKey, OutputStream outputStream);

    /**
     * 删除文件
     *
     * @param objectKey 对象键（文件路径）
     * @return 是否删除成功
     */
    boolean deleteFile(String objectKey);

    /**
     * 获取文件访问URL
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件访问URL
     */
    String getFileUrl(String objectKey);

    /**
     * 获取文件访问URL（带过期时间）
     *
     * @param objectKey 对象键（文件路径）
     * @param expireSeconds 过期时间（秒）
     * @return 文件访问URL
     */
    String getFileUrl(String objectKey, long expireSeconds);

    /**
     * 检查文件是否存在
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件是否存在
     */
    boolean fileExists(String objectKey);

    /**
     * 获取文件大小
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件大小（字节）
     */
    long getFileSize(String objectKey);

    /**
     * 获取文件内容类型
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件内容类型
     */
    String getContentType(String objectKey);

    /**
     * 获取当前OSS类型
     *
     * @return OSS类型标识
     */
    String getOssType();
}
