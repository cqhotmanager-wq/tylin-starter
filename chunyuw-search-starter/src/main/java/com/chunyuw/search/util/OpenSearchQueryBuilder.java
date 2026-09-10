package com.chunyuw.search.util;

import java.util.*;

public class OpenSearchQueryBuilder {
    private final List<Map<String, Object>> must = new ArrayList<>(), should = new ArrayList<>(), mustNot = new ArrayList<>(), filter = new ArrayList<>();

    public OpenSearchQueryBuilder must(Map<String, Object> q) {
        must.add(q);
        return this;
    }

    public OpenSearchQueryBuilder should(Map<String, Object> q) {
        should.add(q);
        return this;
    }

    public OpenSearchQueryBuilder mustNot(Map<String, Object> q) {
        mustNot.add(q);
        return this;
    }

    public OpenSearchQueryBuilder filter(Map<String, Object> q) {
        filter.add(q);
        return this;
    }

    public OpenSearchQueryBuilder term(String f, Object v) {
        return must(Map.of("term", Map.of(f, v)));
    }

    public OpenSearchQueryBuilder terms(String f, Collection<?> v) {
        return must(Map.of("terms", Map.of(f, v)));
    }

    public OpenSearchQueryBuilder match(String f, Object v) {
        return must(Map.of("match", Map.of(f, v)));
    }

    public OpenSearchQueryBuilder multiMatch(String q, String... f) {
        return must(Map.of("multi_match", Map.of("query", q, "fields", Arrays.asList(f))));
    }

    public Range range(String f) {
        return new Range(this, f);
    }

    public OpenSearchQueryBuilder wildcard(String f, String v) {
        return must(Map.of("wildcard", Map.of(f, v)));
    }

    public OpenSearchQueryBuilder prefix(String f, String v) {
        return must(Map.of("prefix", Map.of(f, v)));
    }

    public OpenSearchQueryBuilder fuzzy(String f, String v) {
        return must(Map.of("fuzzy", Map.of(f, v)));
    }

    public OpenSearchQueryBuilder exists(String f) {
        return must(Map.of("exists", Map.of("field", f)));
    }

    public Map<String, Object> build() {
        Map<String, Object> b = new LinkedHashMap<>();
        if (!must.isEmpty()) b.put("must", must);
        if (!should.isEmpty()) b.put("should", should);
        if (!mustNot.isEmpty()) b.put("must_not", mustNot);
        if (!filter.isEmpty()) b.put("filter", filter);
        return Map.of("bool", b);
    }

    public static class Range {
        private final OpenSearchQueryBuilder p;
        private final String f;

        Range(OpenSearchQueryBuilder p, String f) {
            this.p = p;
            this.f = f;
        }

        private OpenSearchQueryBuilder add(String k, Object v) {
            return p.must(Map.of("range", Map.of(f, Map.of(k, v))));
        }

        public OpenSearchQueryBuilder gte(Object v) {
            return add("gte", v);
        }

        public OpenSearchQueryBuilder gt(Object v) {
            return add("gt", v);
        }

        public OpenSearchQueryBuilder lte(Object v) {
            return add("lte", v);
        }

        public OpenSearchQueryBuilder lt(Object v) {
            return add("lt", v);
        }

        public OpenSearchQueryBuilder between(Object a, Object b) {
            return p.must(Map.of("range", Map.of(f, Map.of("gte", a, "lte", b))));
        }
    }
}
