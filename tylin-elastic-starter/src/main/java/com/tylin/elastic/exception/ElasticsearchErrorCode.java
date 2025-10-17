package com.tylin.elastic.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Elasticsearch 错误码枚举
 * 
 * @author reagan
 */
@Getter
@AllArgsConstructor
public enum ElasticsearchErrorCode {
    
    // 连接相关错误 (1000-1999)
    CONNECTION_FAILED(21001, "Elasticsearch连接失败"),
    CONNECTION_TIMEOUT(21002, "Elasticsearch连接超时"),
    AUTHENTICATION_FAILED(21003, "Elasticsearch认证失败"),
    SSL_HANDSHAKE_FAILED(21004, "SSL握手失败"),
    
    // 索引相关错误 (2000-2999)
    INDEX_NOT_FOUND(22001, "索引不存在"),
    INDEX_ALREADY_EXISTS(22002, "索引已存在"),
    INDEX_CREATE_FAILED(22003, "索引创建失败"),
    INDEX_DELETE_FAILED(22004, "索引删除失败"),
    INDEX_MAPPING_INVALID(22005, "索引映射配置无效"),
    
    // 文档相关错误 (3000-3999)
    DOCUMENT_NOT_FOUND(23001, "文档不存在"),
    DOCUMENT_SAVE_FAILED(23002, "文档保存失败"),
    DOCUMENT_UPDATE_FAILED(23003, "文档更新失败"),
    DOCUMENT_DELETE_FAILED(23004, "文档删除失败"),
    DOCUMENT_SERIALIZATION_FAILED(23005, "文档序列化失败"),
    DOCUMENT_DESERIALIZATION_FAILED(23006, "文档反序列化失败"),
    
    // 查询相关错误 (4000-4999)
    QUERY_BUILD_FAILED(24001, "查询构建失败"),
    QUERY_EXECUTION_FAILED(24002, "查询执行失败"),
    QUERY_SYNTAX_ERROR(24003, "查询语法错误"),
    SEARCH_TIMEOUT(24004, "搜索超时"),
    
    // 批量操作错误 (5000-5999)
    BULK_OPERATION_FAILED(25001, "批量操作失败"),
    BULK_REQUEST_TOO_LARGE(25002, "批量请求过大"),
    BULK_PARTIAL_FAILURE(25003, "批量操作部分失败"),
    
    // 配置相关错误 (6000-6999)
    CONFIGURATION_INVALID(26001, "配置参数无效"),
    CONFIGURATION_MISSING(26002, "配置参数缺失"),
    CONFIGURATION_FORMAT_ERROR(26003, "配置格式错误"),
    
    // 通用错误 (9000-9999)
    UNKNOWN_ERROR(29001, "未知错误"),
    INTERNAL_ERROR(29002, "内部错误"),
    OPERATION_NOT_SUPPORTED(29003, "不支持的操作"),
    RESOURCE_EXHAUSTED(29004, "资源耗尽");
    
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
    public static ElasticsearchErrorCode fromCode(int code) {
        for (ElasticsearchErrorCode errorCode : values()) {
            if (errorCode.getCode() == code) {
                return errorCode;
            }
        }
        return UNKNOWN_ERROR;
    }
}