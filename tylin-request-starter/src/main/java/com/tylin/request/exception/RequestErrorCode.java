package com.tylin.request.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 请求处理错误码枚举
 * 
 * @author reagan
 */
@Getter
@AllArgsConstructor
public enum RequestErrorCode {
    
    // 配置相关错误 (50000-50999)
    CONFIGURATION_INVALID(50001, "请求处理配置参数无效"),
    CONFIGURATION_MISSING(50002, "请求处理配置参数缺失"),
    CONFIGURATION_FORMAT_ERROR(50003, "请求处理配置格式错误"),
    ENCRYPT_KEY_MISSING(50004, "加密密钥缺失"),
    SIGNATURE_KEY_MISSING(50005, "签名密钥缺失"),
    
    // 加密解密相关错误 (51000-51999)
    ENCRYPTION_FAILED(51001, "数据加密失败"),
    DECRYPTION_FAILED(51002, "数据解密失败"),
    ENCRYPTION_KEY_INVALID(51003, "加密密钥无效"),
    ENCRYPTION_ALGORITHM_NOT_SUPPORTED(51004, "不支持的加密算法"),
    ENCRYPTION_DATA_INVALID(51005, "加密数据格式无效"),
    ENCRYPTION_IV_INVALID(51006, "加密IV无效"),
    
    // 签名验证相关错误 (52000-52999)
    SIGNATURE_GENERATION_FAILED(52001, "签名生成失败"),
    SIGNATURE_VERIFICATION_FAILED(52002, "签名验证失败"),
    SIGNATURE_MISSING(52003, "签名缺失"),
    SIGNATURE_INVALID(52004, "签名格式无效"),
    SIGNATURE_ALGORITHM_NOT_SUPPORTED(52005, "不支持的签名算法"),
    SIGNATURE_KEY_INVALID(52006, "签名密钥无效"),
    
    // 时间戳验证相关错误 (53000-53999)
    TIMESTAMP_MISSING(53001, "时间戳缺失"),
    TIMESTAMP_INVALID(53002, "时间戳格式无效"),
    TIMESTAMP_EXPIRED(53003, "请求已过期"),
    TIMESTAMP_TOO_FAR_FUTURE(53004, "时间戳过于未来"),
    TIMESTAMP_VALIDATION_FAILED(53005, "时间戳验证失败"),
    
    // 请求数据相关错误 (54000-54999)
    REQUEST_DATA_INVALID(54001, "请求数据无效"),
    REQUEST_DATA_MISSING(54002, "请求数据缺失"),
    REQUEST_DATA_FORMAT_ERROR(54003, "请求数据格式错误"),
    REQUEST_DATA_TOO_LARGE(54004, "请求数据过大"),
    REQUEST_DATA_ENCODING_ERROR(54005, "请求数据编码错误"),
    
    // 响应数据相关错误 (55000-55999)
    RESPONSE_DATA_INVALID(55001, "响应数据无效"),
    RESPONSE_DATA_GENERATION_FAILED(55002, "响应数据生成失败"),
    RESPONSE_DATA_FORMAT_ERROR(55003, "响应数据格式错误"),
    RESPONSE_DATA_ENCODING_ERROR(55004, "响应数据编码错误"),
    RESPONSE_DATA_TOO_LARGE(55005, "响应数据过大"),
    
    // 参数验证相关错误 (56000-56999)
    PARAMETER_MISSING(56001, "必需参数缺失"),
    PARAMETER_INVALID(56002, "参数值无效"),
    PARAMETER_FORMAT_ERROR(56003, "参数格式错误"),
    PARAMETER_TYPE_ERROR(56004, "参数类型错误"),
    PARAMETER_RANGE_ERROR(56005, "参数值超出范围"),
    
    // 网络相关错误 (57000-57999)
    NETWORK_ERROR(57001, "网络错误"),
    NETWORK_TIMEOUT(57002, "网络超时"),
    NETWORK_UNREACHABLE(57003, "网络不可达"),
    CONNECTION_FAILED(57004, "连接失败"),
    CONNECTION_TIMEOUT(57005, "连接超时"),
    
    // 服务端相关错误 (58000-58999)
    SERVER_ERROR(58001, "服务器内部错误"),
    SERVER_UNAVAILABLE(58002, "服务器不可用"),
    SERVER_OVERLOADED(58003, "服务器过载"),
    SERVICE_MAINTENANCE(58004, "服务维护中"),
    INTERNAL_PROCESSING_ERROR(58005, "内部处理错误"),
    
    // 通用错误 (59000-59999)
    UNKNOWN_ERROR(59001, "未知错误"),
    INTERNAL_ERROR(59002, "内部错误"),
    OPERATION_NOT_SUPPORTED(59003, "不支持的操作"),
    RESOURCE_EXHAUSTED(59004, "资源耗尽"),
    RATE_LIMIT_EXCEEDED(59005, "请求频率超限"),
    PERMISSION_DENIED(59006, "权限被拒绝"),
    AUTHENTICATION_FAILED(59007, "认证失败"),
    AUTHORIZATION_FAILED(59008, "授权失败");
    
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
    public static RequestErrorCode fromCode(int code) {
        for (RequestErrorCode errorCode : values()) {
            if (errorCode.getCode() == code) {
                return errorCode;
            }
        }
        return UNKNOWN_ERROR;
    }
    
    /**
     * 判断是否为配置相关错误
     * 
     * @return 是否为配置相关错误
     */
    public boolean isConfigurationError() {
        return code >= 50000 && code < 51000;
    }
    
    /**
     * 判断是否为加密解密相关错误
     * 
     * @return 是否为加密解密相关错误
     */
    public boolean isEncryptionError() {
        return code >= 51000 && code < 52000;
    }
    
    /**
     * 判断是否为签名验证相关错误
     * 
     * @return 是否为签名验证相关错误
     */
    public boolean isSignatureError() {
        return code >= 52000 && code < 53000;
    }
    
    /**
     * 判断是否为时间戳验证相关错误
     * 
     * @return 是否为时间戳验证相关错误
     */
    public boolean isTimestampError() {
        return code >= 53000 && code < 54000;
    }
    
    /**
     * 判断是否为请求数据相关错误
     * 
     * @return 是否为请求数据相关错误
     */
    public boolean isRequestDataError() {
        return code >= 54000 && code < 55000;
    }
    
    /**
     * 判断是否为响应数据相关错误
     * 
     * @return 是否为响应数据相关错误
     */
    public boolean isResponseDataError() {
        return code >= 55000 && code < 56000;
    }
    
    /**
     * 判断是否为参数验证相关错误
     * 
     * @return 是否为参数验证相关错误
     */
    public boolean isParameterError() {
        return code >= 56000 && code < 57000;
    }
    
    /**
     * 判断是否为网络相关错误
     * 
     * @return 是否为网络相关错误
     */
    public boolean isNetworkError() {
        return code >= 57000 && code < 58000;
    }
    
    /**
     * 判断是否为服务端相关错误
     * 
     * @return 是否为服务端相关错误
     */
    public boolean isServerError() {
        return code >= 58000 && code < 59000;
    }
}
