# chunyuw-log-starter

基于 Log4j2 的日志 Starter，默认启用控制台和 `logs/application.log` 按天滚动文件输出，并在 Web 请求中维护 `MDC` 的
`traceId`。

```xml
<dependency>
  <groupId>com.chunyuw.log</groupId><artifactId>chunyuw-log-starter</artifactId><version>1.0-SNAPSHOT</version>
</dependency>
```

可通过 `app.logging.enabled=false` 禁用，`app.logging.directory` 配置目录，`app.logging.trace-header` 配置链路请求头。运行期可注入
`LoggingLevelService` 调整 logger 级别。
