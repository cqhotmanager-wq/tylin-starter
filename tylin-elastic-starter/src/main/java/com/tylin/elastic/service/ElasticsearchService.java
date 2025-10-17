package com.tylin.elastic.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.elastic.exception.ElasticsearchErrorCode;
import com.tylin.elastic.exception.ElasticsearchException;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.admin.indices.refresh.RefreshRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 服务类
 * 封装常用的 Elasticsearch 操作
 *
 * @author reagan
 */
@Slf4j
public class ElasticsearchService {

    private final RestHighLevelClient client;
    private final ObjectMapper objectMapper;

    public ElasticsearchService(RestHighLevelClient client, ObjectMapper objectMapper) {
        this.client = client;
        this.objectMapper = objectMapper;
    }

    /**
     * 创建索引
     *
     * @param indexName 索引名称
     * @param mapping   映射配置
     * @throws ElasticsearchException 创建失败时抛出
     */
    public void createIndex(String indexName, String mapping) throws ElasticsearchException {
        try {
            // 检查索引是否已存在
            if (indexExists(indexName)) {
                throw new ElasticsearchException(ElasticsearchErrorCode.INDEX_ALREADY_EXISTS, indexName);
            }

            CreateIndexRequest request = new CreateIndexRequest(indexName);
            if (StringUtils.hasText(mapping)) {
                request.mapping(mapping, XContentType.JSON);
            }
            CreateIndexResponse response = client.indices().create(request, RequestOptions.DEFAULT);
            
            if (!response.isAcknowledged()) {
                throw new ElasticsearchException(ElasticsearchErrorCode.INDEX_CREATE_FAILED, 
                        "索引创建未被确认", indexName);
            }
            
            log.info("索引创建成功: {}", indexName);
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.INDEX_CREATE_FAILED, 
                    "创建索引失败", indexName, null, e);
        }
    }

    /**
     * 检查索引是否存在
     *
     * @param indexName 索引名称
     * @return 是否存在
     * @throws ElasticsearchException 检查失败时抛出
     */
    public boolean indexExists(String indexName) throws ElasticsearchException {
        try {
            GetIndexRequest request = new GetIndexRequest(indexName);
            return client.indices().exists(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.CONNECTION_FAILED, 
                    "检查索引是否存在失败", indexName, null, e);
        }
    }

    /**
     * 删除索引
     *
     * @param indexName 索引名称
     * @throws ElasticsearchException 删除失败时抛出
     */
    public void deleteIndex(String indexName) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            DeleteIndexRequest request = new DeleteIndexRequest(indexName);
            boolean acknowledged = client.indices().delete(request, RequestOptions.DEFAULT).isAcknowledged();
            
            if (!acknowledged) {
                throw new ElasticsearchException(ElasticsearchErrorCode.INDEX_DELETE_FAILED, 
                        "索引删除未被确认", indexName);
            }
            
            log.info("索引删除成功: {}", indexName);
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.INDEX_DELETE_FAILED, 
                    "删除索引失败", indexName, null, e);
        }
    }

    /**
     * 刷新索引
     *
     * @param indexName 索引名称
     * @throws ElasticsearchException 刷新失败时抛出
     */
    public void refreshIndex(String indexName) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            RefreshRequest request = new RefreshRequest(indexName);
            client.indices().refresh(request, RequestOptions.DEFAULT);
            
            log.info("索引刷新成功: {}", indexName);
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.CONNECTION_FAILED, 
                    "刷新索引失败", indexName, null, e);
        }
    }

    /**
     * 添加文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @param document  文档内容
     * @throws ElasticsearchException 添加失败时抛出
     */
    public void addDocument(String indexName, String id, Object document) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            IndexRequest request = new IndexRequest(indexName);
            if (StringUtils.hasText(id)) {
                request.id(id);
            }
            
            String json = objectMapper.writeValueAsString(document);
            request.source(json, XContentType.JSON);
            
            IndexResponse response = client.index(request, RequestOptions.DEFAULT);
            
            if (response.getResult() == org.elasticsearch.action.DocWriteResponse.Result.CREATED ||
                response.getResult() == org.elasticsearch.action.DocWriteResponse.Result.UPDATED) {
                log.info("文档添加成功: index={}, id={}", indexName, id);
            } else {
                throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_SAVE_FAILED, 
                        "文档添加结果异常: " + response.getResult(), indexName, id);
            }
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_SERIALIZATION_FAILED, 
                    "文档序列化失败", indexName, null, e);
        } catch (Exception e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_SAVE_FAILED, 
                    "添加文档失败", indexName, null, e);
        }
    }

    /**
     * 获取文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @return 文档内容
     * @throws ElasticsearchException 获取失败时抛出
     */
    public Map<String, Object> getDocument(String indexName, String id) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            GetRequest request = new GetRequest(indexName, id);
            GetResponse response = client.get(request, RequestOptions.DEFAULT);
            
            if (!response.isExists()) {
                throw ElasticsearchException.documentNotFound(indexName, id);
            }
            
            return response.getSourceAsMap();
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_NOT_FOUND, 
                    "获取文档失败", indexName, null, e);
        }
    }

    /**
     * 更新文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @param document  文档内容
     * @throws ElasticsearchException 更新失败时抛出
     */
    public void updateDocument(String indexName, String id, Object document) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            // 检查文档是否存在
            if (!documentExists(indexName, id)) {
                throw ElasticsearchException.documentNotFound(indexName, id);
            }

            String json = objectMapper.writeValueAsString(document);
            UpdateRequest request = new UpdateRequest(indexName, id);
            request.doc(json, XContentType.JSON);
            
            UpdateResponse response = client.update(request, RequestOptions.DEFAULT);
            
            if (response.getResult() == org.elasticsearch.action.DocWriteResponse.Result.UPDATED ||
                response.getResult() == org.elasticsearch.action.DocWriteResponse.Result.NOOP) {
                log.info("文档更新成功: index={}, id={}", indexName, id);
            } else {
                throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_UPDATE_FAILED, 
                        "文档更新结果异常: " + response.getResult(), indexName, id);
            }
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_SERIALIZATION_FAILED, 
                    "文档序列化失败", indexName, null, e);
        } catch (Exception e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_UPDATE_FAILED, 
                    "更新文档失败", indexName, null, e);
        }
    }

    /**
     * 删除文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @throws ElasticsearchException 删除失败时抛出
     */
    public void deleteDocument(String indexName, String id) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            // 检查文档是否存在
            if (!documentExists(indexName, id)) {
                throw ElasticsearchException.documentNotFound(indexName, id);
            }

            DeleteRequest request = new DeleteRequest(indexName, id);
            DeleteResponse response = client.delete(request, RequestOptions.DEFAULT);
            
            if (response.getResult() == org.elasticsearch.action.DocWriteResponse.Result.DELETED) {
                log.info("文档删除成功: index={}, id={}", indexName, id);
            } else {
                throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_DELETE_FAILED, 
                        "文档删除结果异常: " + response.getResult(), indexName, id);
            }
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_DELETE_FAILED, 
                    "删除文档失败", indexName, null, e);
        }
    }

    /**
     * 检查文档是否存在
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @return 是否存在
     * @throws ElasticsearchException 检查失败时抛出
     */
    public boolean documentExists(String indexName, String id) throws ElasticsearchException {
        try {
            GetRequest request = new GetRequest(indexName, id);
            return client.exists(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticsearchException(ElasticsearchErrorCode.CONNECTION_FAILED, 
                    "检查文档是否存在失败", indexName, null, e);
        }
    }

    /**
     * 批量添加文档
     *
     * @param indexName 索引名称
     * @param documents 文档列表
     * @throws ElasticsearchException 批量添加失败时抛出
     */
    public void bulkAddDocuments(String indexName, List<Object> documents) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            BulkRequest bulkRequest = new BulkRequest();
            for (Object document : documents) {
                try {
                    String json = objectMapper.writeValueAsString(document);
                    IndexRequest request = new IndexRequest(indexName);
                    request.source(json, XContentType.JSON);
                    bulkRequest.add(request);
                } catch (IOException e) {
                    throw new ElasticsearchException(ElasticsearchErrorCode.DOCUMENT_SERIALIZATION_FAILED, 
                            "文档序列化失败", indexName, null, e);
                }
            }
            
            BulkResponse response = client.bulk(bulkRequest, RequestOptions.DEFAULT);
            
            if (response.hasFailures()) {
                throw ElasticsearchException.bulkOperationFailed(
                        "批量添加文档失败: " + response.buildFailureMessage(), null);
            }
            
            log.info("批量添加文档成功: index={}, 文档数量={}", indexName, documents.size());
        } catch (IOException e) {
            throw ElasticsearchException.bulkOperationFailed("批量添加文档失败", e);
        }
    }

    /**
     * 搜索文档
     *
     * @param indexName 索引名称
     * @param query     查询条件
     * @return 搜索结果
     * @throws ElasticsearchException 搜索失败时抛出
     */
    public List<Map<String, Object>> search(String indexName, QueryBuilder query) throws ElasticsearchException {
        return search(indexName, query, 0, 10);
    }

    /**
     * 搜索文档
     *
     * @param indexName 索引名称
     * @param query     查询条件
     * @param from      起始位置
     * @param size      返回数量
     * @return 搜索结果
     * @throws ElasticsearchException 搜索失败时抛出
     */
    public List<Map<String, Object>> search(String indexName, QueryBuilder query, int from, int size) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            SearchRequest searchRequest = new SearchRequest(indexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(query);
            sourceBuilder.from(from);
            sourceBuilder.size(size);
            searchRequest.source(sourceBuilder);

            SearchResponse response = client.search(searchRequest, RequestOptions.DEFAULT);
            List<Map<String, Object>> results = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                results.add(hit.getSourceAsMap());
            }
            
            log.info("搜索完成: index={}, 结果数量={}", indexName, results.size());
            return results;
        } catch (IOException e) {
            throw ElasticsearchException.queryFailed(indexName, query.toString(), e);
        }
    }

    /**
     * 获取搜索响应
     *
     * @param indexName 索引名称
     * @param query     查询条件
     * @return 搜索响应
     * @throws ElasticsearchException 搜索失败时抛出
     */
    public SearchResponse searchResponse(String indexName, QueryBuilder query) throws ElasticsearchException {
        return searchResponse(indexName, query, 0, 10);
    }

    /**
     * 获取搜索响应
     *
     * @param indexName 索引名称
     * @param query     查询条件
     * @param from      起始位置
     * @param size      返回数量
     * @return 搜索响应
     * @throws ElasticsearchException 搜索失败时抛出
     */
    public SearchResponse searchResponse(String indexName, QueryBuilder query, int from, int size) throws ElasticsearchException {
        try {
            // 检查索引是否存在
            if (!indexExists(indexName)) {
                throw ElasticsearchException.indexNotFound(indexName);
            }

            SearchRequest searchRequest = new SearchRequest(indexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(query);
            sourceBuilder.from(from);
            sourceBuilder.size(size);
            searchRequest.source(sourceBuilder);

            return client.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw ElasticsearchException.queryFailed(indexName, query.toString(), e);
        }
    }

    /**
     * 获取原生客户端
     *
     * @return RestHighLevelClient
     */
    public RestHighLevelClient getClient() {
        return client;
    }
}
