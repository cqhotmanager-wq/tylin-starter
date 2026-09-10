package com.chunyuw.search.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OpenSearchErrorCode {
    CONNECTION_FAILED(21001, "OpenSearch连接失败"),
    CONNECTION_TIMEOUT(21002, "OpenSearch连接超时"),
    AUTHENTICATION_FAILED(21003, "OpenSearch认证失败"),
    SSL_HANDSHAKE_FAILED(21004, "SSL握手失败"),
    INDEX_NOT_FOUND(22001, "索引不存在"),
    INDEX_ALREADY_EXISTS(22002, "索引已存在"),
    INDEX_CREATE_FAILED(22003, "索引创建失败"),
    INDEX_DELETE_FAILED(22004, "索引删除失败"),
    INDEX_MAPPING_INVALID(22005, "索引映射配置无效"),
    DOCUMENT_NOT_FOUND(23001, "文档不存在"),
    DOCUMENT_SAVE_FAILED(23002, "文档保存失败"),
    DOCUMENT_UPDATE_FAILED(23003, "文档更新失败"),
    DOCUMENT_DELETE_FAILED(23004, "文档删除失败"),
    DOCUMENT_SERIALIZATION_FAILED(23005, "文档序列化失败"),
    DOCUMENT_DESERIALIZATION_FAILED(23006, "文档反序列化失败"),
    QUERY_BUILD_FAILED(24001, "查询构建失败"),
    QUERY_EXECUTION_FAILED(24002, "查询执行失败"),
    SEARCH_TIMEOUT(24004, "搜索超时"),
    BULK_OPERATION_FAILED(25001, "批量操作失败"),
    BULK_PARTIAL_FAILURE(25003, "批量操作部分失败"),
    CONFIGURATION_INVALID(26001, "配置参数无效"),
    CONFIGURATION_MISSING(26002, "配置参数缺失"),
    UNKNOWN_ERROR(29001, "未知错误");

    private final int code;
    private final String message;
}
