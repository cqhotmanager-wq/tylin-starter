package com.chunyuw.search.service;

import com.chunyuw.search.exception.OpenSearchErrorCode;
import com.chunyuw.search.exception.OpenSearchException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.entity.ContentType;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.http.util.EntityUtils;
import org.opensearch.client.Request;
import org.opensearch.client.Response;
import org.opensearch.client.RestClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OpenSearchService {
    private final RestClient client;
    private final ObjectMapper objectMapper;
    private final int maxPageSize;

    public OpenSearchService(RestClient client, ObjectMapper objectMapper, int maxPageSize) {
        this.client = client;
        this.objectMapper = objectMapper;
        this.maxPageSize = maxPageSize;
    }

    private static boolean contains404(IOException e) {
        return e.getMessage() != null && e.getMessage().contains("404");
    }

    private static String path(String v) {
        return v.replace("/", "%2F");
    }

    private static boolean hasText(String v) {
        return v != null && !v.isBlank();
    }

    private static OpenSearchException failure(OpenSearchErrorCode c, String d, String i, String id, Throwable x) {
        return new OpenSearchException(c, d, i, id, null, x);
    }

    public void createIndex(String indexName, String mapping) {
        createIndex(indexName, "", mapping);
    }

    public void createIndex(String indexName, String settings, String mapping) {
        if (indexExists(indexName)) throw new OpenSearchException(OpenSearchErrorCode.INDEX_ALREADY_EXISTS, indexName);
        Map<String, Object> body = new HashMap<>();
        if (hasText(settings)) body.put("settings", readMap(settings));
        if (hasText(mapping)) body.put("mappings", readMap(mapping));
        perform("PUT", "/" + path(indexName), body, OpenSearchErrorCode.INDEX_CREATE_FAILED, indexName, null);
    }

    public boolean indexExists(String indexName) {
        try {
            return client.performRequest(new Request("HEAD", "/" + path(indexName))).getStatusLine().getStatusCode() < 400;
        } catch (IOException e) {
            if (contains404(e)) return false;
            throw failure(OpenSearchErrorCode.CONNECTION_FAILED, "检查索引失败", indexName, null, e);
        }
    }

    public void deleteIndex(String indexName) {
        if (!indexExists(indexName)) throw OpenSearchException.indexNotFound(indexName);
        perform("DELETE", "/" + path(indexName), Map.of(), OpenSearchErrorCode.INDEX_DELETE_FAILED, indexName, null);
    }

    public void refreshIndex(String indexName) {
        if (!indexExists(indexName)) throw OpenSearchException.indexNotFound(indexName);
        perform("POST", "/" + path(indexName) + "/_refresh", Map.of(), OpenSearchErrorCode.CONNECTION_FAILED, indexName, null);
    }

    public void addDocument(String indexName, String id, Object document) {
        requireIndex(indexName);
        perform("POST", "/" + path(indexName) + "/_doc" + (hasText(id) ? "/" + path(id) : ""), document, OpenSearchErrorCode.DOCUMENT_SAVE_FAILED, indexName, id);
    }

    public Map<String, Object> getDocument(String indexName, String id) {
        requireIndex(indexName);
        try {
            Map<String, Object> p = readMap(client.performRequest(new Request("GET", "/" + path(indexName) + "/_doc/" + path(id))));
            if (Boolean.FALSE.equals(p.get("found"))) throw OpenSearchException.documentNotFound(indexName, id);
            return objectMapper.convertValue(p.get("_source"), new TypeReference<>() {
            });
        } catch (IOException e) {
            throw failure(OpenSearchErrorCode.DOCUMENT_NOT_FOUND, "获取文档失败", indexName, id, e);
        }
    }

    public void updateDocument(String indexName, String id, Object document) {
        requireIndex(indexName);
        if (!documentExists(indexName, id)) throw OpenSearchException.documentNotFound(indexName, id);
        perform("POST", "/" + path(indexName) + "/_update/" + path(id), Map.of("doc", document), OpenSearchErrorCode.DOCUMENT_UPDATE_FAILED, indexName, id);
    }

    public void deleteDocument(String indexName, String id) {
        requireIndex(indexName);
        if (!documentExists(indexName, id)) throw OpenSearchException.documentNotFound(indexName, id);
        perform("DELETE", "/" + path(indexName) + "/_doc/" + path(id), Map.of(), OpenSearchErrorCode.DOCUMENT_DELETE_FAILED, indexName, id);
    }

    public boolean documentExists(String indexName, String id) {
        try {
            return client.performRequest(new Request("HEAD", "/" + path(indexName) + "/_doc/" + path(id))).getStatusLine().getStatusCode() < 400;
        } catch (IOException e) {
            if (contains404(e)) return false;
            throw failure(OpenSearchErrorCode.CONNECTION_FAILED, "检查文档失败", indexName, id, e);
        }
    }

    public void bulkAddDocuments(String indexName, List<Object> documents) {
        requireIndex(indexName);
        StringBuilder ndjson = new StringBuilder();
        try {
            for (Object d : documents) {
                ndjson.append(objectMapper.writeValueAsString(Map.of("index", Map.of("_index", indexName)))).append('\n').append(objectMapper.writeValueAsString(d)).append('\n');
            }
        } catch (IOException e) {
            throw failure(OpenSearchErrorCode.DOCUMENT_SERIALIZATION_FAILED, "文档序列化失败", indexName, null, e);
        }
        Request r = new Request("POST", "/_bulk");
        r.setEntity(new NStringEntity(ndjson.toString(), ContentType.create("application/x-ndjson")));
        try {
            Map<String, Object> p = readMap(client.performRequest(r));
            if (Boolean.TRUE.equals(p.get("errors")))
                throw new OpenSearchException(OpenSearchErrorCode.BULK_PARTIAL_FAILURE, bulkFailures(p));
        } catch (IOException e) {
            throw failure(OpenSearchErrorCode.BULK_OPERATION_FAILED, "批量添加文档失败", indexName, null, e);
        }
    }

    public List<Map<String, Object>> search(String indexName, Map<String, Object> query) {
        return search(indexName, query, 0, 10);
    }

    public List<Map<String, Object>> search(String indexName, Map<String, Object> query, int from, int size) {
        if (from < 0 || size <= 0 || size > maxPageSize)
            throw new IllegalArgumentException("Invalid OpenSearch pagination");
        requireIndex(indexName);
        Map<String, Object> b = new HashMap<>();
        b.put("query", query == null || query.isEmpty() ? Map.of("match_all", Map.of()) : query);
        b.put("from", from);
        b.put("size", size);
        Map<String, Object> p = perform("POST", "/" + path(indexName) + "/_search", b, OpenSearchErrorCode.QUERY_EXECUTION_FAILED, indexName, null);
        Map<String, Object> h = objectMapper.convertValue(p.get("hits"), new TypeReference<>() {
        });
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object hit : objectMapper.convertValue(h.get("hits"), List.class)) {
            Map<String, Object> i = objectMapper.convertValue(hit, new TypeReference<>() {
            });
            Map<String, Object> s = objectMapper.convertValue(i.get("_source"), new TypeReference<>() {
            });
            s.put("_id", i.get("_id"));
            out.add(s);
        }
        return out;
    }

    public RestClient getClient() {
        return client;
    }

    private void requireIndex(String i) {
        if (!indexExists(i)) throw OpenSearchException.indexNotFound(i);
    }

    private Map<String, Object> perform(String m, String e, Object b, OpenSearchErrorCode c, String i, String id) {
        Request r = new Request(m, e);
        try {
            r.setJsonEntity(objectMapper.writeValueAsString(b));
            return readMap(client.performRequest(r));
        } catch (IOException x) {
            throw failure(c, "OpenSearch 请求失败", i, id, x);
        }
    }

    private Map<String, Object> readMap(Response r) throws IOException {
        return objectMapper.readValue(EntityUtils.toString(r.getEntity()), new TypeReference<>() {
        });
    }

    private Map<String, Object> readMap(String s) {
        try {
            return objectMapper.readValue(s, new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new OpenSearchException(OpenSearchErrorCode.INDEX_MAPPING_INVALID, "映射配置无效", e);
        }
    }

    private String bulkFailures(Map<String, Object> payload) {
        List<?> items = objectMapper.convertValue(payload.get("items"), List.class);
        List<String> failures = new ArrayList<>();
        for (int position = 0; position < items.size(); position++) {
            Map<String, Object> operation = objectMapper.convertValue(items.get(position), new TypeReference<>() {
            });
            Map<String, Object> result = objectMapper.convertValue(operation.values().iterator().next(), new TypeReference<>() {
            });
            if (result.get("error") != null)
                failures.add("position=" + position + ", id=" + result.get("_id") + ", reason=" + String.valueOf(result.get("error")));
        }
        return "批量操作部分失败: " + String.join("; ", failures);
    }
}
