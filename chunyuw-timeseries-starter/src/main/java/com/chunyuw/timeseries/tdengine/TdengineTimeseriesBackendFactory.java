package com.chunyuw.timeseries.tdengine;

import com.chunyuw.timeseries.client.TimeseriesBackendFactory;
import com.chunyuw.timeseries.client.TimeseriesClient;
import com.chunyuw.timeseries.config.TimeseriesProperties;
import com.chunyuw.timeseries.exception.TimeseriesException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;

/**
 * TDengine 后端工厂。
 *
 * @author reagan
 */
public class TdengineTimeseriesBackendFactory implements TimeseriesBackendFactory {

    private static final String BACKEND = "tdengine";

    @Override
    public String backend() {
        return BACKEND;
    }

    @Override
    public TimeseriesClient create(TimeseriesProperties properties, ObjectMapper objectMapper) {
        TimeseriesProperties.Tdengine tdengine = properties.getTdengine();
        if (!StringUtils.hasText(tdengine.getJdbcUrl())) {
            throw TimeseriesException.initializationFailed("TDengine JDBC URL 不能为空", null);
        }
        HikariConfig config = new HikariConfig();
        config.setPoolName("chunyuw-timeseries-tdengine");
        config.setDriverClassName(tdengine.getDriverClassName());
        config.setJdbcUrl(tdengine.getJdbcUrl());
        config.setUsername(tdengine.getUsername());
        config.setPassword(tdengine.getPassword());
        config.setMaximumPoolSize(tdengine.getMaximumPoolSize());
        config.setConnectionTimeout(tdengine.getConnectionTimeoutMillis());
        config.setValidationTimeout(tdengine.getValidationTimeoutMillis());
        config.setAutoCommit(true);
        config.setInitializationFailTimeout(-1L);
        DataSource dataSource = new HikariDataSource(config);
        return new TdengineTimeseriesClient(dataSource, objectMapper, tdengine);
    }
}
