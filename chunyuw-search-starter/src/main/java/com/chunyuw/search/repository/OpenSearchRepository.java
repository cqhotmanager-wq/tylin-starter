package com.chunyuw.search.repository;

import com.chunyuw.search.annotation.OpenSearchDocument;
import com.chunyuw.search.annotation.OpenSearchId;
import com.chunyuw.search.service.OpenSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public abstract class OpenSearchRepository<T> {
    protected final OpenSearchService service;
    protected final ObjectMapper mapper;
    protected final Class<T> type;
    protected final String index;

    protected OpenSearchRepository(OpenSearchService service, ObjectMapper mapper, Class<T> type) {
        this.service = service;
        this.mapper = mapper;
        this.type = type;
        Meta m = metadata();
        this.index = m.index;
        if (m.create && !service.indexExists(index)) service.createIndex(index, m.settings, m.mapping);
    }

    public void save(T entity) {
        service.addDocument(index, id(entity), entity);
    }

    public T findById(String id) {
        return mapper.convertValue(service.getDocument(index, id), type);
    }

    public boolean existsById(String id) {
        return service.documentExists(index, id);
    }

    public void update(T entity) {
        service.updateDocument(index, id(entity), entity);
    }

    public void deleteById(String id) {
        service.deleteDocument(index, id);
    }

    public void delete(T e) {
        deleteById(id(e));
    }

    public void saveAll(List<T> e) {
        service.bulkAddDocuments(index, e.stream().map(v -> (Object) v).toList());
    }

    public List<T> search(Map<String, Object> q) {
        return convert(service.search(index, q));
    }

    public List<T> search(Map<String, Object> q, int f, int s) {
        return convert(service.search(index, q, f, s));
    }

    public void refresh() {
        service.refreshIndex(index);
    }

    private List<T> convert(List<Map<String, Object>> values) {
        return values.stream().map(v -> mapper.convertValue(v, type)).toList();
    }

    private Meta metadata() {
        OpenSearchDocument annotation = type.getAnnotation(OpenSearchDocument.class);
        if (annotation == null)
            throw new IllegalArgumentException("Entity must declare @OpenSearchDocument: " + type.getName());
        return new Meta(annotation.indexName(), annotation.createIndex(), annotation.settings(), annotation.mapping());
    }

    private String id(T entity) {
        List<Field> fields = Arrays.stream(type.getDeclaredFields()).filter(f -> f.isAnnotationPresent(OpenSearchId.class)).toList();
        if (fields.size() != 1)
            throw new IllegalArgumentException("Entity must declare exactly one @OpenSearchId: " + type.getName());
        try {
            Field f = fields.get(0);
            f.setAccessible(true);
            Object value = f.get(entity);
            if (value == null || value.toString().isBlank())
                throw new IllegalArgumentException("OpenSearch document id must not be blank");
            return value.toString();
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException("Cannot read OpenSearch document id", e);
        }
    }

    private record Meta(String index, boolean create, String settings, String mapping) {
    }
}
