# Chunyuw Timeseries Starter

`chunyuw-timeseries-starter` 提供统一的时序数据库抽象接口。业务方只需要注入 `TimeseriesClient`，即可完成写入、批量写入、查询和资源释放，不需要直接依赖 TDengine 或 InfluxDB 的具体客户端。

当前默认后端是 TDengine；显式配置 `app.timeseries.backend=influxdb` 时切换到 InfluxDB。后端选择由 starter 自动完成，业务代码调用方式保持一致。

## Maven 坐标

```xml
<dependency>
    <groupId>com.chunyuw.timeseries</groupId>
    <artifactId>chunyuw-timeseries-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 配置项

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `app.timeseries.enabled` | `true` | 是否启用时序数据库 starter |
| `app.timeseries.backend` | `tdengine` | 当前后端，支持 `tdengine`、`influxdb` |
| `app.timeseries.tdengine.jdbc-url` | 无 | TDengine JDBC 地址 |
| `app.timeseries.tdengine.username` | 无 | TDengine 用户名 |
| `app.timeseries.tdengine.password` | 无 | TDengine 密码 |
| `app.timeseries.tdengine.driver-class-name` | `com.taosdata.jdbc.ws.WebSocketDriver` | TDengine JDBC 驱动 |
| `app.timeseries.tdengine.table-name` | `timeseries_points` | TDengine 存储表名 |
| `app.timeseries.tdengine.maximum-pool-size` | `5` | TDengine HikariCP 最大连接数 |
| `app.timeseries.tdengine.connection-timeout-millis` | `30000` | TDengine 连接超时时间 |
| `app.timeseries.tdengine.validation-timeout-millis` | `5000` | TDengine 校验超时时间 |
| `app.timeseries.influxdb.url` | `http://localhost:8086` | InfluxDB HTTP 地址 |
| `app.timeseries.influxdb.token` | 无 | InfluxDB 访问令牌 |
| `app.timeseries.influxdb.org` | 无 | InfluxDB 组织 |
| `app.timeseries.influxdb.bucket` | 无 | InfluxDB bucket |
| `app.timeseries.influxdb.measurement` | `timeseries_points` | InfluxDB 默认测点名称 |
| `app.timeseries.influxdb.connect-timeout-millis` | `10000` | InfluxDB 连接超时时间 |
| `app.timeseries.influxdb.read-timeout-millis` | `30000` | InfluxDB 读取超时时间 |
| `app.timeseries.influxdb.write-timeout-millis` | `30000` | InfluxDB 写入超时时间 |

## TDengine 配置示例

```yaml
app:
  timeseries:
    enabled: true
    backend: tdengine
    tdengine:
      jdbc-url: jdbc:TAOS-WS://localhost:6041/demo
      username: ${TDENGINE_USERNAME}
      password: ${TDENGINE_PASSWORD}
      driver-class-name: com.taosdata.jdbc.ws.WebSocketDriver
      table-name: timeseries_points
      maximum-pool-size: 5
      connection-timeout-millis: 30000
      validation-timeout-millis: 5000
```

## InfluxDB 配置示例

```yaml
app:
  timeseries:
    enabled: true
    backend: influxdb
    influxdb:
      url: http://localhost:8086
      token: ${INFLUXDB_TOKEN}
      org: ${INFLUXDB_ORG}
      bucket: ${INFLUXDB_BUCKET}
      measurement: timeseries_points
      connect-timeout-millis: 10000
      read-timeout-millis: 30000
      write-timeout-millis: 30000
```

## 主要接口

- `com.chunyuw.timeseries.client.TimeseriesClient`：统一时序访问接口。
- `com.chunyuw.timeseries.client.TimeseriesBackendFactory`：后端工厂扩展点。
- `com.chunyuw.timeseries.model.TimeseriesPoint`：时序点。
- `com.chunyuw.timeseries.model.TimeseriesQuery`：时序查询条件。
- `com.chunyuw.timeseries.model.TimeseriesWriteResult`：单条写入结果。
- `com.chunyuw.timeseries.model.TimeseriesBatchWriteResult`：批量写入结果。

## 使用示例

```java
package com.example.demo;

import com.chunyuw.timeseries.client.TimeseriesClient;
import com.chunyuw.timeseries.model.TimeseriesPoint;
import com.chunyuw.timeseries.model.TimeseriesQuery;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class MetricsService {

    private final TimeseriesClient timeseriesClient;

    public MetricsService(TimeseriesClient timeseriesClient) {
        this.timeseriesClient = timeseriesClient;
    }

    public void writeCpuUsage() {
        timeseriesClient.write(new TimeseriesPoint(
                "cpu",
                Instant.now(),
                Map.of("host", "node-1"),
                Map.of("usage", 0.91)));
    }

    public void queryCpuUsage() {
        timeseriesClient.query(new TimeseriesQuery(
                "cpu",
                Instant.now().minusSeconds(3600),
                Instant.now(),
                100));
    }
}
```

## 扩展约定

- 调用方只依赖 `TimeseriesClient`，不要直接依赖 TDengine 或 InfluxDB 类型。
- TDengine 是默认后端；InfluxDB 通过 `app.timeseries.backend=influxdb` 显式启用。
- 新增其他时序库时，实现 `TimeseriesBackendFactory` 并保持统一模型不变。
- 日志和异常不得泄露完整连接串、密码或令牌。
