# chunyuw Starter

`chunyuw Starter` 是一套基于 Spring Boot 4.0.0 的多模块 Starter 集合，按能力拆分为可独立引入的模块，并通过 Spring Boot
自动配置提供开箱即用的基础设施能力。

面向 LLM 和维护者的结构化项目知识库见 [`LLM-WIKI/`](LLM-WIKI/README.md)，其中包含架构、构建、配置和全部模块的源码导航。

面向代码生成和开发引导的可复用 Skills 见 [`chunyuw-skills/`](chunyuw-skills/README.md)。

## 项目状态

- Java 25（Maven 编译基线为 `--release 25`）
- Maven 3.6+
- Spring Boot 4.0.0（Spring Framework 7、Spring Security 7）
- 当前聚合 25 个 Starter 模块
- 版本：`1.0-SNAPSHOT`

## 快速开始

### 环境准备

```bash
java -version
mvn -version
```

### 构建项目

```bash
mvn -U clean verify
```

使用 JDK 25 编译试验：

```bash
mvn -Dmaven.compiler.release=25 clean verify
```

只构建某个模块及其测试：

```bash
mvn -pl chunyuw-search-starter test
```

### 引入模块

每个 Starter 都以独立 Maven 坐标发布。以 OpenSearch 搜索模块为例：

```xml

<dependency>
    <groupId>com.chunyuw.search</groupId>
    <artifactId>chunyuw-search-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

其他模块的坐标、配置和 API 示例请查看对应模块 README。引入 Starter 后，Spring Boot 会根据类路径和配置自动注册可用组件；各模块的专属配置以模块文档为准。

## 模块目录

| 模块                        | 能力说明                                                                      | 文档                                          |
|-----------------------------|-------------------------------------------------------------------------------|-----------------------------------------------|
| `chunyuw-common-starter`    | 通用工具、异常、JSON、Excel、文件、图片视频和数据脱敏                         | [README](chunyuw-common-starter/README.md)    |
| `chunyuw-data-starter`      | 单库 MySQL、默认 HikariCP、原生 MyBatis、Mapper 扫描注解、会话工厂和事务管理  | [README](chunyuw-data-starter/README.md)      |
| `chunyuw-security-starter`  | Spring Security、JWT 登录、刷新令牌和 JSON 安全响应                           | [README](chunyuw-security-starter/README.md)  |
| `chunyuw-jwt-starter`       | JWT 令牌生成、解析和验证                                                      | [README](chunyuw-jwt-starter/README.md)       |
| `chunyuw-redis-starter`     | Redis 访问、缓存工具、分布式锁和缓存保护                                      | [README](chunyuw-redis-starter/README.md)     |
| `chunyuw-search-starter`    | OpenSearch 客户端、查询构建、仓库和健康检查                                   | [README](chunyuw-search-starter/README.md)    |
| `chunyuw-timeseries-starter`| TDengine / InfluxDB 时序数据库抽象、后端切换和统一客户端                         | [README](chunyuw-timeseries-starter/README.md)|
| `chunyuw-oss-starter`       | 阿里云 OSS、腾讯云 COS 和 MinIO 对象存储                                      | [README](chunyuw-oss-starter/README.md)       |
| `chunyuw-doc-starter`       | Springdoc/Swagger API 文档自动配置                                            | [README](chunyuw-doc-starter/README.md)       |
| `chunyuw-http-starter`      | Apache HttpClient 请求封装、连接池、SSL 和文件传输                            | [README](chunyuw-http-starter/README.md)      |
| `chunyuw-request-starter`   | 请求指纹和防重复提交                                                          | [README](chunyuw-request-starter/README.md)   |
| `chunyuw-encrypt-starter`   | 请求与响应加密传输                                                            | [README](chunyuw-encrypt-starter/README.md)   |
| `chunyuw-scheduler-starter` | PowerJob 任务调度集成                                                         | [README](chunyuw-scheduler-starter/README.md) |
| `chunyuw-ws-starter`        | WebSocket 会话、群组、角色和主题广播                                          | [README](chunyuw-ws-starter/README.md)        |
| `chunyuw-sse-starter`       | Server-Sent Events 推送和订阅                                                 | [README](chunyuw-sse-starter/README.md)       |
| `chunyuw-workflow-starter`  | Flowable 流程部署、启动和任务管理                                             | [README](chunyuw-workflow-starter/README.md)  |
| `chunyuw-eventbus-starter`  | 统一业务事件入口，支持 Spring Boot 本地事件与 MQ 分布式事件自动转发           | [README](chunyuw-eventbus-starter/README.md)  |
| `chunyuw-mq-starter`        | Kafka 与 RocketMQ 通用 MQ 消息发布/接收                                       | [README](chunyuw-mq-starter/README.md)        |
| `chunyuw-mqtt-starter`      | 基于 HiveMQ MQTT Client 的 MQTT 5 消息接收                                    | [README](chunyuw-mqtt-starter/README.md)      |
| `chunyuw-executor-starter`  | Disruptor 异步任务执行和线程池管理                                            | [README](chunyuw-executor-starter/README.md)  |
| `chunyuw-log-starter`       | Log4j2 异步日志、滚动文件、动态级别和 MDC 链路追踪                            | [README](chunyuw-log-starter/README.md)       |
| `chunyuw-lock-starter`      | Redisson 可重入分布式锁、自动续期和注解 AOP                                   | [README](chunyuw-lock-starter/README.md)      |
| `chunyuw-generator-starter` | 基于 CosId 的唯一 ID 和业务场景主键生成，支持 Snowflake/Segment/SegmentChain，号段模式使用 Redis | [README](chunyuw-generator-starter/README.md) |
| `chunyuw-sso-client-starter` | SSO 用户令牌内省、撤销、刷新与 Bearer Token 资源服务器过滤器 | [README](chunyuw-sso-client-starter/README.md) |
| `chunyuw-sso-service-starter` | 微服务 client credentials 服务令牌获取、内省与 Redis 缓存 | [README](chunyuw-sso-service-starter/README.md) |

## 配置约定

模块配置通常使用 `app.<module>` 命名空间，具体配置项请以模块 README 和示例 YAML 为准。下面是一个不包含敏感值的通用结构：

```yaml
spring:
  application:
    name: your-application

app:
  security:
    jwt:
      secret: ${JWT_SECRET}
      expiration: 3600
  redis:
    enabled: true
  opensearch:
    hosts:
      - https://opensearch.example.com:9200
    username: ${OPENSEARCH_USERNAME}
    password: ${OPENSEARCH_PASSWORD}
  timeseries:
    backend: tdengine
    tdengine:
      jdbc-url: jdbc:TAOS-WS://localhost:6041/demo
      username: ${TDENGINE_USERNAME}
      password: ${TDENGINE_PASSWORD}
    influxdb:
      url: http://localhost:8086
      token: ${INFLUXDB_TOKEN}
      org: ${INFLUXDB_ORG}
      bucket: ${INFLUXDB_BUCKET}
  generator:
    enabled: true
    mode: snowflake
    node-id: 1
    scenes:
      order:
        prefix: ORD
        date-pattern: yyyyMMdd
        sequence-width: 18
```

OpenSearch 模块当前使用 `chunyuw-search-starter` 坐标、`com.chunyuw.search` 包名和 `app.opensearch`
配置前缀，详见 [chunyuw-search-starter/README.md](chunyuw-search-starter/README.md)。

## 项目结构

```text
chunyuw-starter/
├── chunyuw-common-starter/
├── chunyuw-data-starter/
├── chunyuw-security-starter/
├── chunyuw-jwt-starter/
├── chunyuw-redis-starter/
├── chunyuw-search-starter/
├── chunyuw-timeseries-starter/
├── chunyuw-oss-starter/
├── chunyuw-doc-starter/
├── chunyuw-http-starter/
├── chunyuw-request-starter/
├── chunyuw-encrypt-starter/
├── chunyuw-scheduler-starter/
├── chunyuw-ws-starter/
├── chunyuw-sse-starter/
├── chunyuw-workflow-starter/
├── chunyuw-eventbus-starter/
├── chunyuw-executor-starter/
├── chunyuw-log-starter/
├── chunyuw-lock-starter/
├── chunyuw-generator-starter/
├── pom.xml
└── README.md
```

## LLM 文档与 Skills

`LLM-WIKI/` 保存架构、模块 API 和代码片段；`chunyuw-skills/` 按 codegen、starter、security、redis、data、idgen 分类提供
`skill.json` 和 prompts。模块 API、配置或依赖变更时，请同步维护两处文档资产。

完整模块知识库入口：[`LLM-WIKI/README.md`](LLM-WIKI/README.md)。其中的模块表覆盖根 POM 的全部 25 个 Starter，架构说明见 [
`LLM-WIKI/architecture.md`](LLM-WIKI/architecture.md)，常用示例见 [`LLM-WIKI/code-snippets/`](LLM-WIKI/code-snippets/)。

## 文档维护约定

新增、删除或重命名 Starter 时，必须同时更新根 `pom.xml`、本 README、`LLM-WIKI/modules/` 模块文档、`LLM-WIKI/README.md` 模块表和相关
Skills prompt。API、配置前缀、Maven 坐标或外部依赖发生变化时，应在同一提交中更新对应文档与示例，并执行链接、JSON、编码和
`git diff --check` 校验。文档示例只能使用环境变量占位符，禁止提交真实密码、密钥或令牌。

## 开发与验证

提交文档或代码变更前，建议至少执行：

```bash
mvn clean verify
git diff --check
```

项目默认使用 JDK 25 编译。外部数据库、消息队列、Redis、OpenSearch、对象存储和工作流引擎的真实服务集成测试，需要在具备相应基础设施的环境中单独验证。

## 贡献

提交变更时请同步更新受影响模块的 README 和示例，保持 Maven 坐标、包名、配置前缀与源码一致；不要在文档、测试或提交内容中写入真实密码、令牌或其他敏感信息。

## 许可证

本项目采用 MIT License，具体以仓库中的许可证文件为准。
