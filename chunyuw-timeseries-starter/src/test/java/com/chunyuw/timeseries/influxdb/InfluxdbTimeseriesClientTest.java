package com.chunyuw.timeseries.influxdb;

import com.chunyuw.timeseries.config.TimeseriesProperties;
import com.chunyuw.timeseries.model.TimeseriesPoint;
import com.chunyuw.timeseries.model.TimeseriesQuery;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.QueryApi;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * InfluxDB 客户端测试。
 *
 * @author reagan
 */
class InfluxdbTimeseriesClientTest {

    @Test
    void writeAndQueryUseInfluxApis() {
        InfluxDBClient client = mock(InfluxDBClient.class);
        WriteApiBlocking writeApi = mock(WriteApiBlocking.class);
        QueryApi queryApi = mock(QueryApi.class);
        when(client.getWriteApiBlocking()).thenReturn(writeApi);
        when(client.getQueryApi()).thenReturn(queryApi);

        doAnswer(invocation -> null).when(writeApi).writePoint(any(com.influxdb.client.write.Point.class));

        FluxRecord usageRecord = record(
                "cpu",
                Instant.parse("2026-09-07T10:00:00Z"),
                "usage",
                0.91,
                Map.of("host", "node-1"));
        FluxRecord tempRecord = record(
                "cpu",
                Instant.parse("2026-09-07T10:00:00Z"),
                "temp",
                42,
                Map.of("host", "node-1"));
        FluxTable table = mock(FluxTable.class);
        when(table.getRecords()).thenReturn(List.of(usageRecord, tempRecord));
        when(queryApi.query(anyString(), anyString())).thenReturn(List.of(table));

        TimeseriesProperties.Influxdb properties = influxdbProperties();
        InfluxdbTimeseriesClient timeseriesClient = new InfluxdbTimeseriesClient(client, properties);

        var writeResult = timeseriesClient.write(new TimeseriesPoint(
                "cpu",
                Instant.parse("2026-09-07T10:00:00Z"),
                Map.of("host", "node-1"),
                Map.of("usage", 0.91, "temp", 42)));
        assertTrue(writeResult.success());

        ArgumentCaptor<com.influxdb.client.write.Point> pointCaptor = ArgumentCaptor.forClass(com.influxdb.client.write.Point.class);
        verify(writeApi).writePoint(pointCaptor.capture());
        assertTrue(pointCaptor.getValue().toLineProtocol().startsWith("cpu"));

        List<TimeseriesPoint> queryResult = timeseriesClient.query(new TimeseriesQuery(
                "cpu",
                Instant.parse("2026-09-07T09:59:00Z"),
                Instant.parse("2026-09-07T10:01:00Z"),
                10));
        assertEquals(1, queryResult.size());
        assertEquals("cpu", queryResult.get(0).metric());
        assertEquals("node-1", queryResult.get(0).tags().get("host"));
        assertEquals(0.91, ((Number) queryResult.get(0).fields().get("usage")).doubleValue());
        assertEquals(42, ((Number) queryResult.get(0).fields().get("temp")).intValue());
    }

    @Test
    void batchWriteReportsFailedIndexes() {
        InfluxDBClient client = mock(InfluxDBClient.class);
        WriteApiBlocking writeApi = mock(WriteApiBlocking.class);
        QueryApi queryApi = mock(QueryApi.class);
        when(client.getWriteApiBlocking()).thenReturn(writeApi);
        when(client.getQueryApi()).thenReturn(queryApi);

        AtomicInteger counter = new AtomicInteger();
        doAnswer(invocation -> {
            if (counter.incrementAndGet() == 2) {
                throw new IllegalStateException("boom");
            }
            return null;
        }).when(writeApi).writePoint(any(com.influxdb.client.write.Point.class));

        InfluxdbTimeseriesClient timeseriesClient = new InfluxdbTimeseriesClient(client, influxdbProperties());
        var result = timeseriesClient.writeBatch(List.of(
                new TimeseriesPoint("cpu", Instant.parse("2026-09-07T10:00:00Z"), Map.of(), Map.of("usage", 0.1)),
                new TimeseriesPoint("cpu", Instant.parse("2026-09-07T10:01:00Z"), Map.of(), Map.of("usage", 0.2))));
        assertEquals(2, result.total());
        assertEquals(1, result.successCount());
        assertEquals(List.of(1), result.failedIndexes());
    }

    @Test
    void closeIsIdempotent() {
        AtomicBoolean closed = new AtomicBoolean();
        InfluxDBClient client = mock(InfluxDBClient.class);
        when(client.getWriteApiBlocking()).thenReturn(mock(WriteApiBlocking.class));
        when(client.getQueryApi()).thenReturn(mock(QueryApi.class));
        doAnswer(invocation -> {
            closed.set(true);
            return null;
        }).when(client).close();

        InfluxdbTimeseriesClient timeseriesClient = new InfluxdbTimeseriesClient(client, influxdbProperties());
        timeseriesClient.close();
        timeseriesClient.close();
        assertTrue(closed.get());
        verify(client, times(1)).close();
    }

    private static FluxRecord record(String metric, Instant time, String field, Object value, Map<String, String> tags) {
        FluxRecord record = mock(FluxRecord.class);
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("_measurement", metric);
        values.put("_time", time);
        values.put("_field", field);
        values.put("_value", value);
        values.putAll(tags);
        when(record.getMeasurement()).thenReturn(metric);
        when(record.getTime()).thenReturn(time);
        when(record.getField()).thenReturn(field);
        when(record.getValue()).thenReturn(value);
        when(record.getValues()).thenReturn(values);
        return record;
    }

    private static TimeseriesProperties.Influxdb influxdbProperties() {
        TimeseriesProperties.Influxdb influxdb = new TimeseriesProperties.Influxdb();
        influxdb.setUrl("http://localhost:8086");
        influxdb.setToken("test-token");
        influxdb.setOrg("test-org");
        influxdb.setBucket("test-bucket");
        influxdb.setMeasurement("timeseries_points");
        return influxdb;
    }
}
