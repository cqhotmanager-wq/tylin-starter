package com.tylin.elastic.factory;

import com.tylin.elastic.config.ElasticsearchProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.util.StringUtils;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Elasticsearch 客户端工厂
 *
 * @author reagan
 */
@Slf4j
public class ElasticsearchClientFactory {

    private final ElasticsearchProperties properties;

    public ElasticsearchClientFactory(ElasticsearchProperties properties) {
        this.properties = properties;
    }

    /**
     * 创建 Elasticsearch 高级客户端
     *
     * @return RestHighLevelClient
     */
    public RestHighLevelClient createClient() {
        try {
            List<HttpHost> httpHosts = properties.getHosts().stream()
                    .map(this::parseHost)
                    .collect(Collectors.toList());

            RestClientBuilder builder = RestClient.builder(httpHosts.toArray(new HttpHost[0]));

            // 配置连接超时
            builder.setRequestConfigCallback(requestConfigBuilder -> {
                requestConfigBuilder.setConnectTimeout(properties.getConnectTimeout());
                requestConfigBuilder.setSocketTimeout(properties.getSocketTimeout());
                return requestConfigBuilder;
            });

            // 配置连接池
            builder.setHttpClientConfigCallback(httpClientBuilder -> {
                httpClientBuilder.setMaxConnTotal(properties.getMaxConnTotal());
                httpClientBuilder.setMaxConnPerRoute(properties.getMaxConnPerRoute());

                // 配置认证
                if (StringUtils.hasText(properties.getUsername()) && StringUtils.hasText(properties.getPassword())) {
                    CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
                    credentialsProvider.setCredentials(AuthScope.ANY,
                            new UsernamePasswordCredentials(properties.getUsername(), properties.getPassword()));
                    httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
                }

                // 配置 SSL
                if (properties.isSslEnabled()) {
                    try {
                        SSLContext sslContext = createSSLContext();
                        httpClientBuilder.setSSLContext(sslContext);
                    } catch (Exception e) {
                        log.error("配置 SSL 上下文失败", e);
                        throw new RuntimeException("配置 SSL 上下文失败", e);
                    }
                }

                return httpClientBuilder;
            });

            // 配置请求和响应日志
            if (properties.isRequestLoggingEnabled() || properties.isResponseLoggingEnabled()) {
                builder.setHttpClientConfigCallback(httpClientBuilder -> {
                    if (properties.isRequestLoggingEnabled()) {
                        httpClientBuilder.addInterceptorFirst(new RequestLoggingInterceptor());
                    }
                    if (properties.isResponseLoggingEnabled()) {
                        httpClientBuilder.addInterceptorLast(new ResponseLoggingInterceptor());
                    }
                    return httpClientBuilder;
                });
            }

            return new RestHighLevelClient(builder);
        } catch (Exception e) {
            log.error("创建 Elasticsearch 客户端失败", e);
            throw new RuntimeException("创建 Elasticsearch 客户端失败", e);
        }
    }

    /**
     * 解析主机地址
     *
     * @param host 主机地址，格式：host:port 或 https://host:port
     * @return HttpHost
     */
    private HttpHost parseHost(String host) {
        if (host.startsWith("http://")) {
            host = host.substring(7);
        } else if (host.startsWith("https://")) {
            host = host.substring(8);
        }

        String[] parts = host.split(":");
        String hostname = parts[0];
        int port = parts.length > 1 ? Integer.parseInt(parts[1]) : 9200;
        String scheme = properties.isSslEnabled() ? "https" : "http";

        return new HttpHost(hostname, port, scheme);
    }

    /**
     * 创建 SSL 上下文
     *
     * @return SSLContext
     * @throws Exception 异常
     */
    private SSLContext createSSLContext() throws Exception {
        SSLContext sslContext = SSLContext.getInstance("TLS");
        TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());

        if (StringUtils.hasText(properties.getSslCertificatePath())) {
            // 使用自定义证书
            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(null, null);

            try (FileInputStream fis = new FileInputStream(properties.getSslCertificatePath())) {
                CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
                Certificate certificate = certificateFactory.generateCertificate(fis);
                keyStore.setCertificateEntry("elasticsearch", certificate);
            }

            trustManagerFactory.init(keyStore);
        } else {
            // 使用默认信任管理器
            trustManagerFactory.init((KeyStore) null);
        }

        sslContext.init(null, trustManagerFactory.getTrustManagers(), null);
        return sslContext;
    }

    /**
     * 请求日志拦截器
     */
    private static class RequestLoggingInterceptor implements org.apache.http.HttpRequestInterceptor {
        @Override
        public void process(org.apache.http.HttpRequest request, org.apache.http.protocol.HttpContext context) {
            log.debug("Elasticsearch 请求: {} {}", request.getRequestLine().getMethod(), request.getRequestLine().getUri());
        }
    }

    /**
     * 响应日志拦截器
     */
    private static class ResponseLoggingInterceptor implements org.apache.http.HttpResponseInterceptor {
        @Override
        public void process(org.apache.http.HttpResponse response, org.apache.http.protocol.HttpContext context) {
            log.debug("Elasticsearch 响应: {} {}", response.getStatusLine().getStatusCode(), response.getStatusLine().getReasonPhrase());
        }
    }
}
