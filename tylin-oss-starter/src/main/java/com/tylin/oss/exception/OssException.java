package com.tylin.oss.exception;

import lombok.Getter;

/**
 * OSS 自定义异常
 * 
 * @author reagan
 */
@Getter
public class OssException extends RuntimeException {
    
    /**
     * 错误码
     */
    private final int errorCode;
    
    /**
     * 错误消息
     */
    private final String errorMessage;
    
    /**
     * 对象键（文件路径）
     */
    private final String objectKey;
    
    /**
     * 存储桶名称
     */
    private final String bucketName;
    
    /**
     * 文件大小
     */
    private final Long fileSize;
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     */
    public OssException(OssErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.objectKey = null;
        this.bucketName = null;
        this.fileSize = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     */
    public OssException(OssErrorCode errorCode, String detail) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.objectKey = null;
        this.bucketName = null;
        this.fileSize = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param cause 原始异常
     */
    public OssException(OssErrorCode errorCode, String detail, Throwable cause) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.objectKey = null;
        this.bucketName = null;
        this.fileSize = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param cause 原始异常
     */
    public OssException(OssErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.objectKey = null;
        this.bucketName = null;
        this.fileSize = null;
    }
    
    /**
     * 构造函数 - 带对象键信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param objectKey 对象键
     */
    public OssException(OssErrorCode errorCode, String detail, String objectKey) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (objectKey != null ? " (对象键: " + objectKey + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.objectKey = objectKey;
        this.bucketName = null;
        this.fileSize = null;
    }
    
    /**
     * 构造函数 - 带对象键和存储桶信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param objectKey 对象键
     * @param bucketName 存储桶名称
     */
    public OssException(OssErrorCode errorCode, String detail, String objectKey, String bucketName) {
        super(errorCode.getMessage() + 
              (detail != null ? " - " + detail : "") + 
              (objectKey != null ? " (对象键: " + objectKey + ")" : "") + 
              (bucketName != null ? " (存储桶: " + bucketName + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.objectKey = objectKey;
        this.bucketName = bucketName;
        this.fileSize = null;
    }
    
    /**
     * 构造函数 - 带文件大小信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param objectKey 对象键
     * @param fileSize 文件大小
     * @param cause 原始异常
     */
    public OssException(OssErrorCode errorCode, String detail, String objectKey, Long fileSize, Throwable cause) {
        super(errorCode.getMessage() + 
              (detail != null ? " - " + detail : "") + 
              (objectKey != null ? " (对象键: " + objectKey + ")" : "") + 
              (fileSize != null ? " (文件大小: " + fileSize + " bytes)" : ""), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.objectKey = objectKey;
        this.bucketName = null;
        this.fileSize = fileSize;
    }
    
    /**
     * 判断是否为连接相关错误
     * 
     * @return 是否为连接相关错误
     */
    public boolean isConnectionError() {
        return errorCode >= 1000 && errorCode < 2000;
    }
    
    /**
     * 判断是否为配置相关错误
     * 
     * @return 是否为配置相关错误
     */
    public boolean isConfigurationError() {
        return errorCode >= 2000 && errorCode < 3000;
    }
    
    /**
     * 判断是否为文件上传相关错误
     * 
     * @return 是否为文件上传相关错误
     */
    public boolean isUploadError() {
        return errorCode >= 3000 && errorCode < 4000;
    }
    
    /**
     * 判断是否为文件下载相关错误
     * 
     * @return 是否为文件下载相关错误
     */
    public boolean isDownloadError() {
        return errorCode >= 4000 && errorCode < 5000;
    }
    
    /**
     * 判断是否为文件删除相关错误
     * 
     * @return 是否为文件删除相关错误
     */
    public boolean isDeleteError() {
        return errorCode >= 5000 && errorCode < 6000;
    }
    
    /**
     * 判断是否为文件操作相关错误
     * 
     * @return 是否为文件操作相关错误
     */
    public boolean isFileOperationError() {
        return errorCode >= 6000 && errorCode < 7000;
    }
    
    /**
     * 判断是否为网络相关错误
     * 
     * @return 是否为网络相关错误
     */
    public boolean isNetworkError() {
        return errorCode >= 7000 && errorCode < 8000;
    }
    
    /**
     * 判断是否为服务端相关错误
     * 
     * @return 是否为服务端相关错误
     */
    public boolean isServerError() {
        return errorCode >= 8000 && errorCode < 9000;
    }
    
    /**
     * 创建连接失败异常
     * 
     * @param detail 详细描述
     * @return 异常对象
     */
    public static OssException connectionFailed(String detail) {
        return new OssException(OssErrorCode.CONNECTION_FAILED, detail);
    }
    
    /**
     * 创建连接失败异常
     * 
     * @param detail 详细描述
     * @param cause 原始异常
     * @return 异常对象
     */
    public static OssException connectionFailed(String detail, Throwable cause) {
        return new OssException(OssErrorCode.CONNECTION_FAILED, detail, cause);
    }
    
    /**
     * 创建文件上传失败异常
     * 
     * @param objectKey 对象键
     * @param cause 原始异常
     * @return 异常对象
     */
    public static OssException uploadFailed(String objectKey, Throwable cause) {
        return new OssException(OssErrorCode.FILE_UPLOAD_FAILED, "文件上传失败", objectKey, null, cause);
    }
    
    /**
     * 创建文件下载失败异常
     * 
     * @param objectKey 对象键
     * @param cause 原始异常
     * @return 异常对象
     */
    public static OssException downloadFailed(String objectKey, Throwable cause) {
        return new OssException(OssErrorCode.FILE_DOWNLOAD_FAILED, "文件下载失败", objectKey, null, cause);
    }
    
    /**
     * 创建文件不存在异常
     * 
     * @param objectKey 对象键
     * @return 异常对象
     */
    public static OssException fileNotFound(String objectKey) {
        return new OssException(OssErrorCode.FILE_NOT_FOUND, "文件不存在", objectKey);
    }
    
    /**
     * 创建文件删除失败异常
     * 
     * @param objectKey 对象键
     * @param cause 原始异常
     * @return 异常对象
     */
    public static OssException deleteFailed(String objectKey, Throwable cause) {
        return new OssException(OssErrorCode.FILE_DELETE_FAILED, "文件删除失败", objectKey, null, cause);
    }
    
    /**
     * 创建文件过大异常
     * 
     * @param objectKey 对象键
     * @param fileSize 文件大小
     * @return 异常对象
     */
    public static OssException fileTooLarge(String objectKey, long fileSize) {
        return new OssException(OssErrorCode.FILE_TOO_LARGE, "文件过大", objectKey, fileSize, null);
    }
    
    /**
     * 创建配置错误异常
     * 
     * @param detail 详细描述
     * @return 异常对象
     */
    public static OssException configurationError(String detail) {
        return new OssException(OssErrorCode.CONFIGURATION_INVALID, detail);
    }
}
