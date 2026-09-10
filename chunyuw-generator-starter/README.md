# chunyuw-generator-starter

基于 CosId 的统一唯一 ID 生成 Starter，适用于 Spring Boot 4.0+ 和 JDK 25+。

除了基础数值 ID 外，本模块还支持按业务场景参数生成带语义的唯一主键编号，例如订单号、工单号和设备编号。

## Maven 坐标

```xml
<dependency>
    <groupId>com.chunyuw.generator</groupId>
    <artifactId>chunyuw-generator-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

模块依赖项目中的 `chunyuw-redis-starter`。使用号段模式时，应用必须配置可用的 Redis。

## API 使用

业务代码只需要注入 `com.chunyuw.generator.IdGenerator`，不需要引用 CosId 类型：

```java
import com.chunyuw.generator.IdGenerator;
import com.chunyuw.generator.model.IdGenerationRequest;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final IdGenerator idGenerator;

    public OrderService(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public long createOrder() {
        return idGenerator.generate();
    }

    public String createBusinessOrderNo() {
        return idGenerator.generateBusinessId(IdGenerationRequest.builder()
                .sceneCode("order")
                .suffix("A")
                .build());
    }
}
```

接口提供 `generate()`、`generateAsString()`、`generateBusinessId(request)` 和受上限约束的 `generateBatch(size)`。

## CosId 模式

通过 `app.generator.mode` 选择生成模式：

| 模式            | CosId 实现               | 说明                                  |
|-----------------|--------------------------|---------------------------------------|
| `snowflake`     | `MillisecondSnowflakeId` | 雪花模式，要求节点 ID 在集群内唯一    |
| `segment`       | `DefaultSegmentId`       | 号段模式，使用 Redis 原子递增分配号段 |
| `segment-chain` | `SegmentChainId`         | 号段链模式，使用 Redis 号段并支持预取 |

## 业务场景编号

通过 `app.generator.scenes.<scene-code>` 可以为不同业务场景配置默认模板。请求中传入的参数会覆盖配置中的默认值：

```yaml
app:
  generator:
    scenes:
      order:
        prefix: ORD
        date-pattern: yyyyMMdd
        sequence-width: 18
      ticket:
        prefix: TKT
        separator: "_"
        suffix: X
```

```java
import com.chunyuw.generator.IdGenerator;
import com.chunyuw.generator.model.IdGenerationRequest;
import java.time.LocalDateTime;

String orderNo = idGenerator.generateBusinessId(IdGenerationRequest.builder()
        .sceneCode("order")
        .businessTime(LocalDateTime.of(2026, 9, 7, 12, 30))
        .build());
```

生成结果会保留 CosId 底层唯一性，同时体现场景码、前缀、日期和后缀等格式信息。

## 配置

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      database: 0

app:
  generator:
    enabled: true
    mode: snowflake
    node-id: 1
    clock-backwards: exception
    max-batch-size: 100
    segment-step: 1000
```

`node-id` 范围为 0-1023，同一集群内不得重复；`segment-step` 必须大于 0；`max-batch-size` 范围为 1-1000。设置
`app.generator.enabled=false` 可关闭默认 Bean。

`app.generator.scenes.*` 下的模板用于业务场景编号，`sequence-width` 仅控制最小补零宽度，不会截断底层唯一值；`date-pattern`
按 Java 时间格式解析，非法格式会在启动阶段失败。

号段模式使用 Redis `INCR` 保证多实例分配的原子性。生产环境应使用高可用 Redis，并通过独立数据库或业务前缀隔离号段 Key。

应用注册自己的 `IdGenerator` Bean 后，自定义实现优先，不会重复创建 CosId 默认实现。

本模块与 `chunyuw-common-starter` 中的 `SnowflakeIdUtils` 完全独立，不提供兼容、委托或复用关系。
