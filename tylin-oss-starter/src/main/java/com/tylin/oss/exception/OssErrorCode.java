package com.tylin.oss.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * OSS 错误码枚举
 * 
 * @author reagan
 */
@Getter
@AllArgsConstructor
public enum OssErrorCode {
    
    // 连接相关错误 (1000-1999)
    CONNECTION_FAILED(31001, "OSS连接失败"),
    CONNECTION_TIMEOUT(31002, "OSS连接超时"),
    AUTHENTICATION_FAILED(31003, "OSS认证失败"),
    SSL_HANDSHAKE_FAILED(31004, "SSL握手失败"),
    
    // 配置相关错误 (2000-2999)
    CONFIGURATION_INVALID(32001, "OSS配置参数无效"),
    CONFIGURATION_MISSING(32002, "OSS配置参数缺失"),
    CONFIGURATION_FORMAT_ERROR(32003, "OSS配置格式错误"),
    BUCKET_NOT_FOUND(32004, "存储桶不存在"),
    BUCKET_ACCESS_DENIED(32005, "存储桶访问被拒绝"),
    
    // 文件上传相关错误 (3000-3999)
    FILE_UPLOAD_FAILED(33001, "文件上传失败"),
    FILE_TOO_LARGE(33002, "文件过大"),
    FILE_TYPE_NOT_SUPPORTED(33003, "不支持的文件类型"),
    FILE_NAME_INVALID(33004, "文件名无效"),
    FILE_PATH_INVALID(33005, "文件路径无效"),
    FILE_ALREADY_EXISTS(33006, "文件已存在"),
    FILE_UPLOAD_TIMEOUT(33007, "文件上传超时"),
    
    // 文件下载相关错误 (4000-4999)
    FILE_DOWNLOAD_FAILED(34001, "文件下载失败"),
    FILE_NOT_FOUND(34002, "文件不存在"),
    FILE_ACCESS_DENIED(34003, "文件访问被拒绝"),
    FILE_DOWNLOAD_TIMEOUT(34004, "文件下载超时"),
    FILE_CORRUPTED(34005, "文件已损坏"),
    
    // 文件删除相关错误 (5000-5999)
    FILE_DELETE_FAILED(35001, "文件删除失败"),
    FILE_DELETE_PERMISSION_DENIED(35002, "文件删除权限被拒绝"),
    FILE_DELETE_TIMEOUT(35003, "文件删除超时"),
    
    // 文件操作相关错误 (6000-6999)
    FILE_OPERATION_FAILED(36001, "文件操作失败"),
    FILE_COPY_FAILED(36002, "文件复制失败"),
    FILE_MOVE_FAILED(36003, "文件移动失败"),
    FILE_RENAME_FAILED(36004, "文件重命名失败"),
    FILE_METADATA_GET_FAILED(36005, "获取文件元数据失败"),
    
    // 网络相关错误 (7000-7999)
    NETWORK_ERROR(37001, "网络错误"),
    NETWORK_TIMEOUT(37002, "网络超时"),
    NETWORK_UNREACHABLE(37003, "网络不可达"),
    DNS_RESOLUTION_FAILED(37004, "DNS解析失败"),
    
    // 服务端相关错误 (8000-8999)
    SERVER_ERROR(38001, "服务器内部错误"),
    SERVER_UNAVAILABLE(38002, "服务器不可用"),
    SERVER_OVERLOADED(38003, "服务器过载"),
    SERVICE_MAINTENANCE(38004, "服务维护中"),
    
    // 通用错误 (9000-9999)
    UNKNOWN_ERROR(39001, "未知错误"),
    INTERNAL_ERROR(39002, "内部错误"),
    OPERATION_NOT_SUPPORTED(39003, "不支持的操作"),
    RESOURCE_EXHAUSTED(39004, "资源耗尽"),
    RATE_LIMIT_EXCEEDED(39005, "请求频率超限");
    
    /**
     * 错误码
     */
    private final int code;
    
    /**
     * 错误描述
     */
    private final String message;
    
    /**
     * 根据错误码获取错误枚举
     * 
     * @param code 错误码
     * @return 错误枚举
     */
    public static OssErrorCode fromCode(int code) {
        for (OssErrorCode errorCode : values()) {
            if (errorCode.getCode() == code) {
                return errorCode;
            }
        }
        return UNKNOWN_ERROR;
    }
    
    /**
     * 判断是否为连接相关错误
     * 
     * @return 是否为连接相关错误
     */
    public boolean isConnectionError() {
        return code >= 1000 && code < 2000;
    }
    
    /**
     * 判断是否为配置相关错误
     * 
     * @return 是否为配置相关错误
     */
    public boolean isConfigurationError() {
        return code >= 2000 && code < 3000;
    }
    
    /**
     * 判断是否为文件上传相关错误
     * 
     * @return 是否为文件上传相关错误
     */
    public boolean isUploadError() {
        return code >= 3000 && code < 4000;
    }
    
    /**
     * 判断是否为文件下载相关错误
     * 
     * @return 是否为文件下载相关错误
     */
    public boolean isDownloadError() {
        return code >= 4000 && code < 5000;
    }
    
    /**
     * 判断是否为文件删除相关错误
     * 
     * @return 是否为文件删除相关错误
     */
    public boolean isDeleteError() {
        return code >= 5000 && code < 6000;
    }
    
    /**
     * 判断是否为文件操作相关错误
     * 
     * @return 是否为文件操作相关错误
     */
    public boolean isFileOperationError() {
        return code >= 6000 && code < 7000;
    }
    
    /**
     * 判断是否为网络相关错误
     * 
     * @return 是否为网络相关错误
     */
    public boolean isNetworkError() {
        return code >= 7000 && code < 8000;
    }
    
    /**
     * 判断是否为服务端相关错误
     * 
     * @return 是否为服务端相关错误
     */
    public boolean isServerError() {
        return code >= 8000 && code < 9000;
    }
}
