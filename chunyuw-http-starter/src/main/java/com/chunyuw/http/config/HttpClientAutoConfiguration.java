package com.chunyuw.http.config;

import com.chunyuw.http.service.HttpClientUtil;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.ssl.TrustStrategy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLContext;

/**
 * HTTP客户端自动配置类
 *
 * <p>Spring Boot自动配置类，负责根据配置自动创建和配置HTTP客户端相关的Bean。
 * 该配置类提供了完整的HTTP客户端配置，包括连接池管理、超时设置、SSL配置等。</p>
 *
 * <p>主要功能特性：
 * <ul>
 *   <li>连接池管理：支持配置最大连接数和每个路由的最大连接数</li>
 *   <li>超时配置：支持连接超时、读取超时和连接请求超时</li>
 *   <li>SSL支持：支持SSL连接，可选择是否信任所有SSL证书</li>
 *   <li>条件化配置：只有在启用HTTP客户端功能时才会生效</li>
 * </ul></p>
 *
 * <p>配置属性前缀：{@code app.http}</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(HttpClientProperties.class)
public class HttpClientAutoConfiguration {

    /**
     * 创建HTTP客户端Bean
     *
     * <p>根据配置属性创建配置好的CloseableHttpClient实例。该客户端包含：
     * <ul>
     *   <li>连接池管理器：控制连接的数量和复用</li>
     *   <li>请求配置：设置各种超时参数</li>
     *   <li>SSL配置：根据trustAllSsl配置决定SSL验证策略</li>
     * </ul></p>
     *
     * <p>SSL配置说明：
     * <ul>
     *   <li>当trustAllSsl为true时：跳过SSL证书验证，适用于内网或测试环境</li>
     *   <li>当trustAllSsl为false时：使用默认的SSL验证策略</li>
     * </ul></p>
     *
     * <p>注意：在生产环境中，建议将trustAllSsl设置为false以确保安全性。</p>
     *
     * @param properties HTTP客户端配置属性
     * @return 配置好的HTTP客户端实例
     */
    @Bean
    @ConditionalOnMissingBean
    public CloseableHttpClient httpClient(HttpClientProperties properties) {
        // 创建连接池管理器
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(properties.getMaxTotal());
        connectionManager.setDefaultMaxPerRoute(properties.getMaxPerRoute());

        // 创建请求配置，设置各种超时参数
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(properties.getConnectTimeout())
                .setSocketTimeout(properties.getReadTimeout())
                .setConnectionRequestTimeout(properties.getConnectionRequestTimeout())
                .build();

        // 根据配置决定是否信任所有SSL证书
        if (properties.isTrustAllSsl()) {
            try {
                // 创建信任所有证书的策略
                TrustStrategy acceptingTrustStrategy = (cert, authType) -> true;
                // 构建SSL上下文
                SSLContext sslContext = SSLContextBuilder.create().loadTrustMaterial(null, acceptingTrustStrategy).build();
                // 创建SSL连接套接字工厂
                SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);

                // 返回配置了SSL的HTTP客户端
                return HttpClients.custom()
                        .setSSLSocketFactory(sslSocketFactory)
                        .setDefaultRequestConfig(requestConfig)
                        .setConnectionManager(connectionManager)
                        .build();
            } catch (Exception e) {
                // SSL配置失败时，回退到默认客户端（不包含SSL配置）
                return HttpClients.custom()
                        .setDefaultRequestConfig(requestConfig)
                        .setConnectionManager(connectionManager)
                        .build();
            }
        }

        // 返回标准的HTTP客户端（不包含SSL配置）
        return HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .setConnectionManager(connectionManager)
                .build();
    }

    /**
     * 创建HTTP客户端工具类Bean
     *
     * <p>创建HttpClientUtil实例，该工具类封装了HTTP客户端的常用操作，
     * 提供了便捷的HTTP请求方法。只有在Spring容器中不存在HttpClientUtil Bean时才会创建。</p>
     *
     * @param httpClient HTTP客户端实例
     * @return 配置好的HTTP客户端工具类实例
     */
    @Bean
    @ConditionalOnMissingBean
    public HttpClientUtil httpClientUtil(CloseableHttpClient httpClient) {
        return new HttpClientUtil(httpClient);
    }
}


