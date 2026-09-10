package com.chunyuw.search.health;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.util.EntityUtils;
import org.opensearch.client.Request;
import org.opensearch.client.RestClient;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;

import java.util.HashMap;
import java.util.Map;

public class OpenSearchHealthIndicator implements HealthIndicator {
    private final RestClient client;
    private final ObjectMapper objectMapper;

    /**
     * 兼容直接构造健康检查器的旧调用方。
     */
    public OpenSearchHealthIndicator(RestClient client) {
        this(client, new ObjectMapper());
    }

    public OpenSearchHealthIndicator(RestClient client, ObjectMapper objectMapper) {
        this.client = client;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> checkHealth() {
        Map<String, Object> info = new HashMap<>();
        try {
            var response = client.performRequest(new Request("GET", "/_cluster/health"));
            Map<String, Object> payload = objectMapper.readValue(
                    EntityUtils.toString(response.getEntity()), new TypeReference<>() {
                    });
            String status = String.valueOf(payload.getOrDefault("status", "unknown"));
            info.put("status", status);
            info.put("clusterName", payload.get("cluster_name"));
            info.put("numberOfNodes", payload.get("number_of_nodes"));
            info.put("healthy", !"red".equalsIgnoreCase(status));
            return info;
        } catch (Exception e) {
            info.put("status", "ERROR");
            info.put("healthy", false);
            info.put("error", e.getClass().getSimpleName());
            return info;
        }
    }

    @Override
    public Health health() {
        Map<String, Object> details = checkHealth();
        return Boolean.TRUE.equals(details.get("healthy")) ? Health.up().withDetails(details).build() : Health.down().withDetails(details).build();
    }
}
