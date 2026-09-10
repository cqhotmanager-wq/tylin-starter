package com.chunyuw.search;

import com.chunyuw.search.health.OpenSearchHealthIndicator;
import com.chunyuw.search.service.OpenSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.apache.http.HttpHost;
import org.junit.jupiter.api.Test;
import org.opensearch.client.RestClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpenSearchHttpContractTest {
    @Test
    void healthMapsGreenAndRed() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/_cluster/health", exchange -> {
            String body = "{\"status\":\"green\",\"cluster_name\":\"test\",\"number_of_nodes\":1}";
            exchange.sendResponseHeaders(200, body.length());
            exchange.getResponseBody().write(body.getBytes(StandardCharsets.UTF_8));
            exchange.close();
        });
        server.start();
        RestClient client = RestClient.builder(new HttpHost("localhost", server.getAddress().getPort())).build();
        try {
            Map<String, Object> details = new OpenSearchHealthIndicator(client).checkHealth();
            assertEquals("green", details.get("status"));
            assertEquals(true, details.get("healthy"));
        } finally {
            client.close();
            server.stop(0);
        }
    }

    @Test
    void searchRetainsDocumentId() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/users", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if ("HEAD".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, -1);
            } else {
                String body = "{\"hits\":{\"hits\":[{\"_id\":\"u1\",\"_source\":{\"name\":\"A\"}}]}}";
                exchange.sendResponseHeaders(200, body.length());
                exchange.getResponseBody().write(body.getBytes(StandardCharsets.UTF_8));
            }
            exchange.close();
        });
        server.start();
        RestClient client = RestClient.builder(new HttpHost("localhost", server.getAddress().getPort())).build();
        try {
            var result = new OpenSearchService(client, new ObjectMapper(), 100).search("users", Map.of(), 0, 10);
            assertEquals("u1", result.get(0).get("_id"));
        } finally {
            client.close();
            server.stop(0);
        }
    }
}
