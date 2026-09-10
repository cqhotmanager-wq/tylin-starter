package com.chunyuw.generator;

import com.chunyuw.generator.config.IdProperties;
import com.chunyuw.generator.model.IdGenerationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class IdGeneratorTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(com.chunyuw.generator.autoconfigure.GeneratorAutoConfiguration.class);

    private CosIdGenerator generator() {
        IdProperties p = new IdProperties();
        p.setNodeId(1);
        p.setMaxBatchSize(1000);
        IdProperties.SceneTemplate order = new IdProperties.SceneTemplate();
        order.setPrefix("ORD");
        order.setDatePattern("yyyyMMdd");
        order.setSequenceWidth(18);
        p.setScenes(Map.of("order", order));
        return new CosIdGenerator(p);
    }

    @Test
    void generatesLongStringAndBatch() {
        IdGenerator g = generator();
        assertTrue(g.generate() > 0);
        assertFalse(g.generateAsString().isBlank());
        assertEquals(3, g.generateBatch(3).stream().distinct().count());
        assertThrows(IllegalArgumentException.class, () -> g.generateBatch(1001));
    }

    @Test
    void generatesBusinessSceneNumber() {
        IdGenerator g = generator();
        String businessId = g.generateBusinessId(IdGenerationRequest.builder()
                .sceneCode("order")
                .suffix("A")
                .businessTime(LocalDateTime.of(2026, 9, 7, 12, 30, 0))
                .build());
        assertTrue(businessId.startsWith("ORD-order-20260907-"));
        assertTrue(businessId.endsWith("-A"));
    }

    @Test
    void generatesBusinessSceneNumberWithRequestOverrides() {
        IdGenerator g = generator();
        String businessId = g.generateBusinessId(IdGenerationRequest.builder()
                .sceneCode("invoice")
                .prefix("INV")
                .separator("_")
                .datePattern("yyyyMM")
                .sequenceWidth(12)
                .businessTime(LocalDateTime.of(2026, 9, 7, 12, 30, 0))
                .build());
        assertTrue(businessId.startsWith("INV_invoice_202609_"));
        assertTrue(businessId.split("_").length >= 4);
    }

    @Test
    void concurrentGenerationIsUnique() throws Exception {
        IdGenerator g = generator();
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, 2000).mapToObj(i -> pool.submit(() -> ids.add(g.generate()))).toList();
            for (var future : futures) assertTrue(future.get());
        }
        assertEquals(2000, ids.size());
    }

    @Test
    void rejectsUnsupportedConfiguration() {
        IdProperties p = new IdProperties();
        p.setMode("uuid");
        assertThrows(IllegalArgumentException.class, () -> new CosIdGenerator(p));
    }

    @Test
    void rejectsInvalidSceneTemplate() {
        IdProperties p = new IdProperties();
        p.setNodeId(1);
        IdProperties.SceneTemplate template = new IdProperties.SceneTemplate();
        template.setDatePattern("bad-pattern-@@");
        p.setScenes(Map.of("order", template));
        assertThrows(IllegalArgumentException.class, () -> new CosIdGenerator(p));
    }

    @Test
    void autoConfigurationCanBeDisabledAndOverridden() {
        contextRunner.withPropertyValues("app.generator.enabled=false").run(context -> assertFalse(context.containsBean("idGenerator")));
        contextRunner.withBean(IdGenerator.class, () -> new IdGenerator() {
            public long generate() {
                return 42L;
            }

            public String generateBusinessId(IdGenerationRequest request) {
                return "custom-" + request.getSceneCode();
            }

            public java.util.List<Long> generateBatch(int size) {
                return java.util.List.of(42L);
            }
        }).run(context -> assertEquals(42L, context.getBean(IdGenerator.class).generate()));
    }
}
