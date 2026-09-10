package com.chunyuw.search;

import com.chunyuw.search.util.OpenSearchQueryBuilder;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenSearchQueryBuilderTest {
    @Test
    void buildsSupportedQueries() {
        Map<String, Object> query = new OpenSearchQueryBuilder().term("status", "active").terms("role", java.util.List.of("a", "b")).match("name", "张三").multiMatch("x", "a", "b").wildcard("code", "a*").prefix("code", "a").fuzzy("name", "zhang").exists("email").range("age").between(18, 65).build();
        String text = query.toString();
        for (String name : java.util.List.of("term", "terms", "match", "multi_match", "wildcard", "prefix", "fuzzy", "exists", "range"))
            assertTrue(text.contains(name));
    }
}
