package com.tylin.oss.util;

import com.tylin.oss.exception.OssException;
import com.tylin.oss.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * OSS工具类
 * 提供便捷的文件操作方法
 */
@Slf4j
public class OssUtil {

    private final OssService ossService;

    public OssUtil(OssService ossService) {
        this.ossService = ossService;
    }

    /**
     * 上传MultipartFile文件
     *
     * @param file 上传的文件
     * @param directory 存储目录
     * @return 文件访问URL
     */
    public String uploadFile(MultipartFile file, String directory) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String objectKey = generateObjectKey(directory, extension);
            
            return ossService.uploadFile(objectKey, file.getInputStream(), file.getContentType());
        } catch (IOException e) {
            log.error("上传MultipartFile文件失败", e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 上传本地文件
     *
     * @param filePath 本地文件路径
     * @param directory 存储目录
     * @return 文件访问URL
     */
    public String uploadFile(String filePath, String directory) {
        try {
            Path path = Paths.get(filePath);
            String extension = getFileExtension(path.getFileName().toString());
            String objectKey = generateObjectKey(directory, extension);
            
            try (InputStream inputStream = Files.newInputStream(path)) {
                String contentType = Files.probeContentType(path);
                return ossService.uploadFile(objectKey, inputStream, contentType != null ? contentType : "application/octet-stream");
            }
        } catch (IOException e) {
            log.error("上传本地文件失败，filePath: {}", filePath, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 上传字节数组
     *
     * @param data 文件数据
     * @param directory 存储目录
     * @param extension 文件扩展名
     * @param contentType 内容类型
     * @return 文件访问URL
     */
    public String uploadFile(byte[] data, String directory, String extension, String contentType) {
        String objectKey = generateObjectKey(directory, extension);
        return ossService.uploadFile(objectKey, data, contentType);
    }

    /**
     * 下载文件到本地
     *
     * @param objectKey 对象键
     * @param localPath 本地保存路径
     * @return 是否下载成功
     */
    public boolean downloadFile(String objectKey, String localPath) {
        try {
            Path path = Paths.get(localPath);
            
            // 确保父目录存在
            Files.createDirectories(path.getParent());
            
            try (InputStream inputStream = ossService.downloadFile(objectKey);
                 OutputStream outputStream = Files.newOutputStream(path)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            return true;
        } catch (Exception e) {
            log.error("下载文件到本地失败，objectKey: {}, localPath: {}", objectKey, localPath, e);
            return false;
        }
    }

    /**
     * 删除文件
     *
     * @param objectKey 对象键
     * @throws OssException 删除失败时抛出
     */
    public void deleteFile(String objectKey) throws OssException {
        ossService.deleteFile(objectKey);
    }

    /**
     * 获取文件访问URL
     *
     * @param objectKey 对象键
     * @return 文件访问URL
     */
    public String getFileUrl(String objectKey) {
        return ossService.getFileUrl(objectKey);
    }

    /**
     * 获取文件访问URL（带过期时间）
     *
     * @param objectKey 对象键
     * @param expireSeconds 过期时间（秒）
     * @return 文件访问URL
     */
    public String getFileUrl(String objectKey, long expireSeconds) {
        return ossService.getFileUrl(objectKey, expireSeconds);
    }

    /**
     * 检查文件是否存在
     *
     * @param objectKey 对象键
     * @return 文件是否存在
     */
    public boolean fileExists(String objectKey) {
        return ossService.fileExists(objectKey);
    }

    /**
     * 获取文件大小
     *
     * @param objectKey 对象键
     * @return 文件大小（字节）
     */
    public long getFileSize(String objectKey) {
        return ossService.getFileSize(objectKey);
    }

    /**
     * 获取文件内容类型
     *
     * @param objectKey 对象键
     * @return 文件内容类型
     */
    public String getContentType(String objectKey) {
        return ossService.getContentType(objectKey);
    }

    /**
     * 获取当前OSS类型
     *
     * @return OSS类型
     */
    public String getCurrentOssType() {
        return ossService.getOssType();
    }

    /**
     * 生成对象键
     *
     * @param directory 目录
     * @param extension 扩展名
     * @return 对象键
     */
    private String generateObjectKey(String directory, String extension) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String timestamp = String.valueOf(System.currentTimeMillis());
        return directory + "/" + timestamp + "_" + uuid + extension;
    }

    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
