# Chunyuw OpenSearch Starter

面向 Spring Boot 4.0、Java 25 和 OpenSearch 2.19 的集成 Starter，公开包名为 `com.chunyuw.search`。

## 功能

- OpenSearch 多节点、基础认证、TLS、超时和连接池配置
- 索引与文档 CRUD、批量写入、分页搜索
- 布尔、term、terms、match、multi-match、range、wildcard、prefix、fuzzy、exists 查询构建
- 注解驱动仓库和 Actuator 健康检查

## 依赖

```xml
<dependency>
    <groupId>com.chunyuw.search</groupId>
    <artifactId>chunyuw-search-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 配置

```yaml
app:
  opensearch:
    hosts:
      - https://node-1.example.com:9200
      - https://node-2.example.com:9200
    username: admin
    password: ${OPENSEARCH_PASSWORD}
    ssl-enabled: true
    ssl-certificate-path: /etc/certs/opensearch-ca.pem
    connect-timeout: 5000
    socket-timeout: 60000
    max-conn-total: 100
    max-conn-per-route: 100
    max-page-size: 10000
```

用户名和密码必须成对配置。节点支持 `host:port`、`http://host:port` 和 `https://host:port`，日志不会输出密码或认证头。

## 实体与查询

```java
@OpenSearchDocument(indexName = "users")
public class User {
    @OpenSearchId
    private String id;
}

public class UserRepository extends OpenSearchRepository<User> {
    public UserRepository(OpenSearchService service, ObjectMapper mapper) {
        super(service, mapper, User.class);
    }
}

Map<String, Object> query = new OpenSearchQueryBuilder()
        .term("status", "active")
        .match("name", "张三")
        .range("age").between(18, 65)
        .build();
```

实体必须声明 `@OpenSearchDocument`，且必须恰有一个非空 `@OpenSearchId` 字段。分页要求 `from >= 0`、`size > 0`，且 `size` 不超过
`max-page-size`。

## 迁移

这是一次破坏性重命名。使用旧模块坐标、旧包名或旧配置前缀的应用必须分别迁移到 `com.chunyuw.search:chunyuw-search-starter`、
`com.chunyuw.search` 和 `app.opensearch`；starter 不再发布旧自有入口或配置回退。原生 Elasticsearch 客户端、请求/响应/查询类型也必须直接迁移到
OpenSearch API。

## 版本

- Spring Boot 4.0+
- Java 25
- OpenSearch 2.19 / OpenSearch Java Client 2.19.0
