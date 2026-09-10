package com.chunyuw.search;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AutoConfigurationImportsTest {
    @Test
    void importsAreLoadable() throws Exception {
        var resource = getClass().getClassLoader().getResourceAsStream("META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports");
        assertNotNull(resource);
        try (var reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            var names = reader.lines().filter(line -> !line.isBlank()).toList();
            org.junit.jupiter.api.Assertions.assertTrue(names.stream().allMatch(name -> name.contains("OpenSearch")));
            for (var name : names) Class.forName(name);
        }
    }
}
