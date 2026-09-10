package com.chunyuw.timeseries;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 自动配置导入文件测试。
 *
 * @author reagan
 */
class AutoConfigurationImportsTest {

    @Test
    void importsAreLoadable() throws Exception {
        var resource = getClass().getClassLoader().getResourceAsStream(
                "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports");
        assertNotNull(resource);
        try (var reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            var names = reader.lines().filter(line -> !line.isBlank()).toList();
            assertTrue(names.stream().allMatch(name -> name.contains("Timeseries")));
            for (var name : names) {
                Class.forName(name);
            }
        }
    }
}
