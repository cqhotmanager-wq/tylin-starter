package com.chunyuw.timeseries.influxdb;

import com.chunyuw.timeseries.client.TimeseriesClient;
import com.chunyuw.timeseries.config.TimeseriesProperties;
import com.chunyuw.timeseries.exception.TimeseriesException;
import com.chunyuw.timeseries.model.TimeseriesBatchWriteResult;
import com.chunyuw.timeseries.model.TimeseriesPoint;
import com.chunyuw.timeseries.model.TimeseriesQuery;
import com.chunyuw.timeseries.model.TimeseriesWriteResult;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.QueryApi;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * InfluxDB 时序客户端。
 * <p>
 * 该实现只负责把统一的时序模型适配到 InfluxDB 客户端，不向业务层暴露底层 API。
 *
 * @author reagan
 */
public class InfluxdbTimeseriesClient implements TimeseriesClient {

    private static final String BACKEND = "influxdb";

    private final InfluxDBClient client;
    private final WriteApiBlocking writeApiBlocking;
    private final QueryApi queryApi;
    private final TimeseriesProperties.Influxdb properties;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    /**
     * 创建 InfluxDB 时序客户端。
     *
     * @param client InfluxDB 客户端
     * @param properties InfluxDB 配置
     */
    public InfluxdbTimeseriesClient(InfluxDBClient client, TimeseriesProperties.Influxdb properties) {
        this.client = client;
        this.writeApiBlocking = client.getWriteApiBlocking();
        this.queryApi = client.getQueryApi();
        this.properties = properties;
    }

    @Override
    public String backend() {
        return BACKEND;
    }

    @Override
    public TimeseriesWriteResult write(TimeseriesPoint point) {
        ensureOpen();
        try {
            writeApiBlocking.writePoint(toPoint(point));
            return new TimeseriesWriteResult(backend(), point.metric(), point.timestamp(), true);
        } catch (RuntimeException ex) {
            throw TimeseriesException.operationFailed("InfluxDB 单条写入失败", ex);
        }
    }

    @Override
    public TimeseriesBatchWriteResult writeBatch(Collection<TimeseriesPoint> points) {
        ensureOpen();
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
        try {
            List<FluxTable> tables = queryApi.query(buildFluxQuery(query), properties.getOrg());
            return mergeRecords(tables);
        } catch (RuntimeException ex) {
            throw TimeseriesException.operationFailed("InfluxDB 查询失败", ex);
        }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            try {
                client.close();
            } catch (RuntimeException ex) {
                throw TimeseriesException.operationFailed("关闭 InfluxDB 客户端失败", ex);
            }
        }
    }

    private void ensureOpen() {
        if (closed.get()) {
            throw new TimeseriesException("InfluxDB 客户端已经关闭");
        }
    }

    private Point toPoint(TimeseriesPoint point) {
        if (point.fields().isEmpty()) {
            throw TimeseriesException.operationFailed("InfluxDB 点至少需要一个字段", null);
        }
        Point influxPoint = Point.measurement(point.metric())
                .addTags(point.tags())
                .addFields(point.fields())
                .time(point.timestamp(), WritePrecision.NS);
        return influxPoint;
    }

    private String buildFluxQuery(TimeseriesQuery query) {
        StringBuilder flux = new StringBuilder();
        flux.append("from(bucket: \"").append(escapeFluxString(properties.getBucket())).append("\")")
                .append(" |> range(start: time(v: \"").append(query.startTime()).append("\"), stop: time(v: \"")
                .append(query.endTime().plusNanos(1)).append("\"))");
        if (StringUtils.hasText(query.metric())) {
            flux.append(" |> filter(fn: (r) => r[\"_measurement\"] == \"")
                    .append(escapeFluxString(query.metric()))
                    .append("\")");
        }
        flux.append(" |> sort(columns: [\"_time\"])");
        if (query.limit() > 0) {
            flux.append(" |> limit(n: ").append(query.limit()).append(")");
        }
        return flux.toString();
    }

    private List<TimeseriesPoint> mergeRecords(List<FluxTable> tables) {
        Map<String, PointAccumulator> accumulators = new LinkedHashMap<>();
        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                Instant timestamp = record.getTime();
                String metric = record.getMeasurement();
                if (timestamp == null || !StringUtils.hasText(metric)) {
                    continue;
                }
                TreeMap<String, String> tags = extractTags(record);
                String key = metric + "|" + timestamp + "|" + tags;
                PointAccumulator accumulator = accumulators.computeIfAbsent(key,
                        ignored -> new PointAccumulator(metric, timestamp, tags));
                String field = record.getField();
                if (StringUtils.hasText(field) && record.getValue() != null) {
                    accumulator.fields().put(field, record.getValue());
                }
            }
        }
        List<TimeseriesPoint> points = new ArrayList<>(accumulators.size());
        for (PointAccumulator accumulator : accumulators.values()) {
            points.add(new TimeseriesPoint(accumulator.metric(), accumulator.timestamp(),
                    accumulator.tags(), accumulator.fields()));
        }
        return points;
    }

    private TreeMap<String, String> extractTags(FluxRecord record) {
        TreeMap<String, String> tags = new TreeMap<>();
        for (Map.Entry<String, Object> entry : record.getValues().entrySet()) {
            String key = entry.getKey();
            if (!StringUtils.hasText(key) || key.startsWith("_") || "result".equals(key) || "table".equals(key)) {
                continue;
            }
            Object value = entry.getValue();
            if (value != null) {
                tags.put(key, Objects.toString(value, ""));
            }
        }
        return tags;
    }

    private String escapeFluxString(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private record PointAccumulator(String metric, Instant timestamp, TreeMap<String, String> tags,
                                    Map<String, Object> fields) {

        private PointAccumulator(String metric, Instant timestamp, TreeMap<String, String> tags) {
            this(metric, timestamp, tags, new LinkedHashMap<>());
        }
    }
}
