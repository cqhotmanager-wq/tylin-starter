package com.chunyuw.search;

import com.chunyuw.search.service.OpenSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;

class OpenSearchServiceValidationTest {
    private final OpenSearchService service = new OpenSearchService(null, new ObjectMapper(), 100);

    @Test
    void rejectsNegativeFrom() {
        assertThrows(IllegalArgumentException.class, () -> service.search("users", Map.of(), -1, 10));
    }

    @Test
    void rejectsNonPositiveSize() {
        assertThrows(IllegalArgumentException.class, () -> service.search("users", Map.of(), 0, 0));
    }

    @Test
    void rejectsOversizedPage() {
        assertThrows(IllegalArgumentException.class, () -> service.search("users", Map.of(), 0, 101));
    }
}
