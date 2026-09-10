package com.chunyuw.encrypt.exception;

import lombok.Getter;

/**
 * 加密处理自定义异常
 *
 * @author reagan
 */
@Getter
public class EncryptException extends RuntimeException {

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
    public EncryptException(EncryptErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.timestamp = null;
        this.signature = null;
    }

    /**
     * 构造函数
     *
     * @param errorCode 错误码枚举
     * @param detail    详细描述
     */
    public EncryptException(EncryptErrorCode errorCode, String detail) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.timestamp = null;
        this.signature = null;
    }

    /**
     * 构造函数
     *
     * @param errorCode 错误码枚举
     * @param detail    详细描述
     * @param cause     原始异常
     */
    public EncryptException(EncryptErrorCode errorCode, String detail, Throwable cause) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.timestamp = null;
        this.signature = null;
    }

    /**
     * 构造函数 - 带请求数据信息
     *
     * @param errorCode   错误码枚举
     * @param detail      详细描述
     * @param requestData 请求数据
     */
    public EncryptException(EncryptErrorCode errorCode, String detail, String requestData) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (requestData != null ? " (请求数据: " + requestData + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = requestData;
        this.timestamp = null;
        this.signature = null;
    }

    /**
     * 构造函数 - 带时间戳信息
     *
     * @param errorCode 错误码枚举
     * @param detail    详细描述
     * @param timestamp 时间戳
     */
    public EncryptException(EncryptErrorCode errorCode, String detail, Long timestamp) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (timestamp != null ? " (时间戳: " + timestamp + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.timestamp = timestamp;
        this.signature = null;
    }

    /**
     * 构造函数 - 带签名信息
     *
     * @param errorCode 错误码枚举
     * @param detail    详细描述
     * @param signature 签名
     */
    public EncryptException(EncryptErrorCode errorCode, String detail, String signature, boolean isSignature) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (signature != null ? " (签名: " + signature + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.requestData = null;
        this.timestamp = null;
        this.signature = signature;
    }

    /**
     * 创建配置错误异常
     *
     * @param detail 详细描述
     * @return 异常对象
     */
    public static EncryptException configurationError(String detail) {
        return new EncryptException(EncryptErrorCode.CONFIGURATION_INVALID, detail);
    }

    /**
     * 创建加密失败异常
     *
     * @param detail 详细描述
     * @param cause  原始异常
     * @return 异常对象
     */
    public static EncryptException encryptionFailed(String detail, Throwable cause) {
        return new EncryptException(EncryptErrorCode.ENCRYPTION_FAILED, detail, cause);
    }

    /**
     * 创建解密失败异常
     *
     * @param detail      详细描述
     * @param requestData 请求数据
     * @param cause       原始异常
     * @return 异常对象
     */
    public static EncryptException decryptionFailed(String detail, String requestData, Throwable cause) {
        return new EncryptException(EncryptErrorCode.DECRYPTION_FAILED, detail, requestData);
    }

    /**
     * 创建签名生成失败异常
     *
     * @param detail 详细描述
     * @param cause  原始异常
     * @return 异常对象
     */
    public static EncryptException signatureGenerationFailed(String detail, Throwable cause) {
        return new EncryptException(EncryptErrorCode.SIGNATURE_GENERATION_FAILED, detail, cause);
    }

    /**
     * 创建签名验证失败异常
     *
     * @param detail    详细描述
     * @param signature 签名
     * @return 异常对象
     */
    public static EncryptException signatureVerificationFailed(String detail, String signature) {
        return new EncryptException(EncryptErrorCode.SIGNATURE_VERIFICATION_FAILED, detail, signature, true);
    }

    /**
     * 创建时间戳过期异常
     *
     * @param detail    详细描述
     * @param timestamp 时间戳
     * @return 异常对象
     */
    public static EncryptException timestampExpired(String detail, Long timestamp) {
        return new EncryptException(EncryptErrorCode.TIMESTAMP_EXPIRED, detail, timestamp);
    }

    /**
     * 创建参数缺失异常
     *
     * @param detail 详细描述
     * @return 异常对象
     */
    public static EncryptException parameterMissing(String detail) {
        return new EncryptException(EncryptErrorCode.PARAMETER_MISSING, detail);
    }
}

