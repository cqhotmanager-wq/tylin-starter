# chunyuw-eventbus-starter

`chunyuw-eventbus-starter` 是业务事件入口。业务代码只需要注入 `EventBus` 并调用统一的 `publish(...)` 方法，底层会自动完成 Spring Boot 进程内事件发布，并在装配了 MQ 扩展时同步转发同一事件。

## Maven 依赖

```xml
<dependency>
    <groupId>com.chunyuw.eventbus</groupId>
    <artifactId>chunyuw-eventbus-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 统一发布

```java
@Service
class UserService {

    private final EventBus eventBus;

    UserService(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    void createUser() {
        eventBus.publish(new EventMessage<>("user.created", new UserCreated()));
    }
}
```

本地监听器仍然使用 `EventHandler` 接收 `EventMessage`：

```java
@Component
class UserCreatedHandler implements EventHandler<UserCreated> {

    @Override
    public String getSupportedType() {
        return "user.created";
    }

    @Override
    public void onEvent(EventMessage<UserCreated> event) {
        // 当前 JVM 进程内处理事件
    }
}
```

## 分布式事件

跨服务投递时，额外引入 MQ 消息组件：

```xml
<dependency>
    <groupId>com.chunyuw.mq</groupId>
    <artifactId>chunyuw-mq-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

```yaml
app:
  eventbus:
    enabled: true
  mq:
    enabled: true
    transport: kafka # kafka 或 rocketmq
    eventbus-topic: business.event.topic
```

业务侧仍然只调用 `eventBus.publish(...)`；如果 MQ 扩展可用，统一发布入口会把同一事件交给分布式通道。

`chunyuw-eventbus-starter` 不要求业务代码依赖 Kafka 或 RocketMQ 客户端。具体 broker 由 `chunyuw-mq-starter` 根据配置完成消息发送。

`DistributedEventPublisher` 仅作为 starter 内部扩展点使用，业务代码不需要也不应该直接依赖该接口。

## 配置项

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `app.eventbus.enabled` | `true` | 是否启用事件总线 |

## 模式选择

| 场景 | 推荐模式 |
| --- | --- |
| 单体应用内模块解耦 | `eventBus.publish(...)` |
| 微服务之间传播业务事件 | `eventBus.publish(...)` + `chunyuw-mq-starter` |
| 只收发 Kafka/RocketMQ 普通消息 | 直接使用 `chunyuw-mq-starter` |

RabbitMQ 事件总线已移除，请选择 Spring Boot 本地事件、Kafka 或 RocketMQ。
