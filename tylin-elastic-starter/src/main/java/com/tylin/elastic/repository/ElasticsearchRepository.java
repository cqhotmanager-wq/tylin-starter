package com.tylin.elastic.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.elastic.annotation.ElasticsearchDocument;
import com.tylin.elastic.annotation.ElasticsearchId;
import com.tylin.elastic.service.ElasticsearchService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.QueryBuilder;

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

    public ElasticsearchRepository(ElasticsearchService elasticsearchService, ObjectMapper objectMapper, Class<T> entityClass) {
        this.elasticsearchService = elasticsearchService;
        this.objectMapper = objectMapper;
        this.entityClass = entityClass;
        this.indexName = getIndexName();
        initializeIndex();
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
        ElasticsearchDocument annotation = entityClass.getAnnotation(ElasticsearchDocument.class);
        if (annotation != null && annotation.createIndex() && !elasticsearchService.indexExists(indexName)) {
            elasticsearchService.createIndex(indexName, annotation.mapping());
        }
    }

    /**
     * 保存实体
     *
     * @param entity 实体对象
     * @return 是否保存成功
     */
    public boolean save(T entity) {
        String id = getId(entity);
        return elasticsearchService.addDocument(indexName, id, entity);
    }

    /**
     * 根据 ID 查找实体
     *
     * @param id ID
     * @return 实体对象
     */
    public T findById(String id) {
        Map<String, Object> source = elasticsearchService.getDocument(indexName, id);
        if (source != null) {
            return objectMapper.convertValue(source, entityClass);
        }
        return null;
    }

    /**
     * 更新实体
     *
     * @param entity 实体对象
     * @return 是否更新成功
     */
    public boolean update(T entity) {
        String id = getId(entity);
        return elasticsearchService.updateDocument(indexName, id, entity);
    }

    /**
     * 根据 ID 删除实体
     *
     * @param id ID
     * @return 是否删除成功
     */
    public boolean deleteById(String id) {
        return elasticsearchService.deleteDocument(indexName, id);
    }

    /**
     * 删除实体
     *
     * @param entity 实体对象
     * @return 是否删除成功
     */
    public boolean delete(T entity) {
        String id = getId(entity);
        return deleteById(id);
    }

    /**
     * 批量保存
     *
     * @param entities 实体列表
     * @return 是否保存成功
     */
    public boolean saveAll(List<T> entities) {
        List<Object> objects = entities.stream()
                .map(entity -> (Object) entity)
                .collect(java.util.stream.Collectors.toList());
        return elasticsearchService.bulkAddDocuments(indexName, objects);
    }

    /**
     * 搜索
     *
     * @param query 查询条件
     * @return 结果列表
     */
    public List<T> search(QueryBuilder query) {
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
     */
    public List<T> search(QueryBuilder query, int from, int size) {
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
     */
    public void refresh() {
        elasticsearchService.refreshIndex(indexName);
    }
}
