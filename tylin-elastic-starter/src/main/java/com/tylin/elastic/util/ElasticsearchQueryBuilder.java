package com.tylin.elastic.util;

import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;

import java.util.Collection;

/**
 * Elasticsearch 查询构建工具类
 *
 * @author reagan
 */
public class ElasticsearchQueryBuilder {

    private final BoolQueryBuilder boolQuery;

    public ElasticsearchQueryBuilder() {
        this.boolQuery = QueryBuilders.boolQuery();
    }

    /**
     * 添加 must 条件
     *
     * @param query 查询条件
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder must(QueryBuilder query) {
        boolQuery.must(query);
        return this;
    }

    /**
     * 添加 should 条件
     *
     * @param query 查询条件
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder should(QueryBuilder query) {
        boolQuery.should(query);
        return this;
    }

    /**
     * 添加 must_not 条件
     *
     * @param query 查询条件
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder mustNot(QueryBuilder query) {
        boolQuery.mustNot(query);
        return this;
    }

    /**
     * 添加 filter 条件
     *
     * @param query 查询条件
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder filter(QueryBuilder query) {
        boolQuery.filter(query);
        return this;
    }

    /**
     * 精确匹配
     *
     * @param field 字段名
     * @param value 值
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder term(String field, Object value) {
        return must(QueryBuilders.termQuery(field, value));
    }

    /**
     * 多值精确匹配
     *
     * @param field  字段名
     * @param values 值列表
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder terms(String field, Collection<?> values) {
        return must(QueryBuilders.termsQuery(field, values));
    }

    /**
     * 文本匹配
     *
     * @param field 字段名
     * @param value 值
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder match(String field, Object value) {
        return must(QueryBuilders.matchQuery(field, value));
    }

    /**
     * 多字段文本匹配
     *
     * @param query  查询文本
     * @param fields 字段列表
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder multiMatch(String query, String... fields) {
        return must(QueryBuilders.multiMatchQuery(query, fields));
    }

    /**
     * 范围查询
     *
     * @param field 字段名
     * @return 范围查询构建器
     */
    public RangeQueryBuilder range(String field) {
        return new RangeQueryBuilder(this, field);
    }

    /**
     * 通配符查询
     *
     * @param field 字段名
     * @param value 通配符值
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder wildcard(String field, String value) {
        return must(QueryBuilders.wildcardQuery(field, value));
    }

    /**
     * 前缀查询
     *
     * @param field 字段名
     * @param value 前缀值
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder prefix(String field, String value) {
        return must(QueryBuilders.prefixQuery(field, value));
    }

    /**
     * 模糊查询
     *
     * @param field 字段名
     * @param value 值
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder fuzzy(String field, String value) {
        return must(QueryBuilders.fuzzyQuery(field, value));
    }

    /**
     * 存在查询
     *
     * @param field 字段名
     * @return 当前构建器
     */
    public ElasticsearchQueryBuilder exists(String field) {
        return must(QueryBuilders.existsQuery(field));
    }

    /**
     * 构建查询
     *
     * @return 查询构建器
     */
    public QueryBuilder build() {
        return boolQuery;
    }

    /**
     * 范围查询构建器
     */
    public static class RangeQueryBuilder {
        private final ElasticsearchQueryBuilder parent;
        private final org.elasticsearch.index.query.RangeQueryBuilder rangeQuery;

        public RangeQueryBuilder(ElasticsearchQueryBuilder parent, String field) {
            this.parent = parent;
            this.rangeQuery = QueryBuilders.rangeQuery(field);
        }

        public ElasticsearchQueryBuilder gte(Object value) {
            rangeQuery.gte(value);
            return parent.must(rangeQuery);
        }

        public ElasticsearchQueryBuilder gt(Object value) {
            rangeQuery.gt(value);
            return parent.must(rangeQuery);
        }

        public ElasticsearchQueryBuilder lte(Object value) {
            rangeQuery.lte(value);
            return parent.must(rangeQuery);
        }

        public ElasticsearchQueryBuilder lt(Object value) {
            rangeQuery.lt(value);
            return parent.must(rangeQuery);
        }

        public ElasticsearchQueryBuilder between(Object from, Object to) {
            rangeQuery.gte(from).lte(to);
            return parent.must(rangeQuery);
        }
    }
}
