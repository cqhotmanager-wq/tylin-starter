package com.tylin.elastic.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.elastic.factory.ElasticsearchClientFactory;
import com.tylin.elastic.health.ElasticsearchHealthIndicator;
import com.tylin.elastic.service.ElasticsearchService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch 自动配置类
 *
 * @author tylin
 */
@Slf4j
@Configuration
@ConditionalOnClass(RestHighLevelClient.class)
@ConditionalOnProperty(prefix = "tylin.elasticsearch", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(ElasticsearchProperties.class)
public class ElasticsearchAutoConfiguration {

    private final ElasticsearchProperties properties;

    public ElasticsearchAutoConfiguration(ElasticsearchProperties properties) {
        this.properties = properties;
    }

    /**
     * 配置 Elasticsearch 客户端工厂
     *
     * @return ElasticsearchClientFactory
     */
    @Bean
    @ConditionalOnMissingBean
    public ElasticsearchClientFactory elasticsearchClientFactory() {
        return new ElasticsearchClientFactory(properties);
    }

    /**
     * 配置 Elasticsearch 高级客户端
     *
     * @param factory 客户端工厂
     * @return RestHighLevelClient
     */
    @Bean
    @ConditionalOnMissingBean
    public RestHighLevelClient restHighLevelClient(ElasticsearchClientFactory factory) {
        log.info("初始化 Elasticsearch 客户端，节点: {}", properties.getHosts());
        return factory.createClient();
    }

    /**
     * 配置 ObjectMapper
     *
     * @return ObjectMapper
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    /**
     * 配置 Elasticsearch 服务
     *
     * @param client       客户端
     * @param objectMapper 对象映射器
     * @return ElasticsearchService
     */
    @Bean
    @ConditionalOnMissingBean
    public ElasticsearchService elasticsearchService(RestHighLevelClient client, ObjectMapper objectMapper) {
        return new ElasticsearchService(client, objectMapper);
    }

    /**
     * 配置 Elasticsearch 健康检查
     *
     * @param client 客户端
     * @return ElasticsearchHealthIndicator
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "org.springframework.boot.actuator.health.HealthIndicator")
    public ElasticsearchHealthIndicator elasticsearchHealthIndicator(RestHighLevelClient client) {
        return new ElasticsearchHealthIndicator(client);
    }
}
