package com.chunyuw.oss.service;

import com.chunyuw.oss.exception.OssException;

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
     * @param objectKey   对象键（文件路径）
     * @param inputStream 输入流
     * @param contentType 内容类型
     * @return 文件访问URL
     * @throws OssException 上传失败时抛出
     */
    String uploadFile(String objectKey, InputStream inputStream, String contentType) throws OssException;

    /**
     * 上传文件（字节数组）
     *
     * @param objectKey   对象键（文件路径）
     * @param data        文件数据
     * @param contentType 内容类型
     * @return 文件访问URL
     * @throws OssException 上传失败时抛出
     */
    String uploadFile(String objectKey, byte[] data, String contentType) throws OssException;

    /**
     * 下载文件
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件输入流
     * @throws OssException 下载失败时抛出
     */
    InputStream downloadFile(String objectKey) throws OssException;

    /**
     * 下载文件到输出流
     *
     * @param objectKey    对象键（文件路径）
     * @param outputStream 输出流
     * @throws OssException 下载失败时抛出
     */
    void downloadFile(String objectKey, OutputStream outputStream) throws OssException;

    /**
     * 删除文件
     *
     * @param objectKey 对象键（文件路径）
     * @throws OssException 删除失败时抛出
     */
    void deleteFile(String objectKey) throws OssException;

    /**
     * 获取文件访问URL
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件访问URL
     * @throws OssException 获取失败时抛出
     */
    String getFileUrl(String objectKey) throws OssException;

    /**
     * 获取文件访问URL（带过期时间）
     *
     * @param objectKey     对象键（文件路径）
     * @param expireSeconds 过期时间（秒）
     * @return 文件访问URL
     * @throws OssException 获取失败时抛出
     */
    String getFileUrl(String objectKey, long expireSeconds) throws OssException;

    /**
     * 检查文件是否存在
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件是否存在
     * @throws OssException 检查失败时抛出
     */
    boolean fileExists(String objectKey) throws OssException;

    /**
     * 获取文件大小
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件大小（字节）
     * @throws OssException 获取失败时抛出
     */
    long getFileSize(String objectKey) throws OssException;

    /**
     * 获取文件内容类型
     *
     * @param objectKey 对象键（文件路径）
     * @return 文件内容类型
     * @throws OssException 获取失败时抛出
     */
    String getContentType(String objectKey) throws OssException;

    /**
     * 获取当前OSS类型
     *
     * @return OSS类型标识
     */
    String getOssType();
}
