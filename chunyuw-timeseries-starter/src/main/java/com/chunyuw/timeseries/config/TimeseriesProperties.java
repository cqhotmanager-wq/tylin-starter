package com.chunyuw.timeseries.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 时序数据库配置属性。
 *
 * @author reagan
 */
@Validated
@ConfigurationProperties(prefix = "app.timeseries")
public class TimeseriesProperties {

    private boolean enabled = true;

    @NotBlank
    private String backend = "tdengine";

    private final Tdengine tdengine = new Tdengine();

    private final Influxdb influxdb = new Influxdb();

    /**
     * 是否启用时序数据库 starter。
     *
     * @return 是否启用
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 设置是否启用时序数据库 starter。
     *
     * @param enabled 是否启用
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取后端标识。
     *
     * @return 后端标识
     */
    public String getBackend() {
        return backend;
    }

    /**
     * 设置后端标识。
     *
     * @param backend 后端标识
     */
    public void setBackend(String backend) {
        this.backend = backend;
    }

    /**
     * 获取 TDengine 配置。
     *
     * @return TDengine 配置
     */
    public Tdengine getTdengine() {
        return tdengine;
    }

    /**
     * 获取 InfluxDB 配置。
     *
     * @return InfluxDB 配置
     */
    public Influxdb getInfluxdb() {
        return influxdb;
    }

    /**
     * TDengine 配置。
     */
    public static class Tdengine {

        @NotBlank
        @Pattern(regexp = "(?i)^jdbc:taos(-ws)?://.+$", message = "jdbcUrl 必须是 TDengine JDBC 地址")
        private String jdbcUrl;

        @NotBlank
        private String username;

        @NotBlank
        private String password;

        @NotBlank
        private String driverClassName = "com.taosdata.jdbc.ws.WebSocketDriver";

        @NotBlank
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "tableName 只能包含字母、数字和下划线")
        private String tableName = "timeseries_points";

        @Min(1)
        private int maximumPoolSize = 5;

        @Min(1)
        private long connectionTimeoutMillis = 30_000L;

        @Min(1)
        private long validationTimeoutMillis = 5_000L;

        /**
         * 获取 JDBC URL。
         *
         * @return JDBC URL
         */
        public String getJdbcUrl() {
            return jdbcUrl;
        }

        /**
         * 设置 JDBC URL。
         *
         * @param jdbcUrl JDBC URL
         */
        public void setJdbcUrl(String jdbcUrl) {
            this.jdbcUrl = jdbcUrl;
        }

        /**
         * 获取用户名。
         *
         * @return 用户名
         */
        public String getUsername() {
            return username;
        }

        /**
         * 设置用户名。
         *
         * @param username 用户名
         */
        public void setUsername(String username) {
            this.username = username;
        }

        /**
         * 获取密码。
         *
         * @return 密码
         */
        public String getPassword() {
            return password;
        }

        /**
         * 设置密码。
         *
         * @param password 密码
         */
        public void setPassword(String password) {
            this.password = password;
        }

        /**
         * 获取驱动类名。
         *
         * @return 驱动类名
         */
        public String getDriverClassName() {
            return driverClassName;
        }

        /**
         * 设置驱动类名。
         *
         * @param driverClassName 驱动类名
         */
        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }

        /**
         * 获取表名。
         *
         * @return 表名
         */
        public String getTableName() {
            return tableName;
        }

        /**
         * 设置表名。
         *
         * @param tableName 表名
         */
        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        /**
         * 获取连接池最大连接数。
         *
         * @return 最大连接数
         */
        public int getMaximumPoolSize() {
            return maximumPoolSize;
        }

        /**
         * 设置连接池最大连接数。
         *
         * @param maximumPoolSize 最大连接数
         */
        public void setMaximumPoolSize(int maximumPoolSize) {
            this.maximumPoolSize = maximumPoolSize;
        }

        /**
         * 获取连接超时时间。
         *
         * @return 连接超时时间
         */
        public long getConnectionTimeoutMillis() {
            return connectionTimeoutMillis;
        }

        /**
         * 设置连接超时时间。
         *
         * @param connectionTimeoutMillis 连接超时时间
         */
        public void setConnectionTimeoutMillis(long connectionTimeoutMillis) {
            this.connectionTimeoutMillis = connectionTimeoutMillis;
        }

        /**
         * 获取校验超时时间。
         *
         * @return 校验超时时间
         */
        public long getValidationTimeoutMillis() {
            return validationTimeoutMillis;
        }

        /**
         * 设置校验超时时间。
         *
         * @param validationTimeoutMillis 校验超时时间
         */
        public void setValidationTimeoutMillis(long validationTimeoutMillis) {
            this.validationTimeoutMillis = validationTimeoutMillis;
        }
    }

    /**
     * InfluxDB 配置。
     */
    public static class Influxdb {

        @NotBlank
        @Pattern(regexp = "(?i)^https?://.+$", message = "url 必须是 InfluxDB HTTP 地址")
        private String url = "http://localhost:8086";

        @NotBlank
        private String token;

        @NotBlank
        private String org;

        @NotBlank
        private String bucket;

        private String measurement = "timeseries_points";

        @Min(1)
        private int connectTimeoutMillis = 10_000;

        @Min(1)
        private int readTimeoutMillis = 30_000;

        @Min(1)
        private int writeTimeoutMillis = 30_000;

        /**
         * 获取服务地址。
         *
         * @return 服务地址
         */
        public String getUrl() {
            return url;
        }

        /**
         * 设置服务地址。
         *
         * @param url 服务地址
         */
        public void setUrl(String url) {
            this.url = url;
        }

        /**
         * 获取认证令牌。
         *
         * @return 认证令牌
         */
        public String getToken() {
            return token;
        }

        /**
         * 设置认证令牌。
         *
         * @param token 认证令牌
         */
        public void setToken(String token) {
            this.token = token;
        }

        /**
         * 获取组织名称。
         *
         * @return 组织名称
         */
        public String getOrg() {
            return org;
        }

        /**
         * 设置组织名称。
         *
         * @param org 组织名称
         */
        public void setOrg(String org) {
            this.org = org;
        }

        /**
         * 获取存储桶名称。
         *
         * @return 存储桶名称
         */
        public String getBucket() {
            return bucket;
        }

        /**
         * 设置存储桶名称。
         *
         * @param bucket 存储桶名称
         */
        public void setBucket(String bucket) {
            this.bucket = bucket;
        }

        /**
         * 获取默认测点名称。
         *
         * @return 默认测点名称
         */
        public String getMeasurement() {
            return measurement;
        }

        /**
         * 设置默认测点名称。
         *
         * @param measurement 默认测点名称
         */
        public void setMeasurement(String measurement) {
            this.measurement = measurement;
        }

        /**
         * 获取连接超时时间。
         *
         * @return 连接超时时间
         */
        public int getConnectTimeoutMillis() {
            return connectTimeoutMillis;
        }

        /**
         * 设置连接超时时间。
         *
         * @param connectTimeoutMillis 连接超时时间
         */
        public void setConnectTimeoutMillis(int connectTimeoutMillis) {
            this.connectTimeoutMillis = connectTimeoutMillis;
        }

        /**
         * 获取读取超时时间。
         *
         * @return 读取超时时间
         */
        public int getReadTimeoutMillis() {
            return readTimeoutMillis;
        }

        /**
         * 设置读取超时时间。
         *
         * @param readTimeoutMillis 读取超时时间
         */
        public void setReadTimeoutMillis(int readTimeoutMillis) {
            this.readTimeoutMillis = readTimeoutMillis;
        }

        /**
         * 获取写入超时时间。
         *
         * @return 写入超时时间
         */
        public int getWriteTimeoutMillis() {
            return writeTimeoutMillis;
        }

        /**
         * 设置写入超时时间。
         *
         * @param writeTimeoutMillis 写入超时时间
         */
        public void setWriteTimeoutMillis(int writeTimeoutMillis) {
            this.writeTimeoutMillis = writeTimeoutMillis;
        }
    }
}
