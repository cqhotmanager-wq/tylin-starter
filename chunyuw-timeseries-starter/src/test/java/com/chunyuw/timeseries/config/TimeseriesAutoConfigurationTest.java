package com.chunyuw.timeseries.config;

import com.chunyuw.timeseries.client.TimeseriesClient;
import com.chunyuw.timeseries.model.TimeseriesPoint;
import com.chunyuw.timeseries.model.TimeseriesQuery;
import com.chunyuw.timeseries.model.TimeseriesWriteResult;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 时序自动配置测试。
 *
 * @author reagan
 */
class TimeseriesAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(TimeseriesAutoConfiguration.class);

    @Test
    void disabledCreatesNoClient() {
        runner.withPropertyValues("app.timeseries.enabled=false")
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    assertFalse(context.containsBean("timeseriesClient"));
                });
    }

    @Test
    void missingConfigurationFailsFast() {
        runner.run(context -> assertNotNull(context.getStartupFailure()));
    }

    @Test
    void defaultTdengineClientIsCreated() {
        runner.withPropertyValues(
                        "app.timeseries.backend=tdengine",
                        "app.timeseries.tdengine.jdbc-url=jdbc:TAOS-WS://localhost:6041/demo",
                        "app.timeseries.tdengine.username=root",
                        "app.timeseries.tdengine.password=taosdata"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    TimeseriesClient client = context.getBean(TimeseriesClient.class);
                    assertEquals("tdengine", client.backend());
                });
    }

    @Test
    void influxdbClientIsCreatedWhenSelected() {
        runner.withPropertyValues(
                        "app.timeseries.backend=influxdb",
                        "app.timeseries.influxdb.url=http://localhost:8086",
                        "app.timeseries.influxdb.token=test-token",
                        "app.timeseries.influxdb.org=test-org",
                        "app.timeseries.influxdb.bucket=test-bucket"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    TimeseriesClient client = context.getBean(TimeseriesClient.class);
                    assertEquals("influxdb", client.backend());
                });
    }

    @Test
    void customClientOverridesDefault() {
        runner.withBean(TimeseriesClient.class, StubTimeseriesClient::new)
                .withPropertyValues(
                        "app.timeseries.backend=tdengine",
                        "app.timeseries.tdengine.jdbc-url=jdbc:TAOS-WS://localhost:6041/demo",
                        "app.timeseries.tdengine.username=root",
                        "app.timeseries.tdengine.password=taosdata"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    assertEquals("stub", context.getBean(TimeseriesClient.class).backend());
                });
    }

    @Test
    void unsupportedBackendFails() {
        runner.withPropertyValues(
                        "app.timeseries.backend=unknown",
                        "app.timeseries.tdengine.jdbc-url=jdbc:TAOS-WS://localhost:6041/demo",
                        "app.timeseries.tdengine.username=root",
                        "app.timeseries.tdengine.password=taosdata"
                )
                .run(context -> assertNotNull(context.getStartupFailure()));
    }

    private static final class StubTimeseriesClient implements TimeseriesClient {

        @Override
        public String backend() {
            return "stub";
        }

        @Override
        public TimeseriesWriteResult write(TimeseriesPoint point) {
            return new TimeseriesWriteResult(backend(), point.metric(), point.timestamp(), true);
        }

        @Override
        public com.chunyuw.timeseries.model.TimeseriesBatchWriteResult writeBatch(java.util.Collection<TimeseriesPoint> points) {
            return new com.chunyuw.timeseries.model.TimeseriesBatchWriteResult(backend(), points.size(), points.size(), List.of());
        }

        @Override
        public List<TimeseriesPoint> query(TimeseriesQuery query) {
            return List.of();
        }

        @Override
        public void close() {
        }
    }
}
