package com.chunyuw.timeseries.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 时序配置属性绑定测试。
 *
 * @author reagan
 */
class TimeseriesPropertiesBindingTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesConfiguration.class);

    @Test
    void bindsDefaultTdengineProperties() {
        runner.withPropertyValues(
                        "app.timeseries.tdengine.jdbc-url=jdbc:TAOS-WS://localhost:6041/demo",
                        "app.timeseries.tdengine.username=root",
                        "app.timeseries.tdengine.password=taosdata"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    TimeseriesProperties properties = context.getBean(TimeseriesProperties.class);
                    assertEquals("tdengine", properties.getBackend());
                    assertEquals("jdbc:TAOS-WS://localhost:6041/demo", properties.getTdengine().getJdbcUrl());
                });
    }

    @Test
    void bindsInfluxdbProperties() {
        runner.withPropertyValues(
                        "app.timeseries.backend=influxdb",
                        "app.timeseries.influxdb.url=http://localhost:8086",
                        "app.timeseries.influxdb.token=test-token",
                        "app.timeseries.influxdb.org=test-org",
                        "app.timeseries.influxdb.bucket=test-bucket"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    TimeseriesProperties properties = context.getBean(TimeseriesProperties.class);
                    assertEquals("influxdb", properties.getBackend());
                    assertEquals("http://localhost:8086", properties.getInfluxdb().getUrl());
                    assertEquals("test-token", properties.getInfluxdb().getToken());
                    assertEquals("test-org", properties.getInfluxdb().getOrg());
                    assertEquals("test-bucket", properties.getInfluxdb().getBucket());
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(TimeseriesProperties.class)
    static class PropertiesConfiguration {
    }
}
