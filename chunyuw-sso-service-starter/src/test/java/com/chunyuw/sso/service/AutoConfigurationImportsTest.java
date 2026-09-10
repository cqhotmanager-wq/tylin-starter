package com.chunyuw.sso.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * 自动配置导入文件测试。
 */
class AutoConfigurationImportsTest {
    @Test
    void importsAreLoadable() throws Exception {
        Path path = Path.of("src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports");
        assertTrue(Files.readString(path).contains("SsoServiceAutoConfiguration"));
    }
}
