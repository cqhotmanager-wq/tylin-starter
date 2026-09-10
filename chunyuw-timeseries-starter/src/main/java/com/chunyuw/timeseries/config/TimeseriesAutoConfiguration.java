package com.chunyuw.timeseries.config;

import com.chunyuw.timeseries.client.TimeseriesBackendFactory;
import com.chunyuw.timeseries.client.TimeseriesClient;
import com.chunyuw.timeseries.exception.TimeseriesException;
import com.chunyuw.timeseries.influxdb.InfluxdbTimeseriesBackendFactory;
import com.chunyuw.timeseries.tdengine.TdengineTimeseriesBackendFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.ObjectProvider;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 时序数据库自动配置。
 *
 * @author reagan
 */
@AutoConfiguration
@EnableConfigurationProperties(TimeseriesProperties.class)
@ConditionalOnProperty(prefix = "app.timeseries", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TimeseriesAutoConfiguration {

    /**
     * 默认 TDengine 后端配置。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnMissingBean(TimeseriesClient.class)
    @ConditionalOnClass(name = "com.taosdata.jdbc.ws.WebSocketDriver")
    static class DefaultTimeseriesConfiguration {

        /**
         * TDengine 后端工厂。
         *
         * @return 后端工厂
         */
        @Bean
        @ConditionalOnMissingBean(TimeseriesBackendFactory.class)
        public TimeseriesBackendFactory tdengineTimeseriesBackendFactory() {
            return new TdengineTimeseriesBackendFactory();
        }

        /**
         * InfluxDB 后端工厂。
         *
         * @return 后端工厂
         */
        @Bean
        @ConditionalOnMissingBean(name = "influxdbTimeseriesBackendFactory")
        public TimeseriesBackendFactory influxdbTimeseriesBackendFactory() {
            return new InfluxdbTimeseriesBackendFactory();
        }

        /**
         * 默认时序客户端。
         *
         * @param properties 时序配置
         * @param objectMapperProvider JSON 序列化器提供器
         * @param factories 后端工厂集合
         * @return 时序客户端
         */
        @Bean(destroyMethod = "close")
        public TimeseriesClient timeseriesClient(TimeseriesProperties properties,
                                                 ObjectProvider<ObjectMapper> objectMapperProvider,
                                                 List<TimeseriesBackendFactory> factories) {
            Map<String, TimeseriesBackendFactory> backendFactories = new LinkedHashMap<>();
            for (TimeseriesBackendFactory factory : factories) {
                backendFactories.put(factory.backend().toLowerCase(Locale.ROOT), factory);
            }
            String backend = properties.getBackend();
            TimeseriesBackendFactory factory = backendFactories.get(backend.toLowerCase(Locale.ROOT));
            if (factory == null) {
                throw TimeseriesException.unsupportedBackend(backend, factories);
            }
            ObjectMapper objectMapper = objectMapperProvider.getIfAvailable(ObjectMapper::new);
            return factory.create(properties, objectMapper);
        }
    }
}
