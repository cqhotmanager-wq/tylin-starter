package com.chunyuw.search.exception;

import lombok.Getter;

@Getter
public class OpenSearchException extends RuntimeException {
    private final OpenSearchErrorCode errorCode;
    private final String index;
    private final String documentId;
    private final String query;

    public OpenSearchException(OpenSearchErrorCode errorCode, String detail) {
        this(errorCode, detail, null, null, null, null);
    }

    public OpenSearchException(OpenSearchErrorCode errorCode, String detail, Throwable cause) {
        this(errorCode, detail, null, null, null, cause);
    }

    public OpenSearchException(OpenSearchErrorCode errorCode, String detail, String index,
                               String documentId, String query, Throwable cause) {
        super(buildMessage(errorCode, detail, index, documentId, query), cause);
        this.errorCode = errorCode;
        this.index = index;
        this.documentId = documentId;
        this.query = query;
    }

    public static OpenSearchException indexNotFound(String index) {
        return new OpenSearchException(OpenSearchErrorCode.INDEX_NOT_FOUND, null, index, null, null, null);
    }

    public static OpenSearchException documentNotFound(String index, String id) {
        return new OpenSearchException(OpenSearchErrorCode.DOCUMENT_NOT_FOUND, null, index, id, null, null);
    }

    private static String buildMessage(OpenSearchErrorCode code, String detail, String index,
                                       String documentId, String query) {
        StringBuilder message = new StringBuilder(code.getMessage());
        if (detail != null && !detail.isBlank()) message.append(" - ").append(detail);
        if (index != null) message.append(" (索引: ").append(index).append(')');
        if (documentId != null) message.append(" (文档ID: ").append(documentId).append(')');
        if (query != null) message.append(" (查询: ").append(query).append(')');
        return message.toString();
    }
}
