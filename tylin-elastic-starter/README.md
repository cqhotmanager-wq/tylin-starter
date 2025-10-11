# tylin-elastic-starter

一个基于 Spring Boot 的 Elasticsearch 7.17.21 集成 Starter，提供快速接入、封装常用操作、简化配置的功能。

## 特性

- 🚀 **快速接入**: 基于 Spring Boot 自动配置，零配置快速集成
- 🔧 **简化配置**: 提供丰富的配置选项，支持集群、认证、SSL 等
- 📦 **封装操作**: 封装常用的 CRUD 操作，提供便捷的 API
- 🏗️ **仓库模式**: 提供类似 JPA 的仓库模式，支持注解驱动
- 🔍 **搜索支持**: 内置搜索功能，支持复杂查询
- 📝 **日志支持**: 可选的请求/响应日志记录
- 🔒 **安全支持**: 支持用户名密码认证和 SSL 连接

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.tylin</groupId>
    <artifactId>tylin-elastic-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置 Elasticsearch

在 `application.yml` 中添加配置：

```yaml
tylin:
  elasticsearch:
    enabled: true
    hosts:
      - localhost:9200
    connect-timeout: 5000
    socket-timeout: 60000
    max-conn-total: 100
    max-conn-per-route: 100
```

### 3. 创建实体类

```java
import com.tylin.elastic.annotation.ElasticsearchDocument;
import com.tylin.elastic.annotation.ElasticsearchId;
import lombok.Data;

@Data
@ElasticsearchDocument(indexName = "user")
public class User {
    @ElasticsearchId
    private String id;
    private String name;
    private String email;
    private Integer age;
}
```

### 4. 创建仓库类

```java
import com.tylin.elastic.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository extends ElasticsearchRepository<User> {
    public UserRepository(ElasticsearchService elasticsearchService, ObjectMapper objectMapper) {
        super(elasticsearchService, objectMapper, User.class);
    }
}
```

### 5. 使用服务

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    public void saveUser(User user) {
        userRepository.save(user);
    }
    
    public User findUser(String id) {
        return userRepository.findById(id);
    }
}
```

## 配置说明

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `tylin.elasticsearch.enabled` | boolean | true | 是否启用 Elasticsearch |
| `tylin.elasticsearch.hosts` | List<String> | - | Elasticsearch 节点地址列表 |
| `tylin.elasticsearch.connect-timeout` | int | 5000 | 连接超时时间（毫秒） |
| `tylin.elasticsearch.socket-timeout` | int | 60000 | Socket 超时时间（毫秒） |
| `tylin.elasticsearch.max-conn-total` | int | 100 | 连接池最大连接数 |
| `tylin.elasticsearch.max-conn-per-route` | int | 100 | 每个路由的最大连接数 |
| `tylin.elasticsearch.username` | String | - | 用户名（可选） |
| `tylin.elasticsearch.password` | String | - | 密码（可选） |
| `tylin.elasticsearch.ssl-enabled` | boolean | false | 是否启用 SSL |
| `tylin.elasticsearch.ssl-certificate-path` | String | - | SSL 证书路径（可选） |
| `tylin.elasticsearch.request-logging-enabled` | boolean | false | 是否启用请求日志 |
| `tylin.elasticsearch.response-logging-enabled` | boolean | false | 是否启用响应日志 |

## 高级用法

### 健康检查

如果需要使用健康检查功能，需要添加 Spring Boot Actuator 依赖：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

然后可以通过以下方式检查 Elasticsearch 集群健康状态：

```java
@Autowired
private ElasticsearchHealthIndicator healthIndicator;

public void checkHealth() {
    Map<String, Object> healthInfo = healthIndicator.checkHealth();
    System.out.println("集群状态: " + healthInfo.get("status"));
    System.out.println("是否健康: " + healthInfo.get("healthy"));
}
```

### 直接使用 ElasticsearchService

```java
@Autowired
private ElasticsearchService elasticsearchService;

// 创建索引
elasticsearchService.createIndex("my_index", mapping);

// 添加文档
elasticsearchService.addDocument("my_index", "1", document);

// 搜索文档
QueryBuilder query = QueryBuilders.matchQuery("name", "张三");
List<Map<String, Object>> results = elasticsearchService.search("my_index", query);
```

### 使用查询构建器

```java
import com.tylin.elastic.util.ElasticsearchQueryBuilder;

// 构建复杂查询
ElasticsearchQueryBuilder queryBuilder = new ElasticsearchQueryBuilder();
queryBuilder.must(QueryBuilders.termQuery("status", "active"))
           .range("age").gte(18).lte(65)
           .should(QueryBuilders.matchQuery("name", "张三"));

List<User> users = userRepository.search(queryBuilder.build());
```

### 使用原生客户端

```java
@Autowired
private RestHighLevelClient client;

// 使用原生客户端进行复杂操作
SearchRequest searchRequest = new SearchRequest("my_index");
// ... 配置搜索请求
SearchResponse response = client.search(searchRequest, RequestOptions.DEFAULT);
```

## 注解说明

### @ElasticsearchDocument

用于标识实体类对应的 Elasticsearch 索引：

```java
@ElasticsearchDocument(
    indexName = "user",
    type = "_doc",
    createIndex = true,
    mapping = "{\"properties\":{\"name\":{\"type\":\"text\"}}}"
)
public class User {
    // ...
}
```

### @ElasticsearchId

用于标识实体类中的 ID 字段：

```java
public class User {
    @ElasticsearchId
    private String id;
    // ...
}
```

## 注意事项

1. 确保 Elasticsearch 7.17.21 版本兼容性
2. 生产环境建议配置认证和 SSL
3. 合理设置连接池参数以优化性能
4. 大量数据操作时建议使用批量接口
5. 定期监控 Elasticsearch 集群状态

## 版本兼容性

- Spring Boot: 2.7.2+
- Elasticsearch: 7.17.21
- Java: 8+

## 许可证

MIT License
