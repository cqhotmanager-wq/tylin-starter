package com.tylin.elastic.service;

import com.fasterxml.jackson.databind.ObjectMapper;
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
     * @return 是否创建成功
     */
    public boolean createIndex(String indexName, String mapping) {
        try {
            CreateIndexRequest request = new CreateIndexRequest(indexName);
            if (StringUtils.hasText(mapping)) {
                request.mapping(mapping, XContentType.JSON);
            }
            CreateIndexResponse response = client.indices().create(request, RequestOptions.DEFAULT);
            return response.isAcknowledged();
        } catch (IOException e) {
            log.error("创建索引失败: {}", indexName, e);
            return false;
        }
    }

    /**
     * 检查索引是否存在
     *
     * @param indexName 索引名称
     * @return 是否存在
     */
    public boolean indexExists(String indexName) {
        try {
            GetIndexRequest request = new GetIndexRequest(indexName);
            return client.indices().exists(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("检查索引是否存在失败: {}", indexName, e);
            return false;
        }
    }

    /**
     * 删除索引
     *
     * @param indexName 索引名称
     * @return 是否删除成功
     */
    public boolean deleteIndex(String indexName) {
        try {
            DeleteIndexRequest request = new DeleteIndexRequest(indexName);
            return client.indices().delete(request, RequestOptions.DEFAULT).isAcknowledged();
        } catch (IOException e) {
            log.error("删除索引失败: {}", indexName, e);
            return false;
        }
    }

    /**
     * 刷新索引
     *
     * @param indexName 索引名称
     */
    public void refreshIndex(String indexName) {
        try {
            RefreshRequest request = new RefreshRequest(indexName);
            client.indices().refresh(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("刷新索引失败: {}", indexName, e);
        }
    }

    /**
     * 添加文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @param document  文档内容
     * @return 是否添加成功
     */
    public boolean addDocument(String indexName, String id, Object document) {
        try {
            IndexRequest request = new IndexRequest(indexName);
            if (StringUtils.hasText(id)) {
                request.id(id);
            }
            request.source(objectMapper.writeValueAsString(document), XContentType.JSON);
            IndexResponse response = client.index(request, RequestOptions.DEFAULT);
            return response.getResult().toString().equals("CREATED") || response.getResult().toString().equals("UPDATED");
        } catch (Exception e) {
            log.error("添加文档失败: index={}, id={}", indexName, id, e);
            return false;
        }
    }

    /**
     * 获取文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @return 文档内容
     */
    public Map<String, Object> getDocument(String indexName, String id) {
        try {
            GetRequest request = new GetRequest(indexName, id);
            GetResponse response = client.get(request, RequestOptions.DEFAULT);
            if (response.isExists()) {
                return response.getSourceAsMap();
            }
        } catch (IOException e) {
            log.error("获取文档失败: index={}, id={}", indexName, id, e);
        }
        return null;
    }

    /**
     * 更新文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @param document  文档内容
     * @return 是否更新成功
     */
    public boolean updateDocument(String indexName, String id, Object document) {
        try {
            UpdateRequest request = new UpdateRequest(indexName, id);
            request.doc(objectMapper.writeValueAsString(document), XContentType.JSON);
            UpdateResponse response = client.update(request, RequestOptions.DEFAULT);
            return response.getResult().toString().equals("UPDATED") || response.getResult().toString().equals("NOOP");
        } catch (Exception e) {
            log.error("更新文档失败: index={}, id={}", indexName, id, e);
            return false;
        }
    }

    /**
     * 删除文档
     *
     * @param indexName 索引名称
     * @param id        文档ID
     * @return 是否删除成功
     */
    public boolean deleteDocument(String indexName, String id) {
        try {
            DeleteRequest request = new DeleteRequest(indexName, id);
            DeleteResponse response = client.delete(request, RequestOptions.DEFAULT);
            return response.getResult().toString().equals("DELETED");
        } catch (IOException e) {
            log.error("删除文档失败: index={}, id={}", indexName, id, e);
            return false;
        }
    }

    /**
     * 批量添加文档
     *
     * @param indexName 索引名称
     * @param documents 文档列表
     * @return 是否批量添加成功
     */
    public boolean bulkAddDocuments(String indexName, List<Object> documents) {
        try {
            BulkRequest bulkRequest = new BulkRequest();
            for (Object document : documents) {
                IndexRequest request = new IndexRequest(indexName);
                request.source(objectMapper.writeValueAsString(document), XContentType.JSON);
                bulkRequest.add(request);
            }
            BulkResponse response = client.bulk(bulkRequest, RequestOptions.DEFAULT);
            return !response.hasFailures();
        } catch (Exception e) {
            log.error("批量添加文档失败: index={}", indexName, e);
            return false;
        }
    }

    /**
     * 搜索文档
     *
     * @param indexName 索引名称
     * @param query     查询条件
     * @return 搜索结果
     */
    public List<Map<String, Object>> search(String indexName, QueryBuilder query) {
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
     */
    public List<Map<String, Object>> search(String indexName, QueryBuilder query, int from, int size) {
        try {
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
            return results;
        } catch (IOException e) {
            log.error("搜索文档失败: index={}", indexName, e);
            return new ArrayList<>();
        }
    }

    /**
     * 获取搜索响应
     *
     * @param indexName 索引名称
     * @param query     查询条件
     * @return 搜索响应
     */
    public SearchResponse searchResponse(String indexName, QueryBuilder query) {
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
     */
    public SearchResponse searchResponse(String indexName, QueryBuilder query, int from, int size) {
        try {
            SearchRequest searchRequest = new SearchRequest(indexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(query);
            sourceBuilder.from(from);
            sourceBuilder.size(size);
            searchRequest.source(sourceBuilder);

            return client.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("搜索文档失败: index={}", indexName, e);
            return null;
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
