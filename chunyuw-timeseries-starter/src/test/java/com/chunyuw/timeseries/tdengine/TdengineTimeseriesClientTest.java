package com.chunyuw.timeseries.tdengine;

import com.chunyuw.timeseries.config.TimeseriesProperties;
import com.chunyuw.timeseries.model.TimeseriesPoint;
import com.chunyuw.timeseries.model.TimeseriesQuery;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * TDengine 客户端测试。
 *
 * @author reagan
 */
class TdengineTimeseriesClientTest {

    @Test
    void writeAndQueryUseJdbcTemplate() throws Exception {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        DataSource dataSource = new HikariDataSource();
        ObjectMapper objectMapper = new ObjectMapper();
        TimeseriesProperties.Tdengine properties = tdengineProperties();

        doAnswer(invocation -> null).when(jdbcTemplate).execute(anyString());
        when(jdbcTemplate.update(anyString(), any(Object[].class))).thenReturn(1);
        when(jdbcTemplate.query(anyString(), any(Object[].class), any(org.springframework.jdbc.core.RowMapper.class)))
                .thenAnswer(invocation -> {
                    var rowMapper = invocation.getArgument(2, org.springframework.jdbc.core.RowMapper.class);
                    var resultSet = mock(java.sql.ResultSet.class);
                    when(resultSet.getString("metric")).thenReturn("cpu");
                    when(resultSet.getTimestamp("ts")).thenReturn(Timestamp.from(Instant.parse("2026-09-07T10:00:00Z")));
                    when(resultSet.getString("tags_json")).thenReturn("{\"host\":\"node-1\"}");
                    when(resultSet.getString("fields_json")).thenReturn("{\"usage\":0.91}");
                    return List.of(rowMapper.mapRow(resultSet, 0));
                });

        var client = new TdengineTimeseriesClient(dataSource, objectMapper, properties) {
            @Override
            protected JdbcTemplate jdbcTemplate() {
                return jdbcTemplate;
            }
        };

        var writeResult = client.write(new TimeseriesPoint(
                "cpu",
                Instant.parse("2026-09-07T10:00:00Z"),
                Map.of("host", "node-1"),
                Map.of("usage", 0.91)));
        assertTrue(writeResult.success());

        var queryResult = client.query(new TimeseriesQuery(
                null,
                Instant.parse("2026-09-07T09:59:00Z"),
                Instant.parse("2026-09-07T10:01:00Z"),
                10));
        assertEquals(1, queryResult.size());
        assertEquals("cpu", queryResult.get(0).metric());
        assertEquals("node-1", queryResult.get(0).tags().get("host"));
    }

    @Test
    void batchWriteReportsFailedIndexes() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        DataSource dataSource = new HikariDataSource();
        ObjectMapper objectMapper = new ObjectMapper();
        TimeseriesProperties.Tdengine properties = tdengineProperties();
        AtomicInteger updateCount = new AtomicInteger();

        doAnswer(invocation -> null).when(jdbcTemplate).execute(anyString());
        when(jdbcTemplate.update(anyString(), any(Object[].class))).thenAnswer(invocation -> {
            if (updateCount.incrementAndGet() == 2) {
                throw new DataAccessResourceFailureException("boom");
            }
            return 1;
        });

        var client = new TdengineTimeseriesClient(dataSource, objectMapper, properties) {
            @Override
            protected JdbcTemplate jdbcTemplate() {
                return jdbcTemplate;
            }
        };

        var result = client.writeBatch(List.of(
                new TimeseriesPoint("cpu", Instant.parse("2026-09-07T10:00:00Z"), Map.of(), Map.of("usage", 0.1)),
                new TimeseriesPoint("cpu", Instant.parse("2026-09-07T10:01:00Z"), Map.of(), Map.of("usage", 0.2))));
        assertEquals(2, result.total());
        assertEquals(1, result.successCount());
        assertEquals(List.of(1), result.failedIndexes());
    }

    @Test
    void closeIsIdempotent() {
        AtomicBoolean closed = new AtomicBoolean();
        DataSource dataSource = new CloseableDataSource(closed);
        var client = new TdengineTimeseriesClient(dataSource, new ObjectMapper(), tdengineProperties());
        client.close();
        client.close();
        assertTrue(closed.get());
    }

    private static TimeseriesProperties.Tdengine tdengineProperties() {
        TimeseriesProperties.Tdengine tdengine = new TimeseriesProperties.Tdengine();
        tdengine.setJdbcUrl("jdbc:TAOS-WS://localhost:6041/demo");
        tdengine.setUsername("root");
        tdengine.setPassword("taosdata");
        tdengine.setDriverClassName("com.taosdata.jdbc.ws.WebSocketDriver");
        tdengine.setTableName("timeseries_points");
        return tdengine;
    }

    private static final class CloseableDataSource extends HikariDataSource {
        private final AtomicBoolean closed;

        private CloseableDataSource(AtomicBoolean closed) {
            this.closed = closed;
        }

        @Override
        public void close() {
            closed.set(true);
        }
    }
}
