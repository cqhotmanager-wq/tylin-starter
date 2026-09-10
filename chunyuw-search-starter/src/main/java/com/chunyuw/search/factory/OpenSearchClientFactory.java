package com.chunyuw.search.factory;

import com.chunyuw.search.config.OpenSearchProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.HttpResponseInterceptor;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.opensearch.client.RestClient;
import org.opensearch.client.RestClientBuilder;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.transport.rest_client.RestClientTransport;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

@Slf4j
public class OpenSearchClientFactory {
    private final OpenSearchProperties properties;

    public OpenSearchClientFactory(OpenSearchProperties properties) {
        this.properties = properties;
    }

    private static boolean hostsContainHttps(HttpHost[] hosts) {
        for (HttpHost host : hosts) {
            if ("https".equalsIgnoreCase(host.getSchemeName())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public OpenSearchClientResources createResources() {
        properties.validate();
        HttpHost[] hosts = properties.getHosts().stream().map(this::parseHost).toArray(HttpHost[]::new);
        RestClientBuilder builder = RestClient.builder(hosts);
        builder.setRequestConfigCallback(config -> config
                .setConnectTimeout(properties.getConnectTimeout())
                .setSocketTimeout(properties.getSocketTimeout()));
        builder.setHttpClientConfigCallback(client -> {
            client.setMaxConnTotal(properties.getMaxConnTotal());
            client.setMaxConnPerRoute(properties.getMaxConnPerRoute());
            if (hasText(properties.getUsername())) {
                BasicCredentialsProvider credentials = new BasicCredentialsProvider();
                credentials.setCredentials(AuthScope.ANY,
                        new UsernamePasswordCredentials(properties.getUsername(), properties.getPassword()));
                client.setDefaultCredentialsProvider(credentials);
            }
            if (properties.isSslEnabled() || hostsContainHttps(hosts)) {
                client.setSSLContext(createSslContext());
            }
            if (properties.isRequestLoggingEnabled()) {
                client.addInterceptorFirst(requestLogger());
            }
            if (properties.isResponseLoggingEnabled()) {
                client.addInterceptorLast(responseLogger());
            }
            return client;
        });
        return new OpenSearchClientResources(
                new RestClientTransport(builder.build(), new JacksonJsonpMapper()));
    }

    HttpHost parseHost(String value) {
        try {
            if (!hasText(value)) {
                throw new IllegalArgumentException("OpenSearch host must not be blank");
            }
            URI uri = URI.create(value.contains("://") ? value
                    : (properties.isSslEnabled() ? "https://" : "http://") + value);
            if (uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null
                    || (uri.getPath() != null && !uri.getPath().isBlank() && !"/".equals(uri.getPath()))) {
                throw new IllegalArgumentException("Invalid OpenSearch host: " + value);
            }
            String scheme = uri.getScheme().toLowerCase();
            if (!"http".equals(scheme) && !"https".equals(scheme)) {
                throw new IllegalArgumentException("OpenSearch host scheme must be http or https: " + value);
            }
            return new HttpHost(uri.getHost(), uri.getPort() > 0 ? uri.getPort() : 9200, scheme);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Invalid OpenSearch host: " + value, exception);
        }
    }

    private SSLContext createSslContext() {
        try {
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(
                    TrustManagerFactory.getDefaultAlgorithm());
            if (hasText(properties.getSslCertificatePath())) {
                KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
                keyStore.load(null, null);
                try (InputStream input = Files.newInputStream(Path.of(properties.getSslCertificatePath()))) {
                    Certificate certificate = CertificateFactory.getInstance("X.509").generateCertificate(input);
                    keyStore.setCertificateEntry("opensearch-ca", certificate);
                }
                trustManagerFactory.init(keyStore);
            } else {
                trustManagerFactory.init((KeyStore) null);
            }
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, trustManagerFactory.getTrustManagers(), null);
            return context;
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to configure OpenSearch TLS", exception);
        }
    }

    private HttpRequestInterceptor requestLogger() {
        return (request, context) -> log.debug("OpenSearch request: {} {}",
                request.getRequestLine().getMethod(), request.getRequestLine().getUri());
    }

    private HttpResponseInterceptor responseLogger() {
        return (response, context) -> log.debug("OpenSearch response: {} {}",
                response.getStatusLine().getStatusCode(), response.getStatusLine().getReasonPhrase());
    }
}
