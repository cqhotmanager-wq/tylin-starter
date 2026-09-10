package com.chunyuw.encrypt.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 加密处理错误码枚举
 *
 * @author reagan
 */
@Getter
@AllArgsConstructor
public enum EncryptErrorCode {

    // 配置相关错误 (50000-50999)
    CONFIGURATION_INVALID(50001, "加密处理配置参数无效"),
    ENCRYPT_KEY_MISSING(50004, "加密密钥缺失"),
    SIGNATURE_KEY_MISSING(50005, "签名密钥缺失"),

    // 加密解密相关错误 (51000-51999)
    ENCRYPTION_FAILED(51001, "数据加密失败"),
    DECRYPTION_FAILED(51002, "数据解密失败"),

    // 签名验证相关错误 (52000-52999)
    SIGNATURE_GENERATION_FAILED(52001, "签名生成失败"),
    SIGNATURE_VERIFICATION_FAILED(52002, "签名验证失败"),

    // 时间戳验证相关错误 (53000-53999)
    TIMESTAMP_EXPIRED(53003, "请求已过期"),
    TIMESTAMP_TOO_FAR_FUTURE(53004, "时间戳过于未来"),

    // 参数验证相关错误 (56000-56999)
    PARAMETER_MISSING(56001, "必需参数缺失");

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误描述
     */
    private final String message;
}

