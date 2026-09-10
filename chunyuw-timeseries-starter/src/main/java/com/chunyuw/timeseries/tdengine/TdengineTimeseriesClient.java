package com.chunyuw.timeseries.tdengine;

import com.chunyuw.timeseries.client.TimeseriesClient;
import com.chunyuw.timeseries.config.TimeseriesProperties;
import com.chunyuw.timeseries.exception.TimeseriesException;
import com.chunyuw.timeseries.model.TimeseriesBatchWriteResult;
import com.chunyuw.timeseries.model.TimeseriesPoint;
import com.chunyuw.timeseries.model.TimeseriesQuery;
import com.chunyuw.timeseries.model.TimeseriesWriteResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * TDengine 时序客户端。
 *
 * @author reagan
 */
public class TdengineTimeseriesClient implements TimeseriesClient {

    private static final String BACKEND = "tdengine";
    private static final TypeReference<Map<String, String>> TAG_MAP_TYPE = new TypeReference<>() {
    };
    private static final TypeReference<Map<String, Object>> FIELD_MAP_TYPE = new TypeReference<>() {
    };

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final TimeseriesProperties.Tdengine properties;
    private final AtomicBoolean schemaReady = new AtomicBoolean(false);
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final Object schemaLock = new Object();

    /**
     * 创建 TDengine 时序客户端。
     *
     * @param dataSource 数据源
     * @param objectMapper JSON 序列化器
     * @param properties TDengine 配置
     */
    public TdengineTimeseriesClient(DataSource dataSource, ObjectMapper objectMapper, TimeseriesProperties.Tdengine properties) {
        this.dataSource = dataSource;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Override
    public String backend() {
        return BACKEND;
    }

    @Override
    public TimeseriesWriteResult write(TimeseriesPoint point) {
        ensureOpen();
        ensureSchemaReady();
        try {
            int affected = jdbcTemplate().update(buildInsertSql(),
                    Timestamp.from(point.timestamp()),
                    point.metric(),
                    toJson(point.tags()),
                    toJson(point.fields()));
            return new TimeseriesWriteResult(backend(), point.metric(), point.timestamp(), affected > 0);
        } catch (DataAccessException ex) {
            throw TimeseriesException.operationFailed("TDengine 单条写入失败", ex);
        }
    }

    @Override
    public TimeseriesBatchWriteResult writeBatch(Collection<TimeseriesPoint> points) {
        ensureOpen();
        ensureSchemaReady();
        List<Integer> failedIndexes = new ArrayList<>();
        int index = 0;
        for (TimeseriesPoint point : points) {
            try {
                write(point);
            } catch (RuntimeException ex) {
                failedIndexes.add(index);
            }
            index++;
        }
        return new TimeseriesBatchWriteResult(backend(), index, index - failedIndexes.size(), failedIndexes);
    }

    @Override
    public List<TimeseriesPoint> query(TimeseriesQuery query) {
        ensureOpen();
        ensureSchemaReady();
        try {
            String sql = buildQuerySql(query.metric());
            List<Object> args = new ArrayList<>();
            args.add(Timestamp.from(query.startTime()));
            args.add(Timestamp.from(query.endTime()));
            if (StringUtils.hasText(query.metric())) {
                args.add(query.metric());
            }
            args.add(query.limit());
            return jdbcTemplate().query(sql, args.toArray(new Object[0]), (rs, rowNum) -> new TimeseriesPoint(
                            rs.getString("metric"),
                            rs.getTimestamp("ts").toInstant(),
                            readTags(rs.getString("tags_json")),
                            readFields(rs.getString("fields_json"))));
        } catch (DataAccessException ex) {
            throw TimeseriesException.operationFailed("TDengine 查询失败", ex);
        }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true) && dataSource instanceof AutoCloseable autoCloseable) {
            try {
                autoCloseable.close();
            } catch (Exception ex) {
                throw TimeseriesException.operationFailed("关闭 TDengine 数据源失败", ex);
            }
        }
    }

    private void ensureOpen() {
        if (closed.get()) {
            throw new TimeseriesException("TDengine 客户端已经关闭");
        }
    }

    private void ensureSchemaReady() {
        if (schemaReady.get()) {
            return;
        }
        synchronized (schemaLock) {
            if (schemaReady.get()) {
                return;
            }
            try {
                jdbcTemplate().execute(buildCreateTableSql());
                schemaReady.set(true);
            } catch (DataAccessException ex) {
                throw TimeseriesException.initializationFailed("初始化 TDengine 时序表失败", ex);
            }
        }
    }

    /**
     * 获取可覆写的 JDBC 模板，便于测试和未来扩展适配器复用。
     *
     * @return JDBC 模板
     */
    protected JdbcTemplate jdbcTemplate() {
        return jdbcTemplate;
    }

    private String buildCreateTableSql() {
        return "CREATE TABLE IF NOT EXISTS " + properties.getTableName() + " ("
                + "ts TIMESTAMP, "
                + "metric NCHAR(128), "
                + "tags_json NCHAR(4096), "
                + "fields_json NCHAR(8192)"
                + ")";
    }

    private String buildInsertSql() {
        return "INSERT INTO " + properties.getTableName() + " (ts, metric, tags_json, fields_json) VALUES (?, ?, ?, ?)";
    }

    private String buildQuerySql(String metric) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ts, metric, tags_json, fields_json FROM ")
                .append(properties.getTableName())
                .append(" WHERE ts >= ? AND ts <= ?");
        if (StringUtils.hasText(metric)) {
            sql.append(" AND metric = ?");
        }
        sql.append(" ORDER BY ts ASC LIMIT ?");
        return sql.toString();
    }

    private String toJson(Map<?, ?> value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw TimeseriesException.operationFailed("序列化时序数据失败", ex);
        }
    }

    private Map<String, String> readTags(String value) {
        if (!StringUtils.hasText(value)) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(value, TAG_MAP_TYPE);
        } catch (JsonProcessingException ex) {
            throw TimeseriesException.operationFailed("反序列化标签失败", ex);
        }
    }

    private Map<String, Object> readFields(String value) {
        if (!StringUtils.hasText(value)) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(value, FIELD_MAP_TYPE);
        } catch (JsonProcessingException ex) {
            throw TimeseriesException.operationFailed("反序列化字段失败", ex);
        }
    }
}
