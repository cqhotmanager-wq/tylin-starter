package com.chunyuw.encrypt;

import com.chunyuw.encrypt.config.EncryptAutoConfiguration;
import com.chunyuw.encrypt.handler.EncryptedResponseBodyAdvice;
import com.chunyuw.encrypt.resolver.EncryptedRequestArgumentResolver;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import com.fasterxml.jackson.databind.ObjectMapper;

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
            for (var name : reader.lines().filter(line -> !line.isBlank()).toList()) Class.forName(name);
        }
    }

    @Test
    void encryptAutoConfigurationWorksWithObjectMapper() {
        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(EncryptAutoConfiguration.class))
                .withBean(ObjectMapper.class, ObjectMapper::new)
                .withPropertyValues(
                        "app.encrypt.enabled=true",
                        "app.encrypt.key=12345678901234567890123456789012"
                )
                .run(context -> {
                    assertNotNull(context.getBean(EncryptedRequestArgumentResolver.class));
                    assertNotNull(context.getBean(EncryptedResponseBodyAdvice.class));
                });
    }
}
