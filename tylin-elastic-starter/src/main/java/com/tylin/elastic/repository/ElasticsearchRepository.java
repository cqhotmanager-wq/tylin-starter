package com.tylin.elastic.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.elastic.annotation.ElasticsearchDocument;
import com.tylin.elastic.annotation.ElasticsearchId;
import com.tylin.elastic.exception.ElasticsearchException;
import com.tylin.elastic.service.ElasticsearchService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.QueryBuilder;
import org.springframework.lang.Nullable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 仓库基类
 * 提供基础的 CRUD 操作
 *
 * @author reagan
 */
@Slf4j
public abstract class ElasticsearchRepository<T> {

    protected final ElasticsearchService elasticsearchService;
    protected final ObjectMapper objectMapper;
    protected final Class<T> entityClass;
    protected final String indexName;

    public ElasticsearchRepository(@Nullable ElasticsearchService elasticsearchService, ObjectMapper objectMapper, Class<T> entityClass) {
        this.elasticsearchService = elasticsearchService;
        this.objectMapper = objectMapper;
        this.entityClass = entityClass;
        this.indexName = getIndexName();
        if (elasticsearchService == null) {
            log.warn("Elasticsearch is enabled but ElasticsearchService is not available");
        } else {
            initializeIndex();
        }
    }

    /**
     * 获取索引名称
     *
     * @return 索引名称
     */
    private String getIndexName() {
        ElasticsearchDocument annotation = entityClass.getAnnotation(ElasticsearchDocument.class);
        if (annotation != null) {
            return annotation.indexName();
        }
        return entityClass.getSimpleName().toLowerCase();
    }

    /**
     * 初始化索引
     */
    private void initializeIndex() {
        try {
            ElasticsearchDocument annotation = entityClass.getAnnotation(ElasticsearchDocument.class);
            if (annotation != null && annotation.createIndex() && !elasticsearchService.indexExists(indexName)) {
                elasticsearchService.createIndex(indexName, annotation.mapping());
            }
        } catch (ElasticsearchException e) {
            log.error("初始化索引失败: {}", indexName, e);
            throw new RuntimeException("初始化索引失败: " + indexName, e);
        }
    }

    /**
     * 保存实体
     *
     * @param entity 实体对象
     * @throws ElasticsearchException 保存失败时抛出
     */
    public void save(T entity) throws ElasticsearchException {
        String id = getId(entity);
        elasticsearchService.addDocument(indexName, id, entity);
    }

    /**
     * 根据 ID 查找实体
     *
     * @param id ID
     * @return 实体对象
     * @throws ElasticsearchException 查找失败时抛出
     */
    public T findById(String id) throws ElasticsearchException {
        Map<String, Object> source = elasticsearchService.getDocument(indexName, id);
        return objectMapper.convertValue(source, entityClass);
    }

    /**
     * 更新实体
     *
     * @param entity 实体对象
     * @throws ElasticsearchException 更新失败时抛出
     */
    public void update(T entity) throws ElasticsearchException {
        String id = getId(entity);
        elasticsearchService.updateDocument(indexName, id, entity);
    }

    /**
     * 根据 ID 删除实体
     *
     * @param id ID
     * @throws ElasticsearchException 删除失败时抛出
     */
    public void deleteById(String id) throws ElasticsearchException {
        elasticsearchService.deleteDocument(indexName, id);
    }

    /**
     * 删除实体
     *
     * @param entity 实体对象
     * @throws ElasticsearchException 删除失败时抛出
     */
    public void delete(T entity) throws ElasticsearchException {
        String id = getId(entity);
        deleteById(id);
    }

    /**
     * 批量保存
     *
     * @param entities 实体列表
     * @throws ElasticsearchException 批量保存失败时抛出
     */
    public void saveAll(List<T> entities) throws ElasticsearchException {
        List<Object> objects = entities.stream()
                .map(entity -> (Object) entity)
                .collect(java.util.stream.Collectors.toList());
        elasticsearchService.bulkAddDocuments(indexName, objects);
    }

    /**
     * 搜索
     *
     * @param query 查询条件
     * @return 结果列表
     * @throws ElasticsearchException 搜索失败时抛出
     */
    public List<T> search(QueryBuilder query) throws ElasticsearchException {
        List<Map<String, Object>> sources = elasticsearchService.search(indexName, query);
        return sources.stream()
                .map(source -> objectMapper.convertValue(source, entityClass))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 搜索（分页）
     *
     * @param query 查询条件
     * @param from  起始位置
     * @param size  返回数量
     * @return 结果列表
     * @throws ElasticsearchException 搜索失败时抛出
     */
    public List<T> search(QueryBuilder query, int from, int size) throws ElasticsearchException {
        List<Map<String, Object>> sources = elasticsearchService.search(indexName, query, from, size);
        return sources.stream()
                .map(source -> objectMapper.convertValue(source, entityClass))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取实体的 ID
     *
     * @param entity 实体对象
     * @return ID
     */
    private String getId(T entity) {
        try {
            Field[] fields = entityClass.getDeclaredFields();
            for (Field field : fields) {
                if (field.isAnnotationPresent(ElasticsearchId.class)) {
                    field.setAccessible(true);
                    Object id = field.get(entity);
                    return id != null ? id.toString() : null;
                }
            }
            // 如果没有找到 @ElasticsearchId 注解，尝试查找 id 字段
            try {
                Field idField = entityClass.getDeclaredField("id");
                idField.setAccessible(true);
                Object id = idField.get(entity);
                return id != null ? id.toString() : null;
            } catch (NoSuchFieldException e) {
                // 忽略
            }
        } catch (Exception e) {
            log.error("获取实体 ID 失败", e);
        }
        return null;
    }

    /**
     * 刷新索引
     * 
     * @throws ElasticsearchException 刷新失败时抛出
     */
    public void refresh() throws ElasticsearchException {
        elasticsearchService.refreshIndex(indexName);
    }
}
