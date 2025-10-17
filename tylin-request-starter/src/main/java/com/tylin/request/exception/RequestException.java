package com.tylin.request.exception;

import lombok.Getter;

/**
 * 请求处理自定义异常
 * 
 * @author reagan
 */
@Getter
public class RequestException extends RuntimeException {
    
    /**
     * 错误码
     */
    private final int errorCode;
    
    /**
     * 错误消息
     */
    private final String errorMessage;
    
    /**
     * 请求数据
     */
    private final String requestData;
    
    /**
     * 响应数据
     */
    private final String responseData;
    
    /**
     * 时间戳
     */
    private final Long timestamp;
    
    /**
     * 签名
     */
    private final String signature;
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     */
    public RequestException(RequestErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.responseData = null;
        this.timestamp = null;
        this.signature = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     */
    public RequestException(RequestErrorCode errorCode, String detail) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.responseData = null;
        this.timestamp = null;
        this.signature = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param cause 原始异常
     */
    public RequestException(RequestErrorCode errorCode, String detail, Throwable cause) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.responseData = null;
        this.timestamp = null;
        this.signature = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param cause 原始异常
     */
    public RequestException(RequestErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.responseData = null;
        this.timestamp = null;
        this.signature = null;
    }
    
    /**
     * 构造函数 - 带请求数据信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param requestData 请求数据
     */
    public RequestException(RequestErrorCode errorCode, String detail, String requestData) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (requestData != null ? " (请求数据: " + requestData + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = requestData;
        this.responseData = null;
        this.timestamp = null;
        this.signature = null;
    }
    
    /**
     * 构造函数 - 带时间戳信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param timestamp 时间戳
     */
    public RequestException(RequestErrorCode errorCode, String detail, Long timestamp) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (timestamp != null ? " (时间戳: " + timestamp + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.responseData = null;
        this.timestamp = timestamp;
        this.signature = null;
    }
    
    /**
     * 构造函数 - 带签名信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param signature 签名
     */
    public RequestException(RequestErrorCode errorCode, String detail, String signature, boolean isSignature) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (signature != null ? " (签名: " + signature + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.responseData = null;
        this.timestamp = null;
        this.signature = signature;
    }
    
    /**
     * 判断是否为配置相关错误
     * 
     * @return 是否为配置相关错误
     */
    public boolean isConfigurationError() {
        return errorCode >= 50000 && errorCode < 51000;
    }
    
    /**
     * 判断是否为加密解密相关错误
     * 
     * @return 是否为加密解密相关错误
     */
    public boolean isEncryptionError() {
        return errorCode >= 51000 && errorCode < 52000;
    }
    
    /**
     * 判断是否为签名验证相关错误
     * 
     * @return 是否为签名验证相关错误
     */
    public boolean isSignatureError() {
        return errorCode >= 52000 && errorCode < 53000;
    }
    
    /**
     * 判断是否为时间戳验证相关错误
     * 
     * @return 是否为时间戳验证相关错误
     */
    public boolean isTimestampError() {
        return errorCode >= 53000 && errorCode < 54000;
    }
    
    /**
     * 判断是否为请求数据相关错误
     * 
     * @return 是否为请求数据相关错误
     */
    public boolean isRequestDataError() {
        return errorCode >= 54000 && errorCode < 55000;
    }
    
    /**
     * 判断是否为响应数据相关错误
     * 
     * @return 是否为响应数据相关错误
     */
    public boolean isResponseDataError() {
        return errorCode >= 55000 && errorCode < 56000;
    }
    
    /**
     * 判断是否为参数验证相关错误
     * 
     * @return 是否为参数验证相关错误
     */
    public boolean isParameterError() {
        return errorCode >= 56000 && errorCode < 57000;
    }
    
    /**
     * 判断是否为网络相关错误
     * 
     * @return 是否为网络相关错误
     */
    public boolean isNetworkError() {
        return errorCode >= 57000 && errorCode < 58000;
    }
    
    /**
     * 判断是否为服务端相关错误
     * 
     * @return 是否为服务端相关错误
     */
    public boolean isServerError() {
        return errorCode >= 58000 && errorCode < 59000;
    }
    
    /**
     * 创建配置错误异常
     * 
     * @param detail 详细描述
     * @return 异常对象
     */
    public static RequestException configurationError(String detail) {
        return new RequestException(RequestErrorCode.CONFIGURATION_INVALID, detail);
    }
    
    /**
     * 创建加密失败异常
     * 
     * @param detail 详细描述
     * @param cause 原始异常
     * @return 异常对象
     */
    public static RequestException encryptionFailed(String detail, Throwable cause) {
        return new RequestException(RequestErrorCode.ENCRYPTION_FAILED, detail, cause);
    }
    
    /**
     * 创建解密失败异常
     * 
     * @param detail 详细描述
     * @param requestData 请求数据
     * @param cause 原始异常
     * @return 异常对象
     */
    public static RequestException decryptionFailed(String detail, String requestData, Throwable cause) {
        return new RequestException(RequestErrorCode.DECRYPTION_FAILED, detail, requestData);
    }
    
    /**
     * 创建签名生成失败异常
     * 
     * @param detail 详细描述
     * @param cause 原始异常
     * @return 异常对象
     */
    public static RequestException signatureGenerationFailed(String detail, Throwable cause) {
        return new RequestException(RequestErrorCode.SIGNATURE_GENERATION_FAILED, detail, cause);
    }
    
    /**
     * 创建签名验证失败异常
     * 
     * @param detail 详细描述
     * @param signature 签名
     * @return 异常对象
     */
    public static RequestException signatureVerificationFailed(String detail, String signature) {
        return new RequestException(RequestErrorCode.SIGNATURE_VERIFICATION_FAILED, detail, signature, true);
    }
    
    /**
     * 创建时间戳过期异常
     * 
     * @param detail 详细描述
     * @param timestamp 时间戳
     * @return 异常对象
     */
    public static RequestException timestampExpired(String detail, Long timestamp) {
        return new RequestException(RequestErrorCode.TIMESTAMP_EXPIRED, detail, timestamp);
    }
    
    /**
     * 创建请求数据无效异常
     * 
     * @param detail 详细描述
     * @param requestData 请求数据
     * @return 异常对象
     */
    public static RequestException requestDataInvalid(String detail, String requestData) {
        return new RequestException(RequestErrorCode.REQUEST_DATA_INVALID, detail, requestData);
    }
    
    /**
     * 创建参数缺失异常
     * 
     * @param detail 详细描述
     * @return 异常对象
     */
    public static RequestException parameterMissing(String detail) {
        return new RequestException(RequestErrorCode.PARAMETER_MISSING, detail);
    }
}
