package com.chunyuw.search.config;

import com.chunyuw.search.factory.OpenSearchClientFactory;
import com.chunyuw.search.factory.OpenSearchClientResources;
import com.chunyuw.search.health.OpenSearchHealthIndicator;
import com.chunyuw.search.service.OpenSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.opensearch.client.RestClient;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
@Conditional(OpenSearchEnabledCondition.class)
@ConditionalOnClass(RestClient.class)
@EnableConfigurationProperties(OpenSearchProperties.class)
public class OpenSearchAutoConfiguration {
    @Bean
    public OpenSearchSettings openSearchSettings(OpenSearchProperties properties) {
        properties.validate();
        return new OpenSearchSettings(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    @ConditionalOnMissingBean
    public OpenSearchService openSearchService(RestClient client, ObjectMapper objectMapper, OpenSearchSettings settings) {
        return new OpenSearchService(client, objectMapper, settings.properties().getMaxPageSize());
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "org.springframework.boot.health.contributor.HealthIndicator")
    public OpenSearchHealthIndicator openSearchHealthIndicator(RestClient client, ObjectMapper objectMapper) {
        return new OpenSearchHealthIndicator(client, objectMapper);
    }

    @Configuration
    @ConditionalOnMissingBean(RestClient.class)
    static class DefaultClientConfiguration {
        @Bean(destroyMethod = "close")
        OpenSearchClientResources openSearchClientResources(OpenSearchSettings settings) {
            return new OpenSearchClientFactory(settings.properties()).createResources();
        }

        @Bean
        RestClient openSearchRestClient(OpenSearchClientResources resources) {
            return resources.restClient();
        }

        @Bean
        OpenSearchClient openSearchClient(OpenSearchClientResources resources) {
            return resources.client();
        }
    }
}
