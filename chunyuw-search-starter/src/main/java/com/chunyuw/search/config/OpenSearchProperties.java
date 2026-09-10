package com.chunyuw.search.config;

import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Data
@Validated
@ConfigurationProperties(prefix = "app.opensearch")
public class OpenSearchProperties {

    private boolean enabled = true;
    private List<String> hosts = new ArrayList<>();

    @Min(1)
    private int connectTimeout = 5000;

    @Min(1)
    private int socketTimeout = 60000;

    @Min(1)
    private int maxConnTotal = 100;

    @Min(1)
    private int maxConnPerRoute = 100;

    private String username;
    private String password;
    private boolean sslEnabled;
    private String sslCertificatePath;
    private boolean requestLoggingEnabled;
    private boolean responseLoggingEnabled;
    private int maxPageSize = 10000;

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public void validate() {
        if (hosts == null || hosts.isEmpty()) {
            throw new IllegalStateException("app.opensearch.hosts must contain at least one node");
        }
        if ((hasText(username) && !hasText(password)) || (!hasText(username) && hasText(password))) {
            throw new IllegalStateException("app.opensearch.username and app.opensearch.password must be configured together");
        }
        if (connectTimeout <= 0 || socketTimeout <= 0 || maxConnTotal <= 0 || maxConnPerRoute <= 0 || maxPageSize <= 0) {
            throw new IllegalStateException("OpenSearch timeout, connection pool and page size settings must be positive");
        }
    }
}
