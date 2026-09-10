package com.chunyuw.search;

import com.chunyuw.search.config.OpenSearchProperties;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OpenSearchPropertiesTest {
    @Test
    void validatesRequiredHosts() {
        OpenSearchProperties p = new OpenSearchProperties();
        assertThrows(IllegalStateException.class, p::validate);
    }

    @Test
    void validatesCredentialPair() {
        OpenSearchProperties p = new OpenSearchProperties();
        p.setHosts(List.of("localhost:9200"));
        p.setUsername("admin");
        assertThrows(IllegalStateException.class, p::validate);
    }

    @Test
    void acceptsValidConfiguration() {
        OpenSearchProperties p = new OpenSearchProperties();
        p.setHosts(List.of("localhost:9200"));
        assertDoesNotThrow(p::validate);
    }
}
