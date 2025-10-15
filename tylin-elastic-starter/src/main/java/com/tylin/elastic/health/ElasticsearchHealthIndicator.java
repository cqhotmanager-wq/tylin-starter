package com.tylin.elastic.health;

import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.admin.cluster.health.ClusterHealthRequest;
import org.elasticsearch.action.admin.cluster.health.ClusterHealthResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.cluster.health.ClusterHealthStatus;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

import java.util.HashMap;
import java.util.Map;

/**
 * Elasticsearch 健康检查工具类
 * 注意：需要添加 spring-boot-starter-actuator 依赖才能使用 HealthIndicator
 *
 * @author reagan
 */
@Slf4j
@ConditionalOnClass(name = "org.springframework.boot.actuator.health.HealthIndicator")
public class ElasticsearchHealthIndicator {

    private final RestHighLevelClient client;

    public ElasticsearchHealthIndicator(RestHighLevelClient client) {
        this.client = client;
    }

    /**
     * 检查 Elasticsearch 集群健康状态
     *
     * @return 健康状态信息
     */
    public Map<String, Object> checkHealth() {
        Map<String, Object> healthInfo = new HashMap<>();
        try {
            ClusterHealthRequest request = new ClusterHealthRequest();
            ClusterHealthResponse response = client.cluster().health(request, RequestOptions.DEFAULT);
            
            ClusterHealthStatus status = response.getStatus();
            String clusterName = response.getClusterName();
            int numberOfNodes = response.getNumberOfNodes();
            int numberOfDataNodes = response.getNumberOfDataNodes();
            int activeShards = response.getActiveShards();
            int relocatingShards = response.getRelocatingShards();
            int initializingShards = response.getInitializingShards();
            int unassignedShards = response.getUnassignedShards();
            
            healthInfo.put("status", status.toString());
            healthInfo.put("clusterName", clusterName);
            healthInfo.put("numberOfNodes", numberOfNodes);
            healthInfo.put("numberOfDataNodes", numberOfDataNodes);
            healthInfo.put("activeShards", activeShards);
            healthInfo.put("relocatingShards", relocatingShards);
            healthInfo.put("initializingShards", initializingShards);
            healthInfo.put("unassignedShards", unassignedShards);
            healthInfo.put("healthy", status != ClusterHealthStatus.RED);
            
            if (status == ClusterHealthStatus.RED) {
                healthInfo.put("reason", "Cluster is in RED status");
            } else if (status == ClusterHealthStatus.YELLOW) {
                healthInfo.put("reason", "Cluster is in YELLOW status");
            } else {
                healthInfo.put("reason", "Cluster is healthy");
            }
            
        } catch (Exception e) {
            log.error("Elasticsearch 健康检查失败", e);
            healthInfo.put("status", "ERROR");
            healthInfo.put("healthy", false);
            healthInfo.put("error", e.getMessage());
        }
        
        return healthInfo;
    }
}
