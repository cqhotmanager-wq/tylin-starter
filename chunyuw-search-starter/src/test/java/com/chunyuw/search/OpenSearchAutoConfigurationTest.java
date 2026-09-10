package com.chunyuw.search;

import com.chunyuw.search.config.OpenSearchAutoConfiguration;
import com.chunyuw.search.config.OpenSearchSettings;
import com.chunyuw.search.service.OpenSearchService;
import org.junit.jupiter.api.Test;
import org.opensearch.client.RestClient;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.junit.jupiter.api.Assertions.*;

class OpenSearchAutoConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner().withUserConfiguration(OpenSearchAutoConfiguration.class);

    @Test
    void disabledCreatesNoService() {
        runner.withPropertyValues("app.opensearch.enabled=false").run(c -> assertFalse(c.containsBean("openSearchService")));
    }

    @Test
    void missingHostsFailsClearly() {
        runner.run(c -> assertNotNull(c.getStartupFailure()));
    }

    @Test
    void minimumConfigurationCreatesService() {
        runner.withPropertyValues("app.opensearch.hosts[0]=http://localhost:9200").run(c -> {
            assertNull(c.getStartupFailure());
            assertNotNull(c.getBean(OpenSearchService.class));
            assertNotNull(c.getBean(RestClient.class));
        });
    }

    @Test
    void legacyConfigurationDoesNotEnableClient() {
        runner.withPropertyValues("app.elasticsearch.hosts[0]=http://legacy:9200").run(c -> assertNotNull(c.getStartupFailure()));
    }

    @Test
    void currentConfigurationIgnoresLegacyValues() {
        runner.withPropertyValues("app.opensearch.hosts[0]=http://current:9200", "app.elasticsearch.hosts[0]=http://legacy:9200", "app.elasticsearch.username=legacy").run(c -> {
            assertNull(c.getStartupFailure());
            var p = c.getBean(OpenSearchSettings.class).properties();
            assertEquals("http://current:9200", p.getHosts().get(0));
            assertNull(p.getUsername());
        });
    }
}
