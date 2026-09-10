package com.chunyuw.timeseries.influxdb;

import com.chunyuw.timeseries.client.TimeseriesBackendFactory;
import com.chunyuw.timeseries.client.TimeseriesClient;
import com.chunyuw.timeseries.config.TimeseriesProperties;
import com.chunyuw.timeseries.exception.TimeseriesException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.InfluxDBClientOptions;
import org.springframework.util.StringUtils;

/**
 * InfluxDB 后端工厂。
 *
 * @author reagan
 */
public class InfluxdbTimeseriesBackendFactory implements TimeseriesBackendFactory {

    private static final String BACKEND = "influxdb";

    @Override
    public String backend() {
        return BACKEND;
    }

    @Override
    public TimeseriesClient create(TimeseriesProperties properties, ObjectMapper objectMapper) {
        TimeseriesProperties.Influxdb influxdb = properties.getInfluxdb();
        validate(influxdb);
        InfluxDBClientOptions options = InfluxDBClientOptions.builder()
                .url(buildUrl(influxdb))
                .authenticateToken(influxdb.getToken().toCharArray())
                .org(influxdb.getOrg())
                .bucket(influxdb.getBucket())
                .build();
        InfluxDBClient client = InfluxDBClientFactory.create(options);
        return new InfluxdbTimeseriesClient(client, influxdb);
    }

    private void validate(TimeseriesProperties.Influxdb influxdb) {
        if (influxdb == null) {
            throw TimeseriesException.initializationFailed("InfluxDB 配置不能为空", null);
        }
        if (!StringUtils.hasText(influxdb.getUrl())) {
            throw TimeseriesException.initializationFailed("InfluxDB URL 不能为空", null);
        }
        if (!StringUtils.hasText(influxdb.getToken())) {
            throw TimeseriesException.initializationFailed("InfluxDB token 不能为空", null);
        }
        if (!StringUtils.hasText(influxdb.getOrg())) {
            throw TimeseriesException.initializationFailed("InfluxDB org 不能为空", null);
        }
        if (!StringUtils.hasText(influxdb.getBucket())) {
            throw TimeseriesException.initializationFailed("InfluxDB bucket 不能为空", null);
        }
    }

    private String buildUrl(TimeseriesProperties.Influxdb influxdb) {
        String url = influxdb.getUrl();
        String separator = url.contains("?") ? "&" : "?";
        return url + separator
                + "connectTimeout=" + influxdb.getConnectTimeoutMillis()
                + "&readTimeout=" + influxdb.getReadTimeoutMillis()
                + "&writeTimeout=" + influxdb.getWriteTimeoutMillis();
    }
}
