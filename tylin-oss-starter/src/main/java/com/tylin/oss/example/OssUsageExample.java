package com.tylin.oss.example;

import com.tylin.oss.service.OssService;
import com.tylin.oss.util.OssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * OSS使用示例
 * 展示如何使用重构后的OSS服务
 */
@Slf4j
@RestController
@RequestMapping("/oss")
public class OssUsageExample {

    @Autowired
    private OssService ossService;

    @Autowired
    private OssUtil ossUtil;

    /**
     * 上传文件示例
     */
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // 使用OssUtil上传文件，自动生成文件路径
            String fileUrl = ossUtil.uploadFile(file, "uploads");
            log.info("文件上传成功，URL: {}", fileUrl);
            return fileUrl;
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return "上传失败: " + e.getMessage();
        }
    }

    /**
     * 上传文本内容示例
     */
    @PostMapping("/upload-text")
    public String uploadText(@RequestParam("content") String content, 
                           @RequestParam("filename") String filename) {
        try {
            byte[] data = content.getBytes("UTF-8");
            String fileUrl = ossService.uploadFile(filename, data, "text/plain");
            log.info("文本上传成功，URL: {}", fileUrl);
            return fileUrl;
        } catch (Exception e) {
            log.error("文本上传失败", e);
            return "上传失败: " + e.getMessage();
        }
    }

    /**
     * 上传本地文件示例
     */
    @PostMapping("/upload-local")
    public String uploadLocalFile(@RequestParam("filePath") String filePath) {
        try {
            String fileUrl = ossUtil.uploadFile(filePath, "local-files");
            log.info("本地文件上传成功，URL: {}", fileUrl);
            return fileUrl;
        } catch (Exception e) {
            log.error("本地文件上传失败", e);
            return "上传失败: " + e.getMessage();
        }
    }

    /**
     * 获取文件信息示例
     */
    @GetMapping("/info/{objectKey}")
    public String getFileInfo(@PathVariable String objectKey) {
        try {
            StringBuilder info = new StringBuilder();
            info.append("文件信息:\n");
            info.append("对象键: ").append(objectKey).append("\n");
            info.append("是否存在: ").append(ossService.fileExists(objectKey)).append("\n");
            info.append("文件大小: ").append(ossService.getFileSize(objectKey)).append(" 字节\n");
            info.append("内容类型: ").append(ossService.getContentType(objectKey)).append("\n");
            info.append("访问URL: ").append(ossService.getFileUrl(objectKey)).append("\n");
            
            log.info("获取文件信息成功: {}", objectKey);
            return info.toString();
        } catch (Exception e) {
            log.error("获取文件信息失败", e);
            return "获取信息失败: " + e.getMessage();
        }
    }

    /**
     * 获取文件URL示例
     */
    @GetMapping("/url/{objectKey}")
    public String getFileUrl(@PathVariable String objectKey,
                           @RequestParam(value = "expire", defaultValue = "3600") long expireSeconds) {
        try {
            String fileUrl = ossService.getFileUrl(objectKey, expireSeconds);
            log.info("生成文件URL成功，过期时间: {}秒", expireSeconds);
            return fileUrl;
        } catch (Exception e) {
            log.error("生成文件URL失败", e);
            return "生成URL失败: " + e.getMessage();
        }
    }

    /**
     * 删除文件示例
     */
    @DeleteMapping("/{objectKey}")
    public String deleteFile(@PathVariable String objectKey) {
        try {
            boolean success = ossService.deleteFile(objectKey);
            if (success) {
                log.info("文件删除成功: {}", objectKey);
                return "文件删除成功";
            } else {
                log.warn("文件删除失败: {}", objectKey);
                return "文件删除失败";
            }
        } catch (Exception e) {
            log.error("文件删除异常", e);
            return "删除异常: " + e.getMessage();
        }
    }

    /**
     * 获取当前OSS类型示例
     */
    @GetMapping("/type")
    public String getCurrentOssType() {
        try {
            String ossType = ossUtil.getCurrentOssType();
            log.info("当前OSS类型: {}", ossType);
            return "当前OSS类型: " + ossType;
        } catch (Exception e) {
            log.error("获取OSS类型失败", e);
            return "获取类型失败: " + e.getMessage();
        }
    }

    /**
     * 批量操作示例
     */
    @PostMapping("/batch-upload")
    public String batchUpload(@RequestParam("files") MultipartFile[] files) {
        try {
            StringBuilder result = new StringBuilder();
            result.append("批量上传结果:\n");
            
            for (int i = 0; i < files.length; i++) {
                MultipartFile file = files[i];
                try {
                    String fileUrl = ossUtil.uploadFile(file, "batch-uploads");
                    result.append("文件").append(i + 1).append(": 成功 - ").append(fileUrl).append("\n");
                    log.info("批量上传文件{}成功: {}", i + 1, file.getOriginalFilename());
                } catch (Exception e) {
                    result.append("文件").append(i + 1).append(": 失败 - ").append(e.getMessage()).append("\n");
                    log.error("批量上传文件{}失败: {}", i + 1, file.getOriginalFilename(), e);
                }
            }
            
            return result.toString();
        } catch (Exception e) {
            log.error("批量上传失败", e);
            return "批量上传失败: " + e.getMessage();
        }
    }

    /**
     * 健康检查示例
     */
    @GetMapping("/health")
    public String healthCheck() {
        try {
            // 尝试上传一个测试文件
            String testContent = "OSS服务健康检查 - " + System.currentTimeMillis();
            byte[] testData = testContent.getBytes("UTF-8");
            
            String testKey = "health-check/test.txt";
            String fileUrl = ossService.uploadFile(testKey, testData, "text/plain");
            
            // 检查文件是否存在
            boolean exists = ossService.fileExists(testKey);
            
            // 删除测试文件
            ossService.deleteFile(testKey);
            
            if (exists) {
                log.info("OSS服务健康检查通过");
                return "OSS服务正常";
            } else {
                log.warn("OSS服务健康检查失败");
                return "OSS服务异常";
            }
        } catch (Exception e) {
            log.error("OSS服务健康检查异常", e);
            return "OSS服务异常: " + e.getMessage();
        }
    }
}
