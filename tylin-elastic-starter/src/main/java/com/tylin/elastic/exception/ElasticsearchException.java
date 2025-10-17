package com.tylin.elastic.exception;

import lombok.Getter;

/**
 * Elasticsearch 自定义异常
 * 
 * @author reagan
 */
@Getter
public class ElasticsearchException extends RuntimeException {
    
    /**
     * 错误码
     */
    private final int errorCode;
    
    /**
     * 错误消息
     */
    private final String errorMessage;
    
    /**
     * 索引名称
     */
    private final String index;
    
    /**
     * 文档ID
     */
    private final String documentId;
    
    /**
     * 查询条件
     */
    private final String query;
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     */
    public ElasticsearchException(ElasticsearchErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.index = null;
        this.documentId = null;
        this.query = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     */
    public ElasticsearchException(ElasticsearchErrorCode errorCode, String detail) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.index = null;
        this.documentId = null;
        this.query = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param cause 原始异常
     */
    public ElasticsearchException(ElasticsearchErrorCode errorCode, String detail, Throwable cause) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : ""), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.index = null;
        this.documentId = null;
        this.query = null;
    }
    
    /**
     * 构造函数
     * 
     * @param errorCode 错误码枚举
     * @param cause 原始异常
     */
    public ElasticsearchException(ElasticsearchErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.index = null;
        this.documentId = null;
        this.query = null;
    }
    
    /**
     * 构造函数 - 带索引信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param index 索引名称
     */
    public ElasticsearchException(ElasticsearchErrorCode errorCode, String detail, String index) {
        super(errorCode.getMessage() + (detail != null ? " - " + detail : "") + (index != null ? " (索引: " + index + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.index = index;
        this.documentId = null;
        this.query = null;
    }
    
    /**
     * 构造函数 - 带索引和文档ID信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param index 索引名称
     * @param documentId 文档ID
     */
    public ElasticsearchException(ElasticsearchErrorCode errorCode, String detail, String index, String documentId) {
        super(errorCode.getMessage() + 
              (detail != null ? " - " + detail : "") + 
              (index != null ? " (索引: " + index + ")" : "") + 
              (documentId != null ? " (文档ID: " + documentId + ")" : ""));
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.index = index;
        this.documentId = documentId;
        this.query = null;
    }
    
    /**
     * 构造函数 - 带查询信息
     * 
     * @param errorCode 错误码枚举
     * @param detail 详细描述
     * @param index 索引名称
     * @param query 查询条件
     * @param cause 原始异常
     */
    public ElasticsearchException(ElasticsearchErrorCode errorCode, String detail, String index, String query, Throwable cause) {
        super(errorCode.getMessage() + 
              (detail != null ? " - " + detail : "") + 
              (index != null ? " (索引: " + index + ")" : "") + 
              (query != null ? " (查询: " + query + ")" : ""), cause);
        this.errorCode = errorCode.getCode();
        this.errorMessage = errorCode.getMessage();
        this.index = index;
        this.documentId = null;
        this.query = query;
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
     * 判断是否为索引相关错误
     * 
     * @return 是否为索引相关错误
     */
    public boolean isIndexError() {
        return errorCode >= 2000 && errorCode < 3000;
    }
    
    /**
     * 判断是否为文档相关错误
     * 
     * @return 是否为文档相关错误
     */
    public boolean isDocumentError() {
        return errorCode >= 3000 && errorCode < 4000;
    }
    
    /**
     * 判断是否为查询相关错误
     * 
     * @return 是否为查询相关错误
     */
    public boolean isQueryError() {
        return errorCode >= 4000 && errorCode < 5000;
    }
    
    /**
     * 判断是否为批量操作错误
     * 
     * @return 是否为批量操作错误
     */
    public boolean isBulkError() {
        return errorCode >= 5000 && errorCode < 6000;
    }
    
    /**
     * 判断是否为配置相关错误
     * 
     * @return 是否为配置相关错误
     */
    public boolean isConfigurationError() {
        return errorCode >= 6000 && errorCode < 7000;
    }
    
    /**
     * 创建连接失败异常
     * 
     * @param detail 详细描述
     * @return 异常对象
     */
    public static ElasticsearchException connectionFailed(String detail) {
        return new ElasticsearchException(ElasticsearchErrorCode.CONNECTION_FAILED, detail);
    }
    
    /**
     * 创建连接失败异常
     * 
     * @param detail 详细描述
     * @param cause 原始异常
     * @return 异常对象
     */
    public static ElasticsearchException connectionFailed(String detail, Throwable cause) {
        return new ElasticsearchException(ElasticsearchErrorCode.CONNECTION_FAILED, detail, cause);
    }
    
    /**
     * 创建索引不存在异常
     * 
     * @param indexName 索引名称
     * @return 异常对象
     */
    public static ElasticsearchException indexNotFound(String indexName) {
        return new ElasticsearchException(ElasticsearchErrorCode.INDEX_NOT_FOUND, "索引不存在", indexName);
    }
    
    /**
     * 创建文档不存在异常
     * 
     * @param indexName 索引名称
     * @param documentId 文档ID
     * @return 异常对象
     */
    public static ElasticsearchException documentNotFound(String indexName, String documentId) {
        return new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_NOT_FOUND, "文档不存在", indexName, documentId);
    }
    
    /**
     * 创建查询失败异常
     * 
     * @param indexName 索引名称
     * @param query 查询条件
     * @param cause 原始异常
     * @return 异常对象
     */
    public static ElasticsearchException queryFailed(String indexName, String query, Throwable cause) {
        return new ElasticsearchException(ElasticsearchErrorCode.QUERY_EXECUTION_FAILED, "查询失败", indexName, query, cause);
    }
    
    /**
     * 创建批量操作失败异常
     * 
     * @param detail 详细描述
     * @param cause 原始异常
     * @return 异常对象
     */
    public static ElasticsearchException bulkOperationFailed(String detail, Throwable cause) {
        return new ElasticsearchException(ElasticsearchErrorCode.BULK_OPERATION_FAILED, detail, cause);
    }
}