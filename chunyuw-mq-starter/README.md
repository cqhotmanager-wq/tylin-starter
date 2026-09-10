# chunyuw-mq-starter

`chunyuw-mq-starter` 是 Kafka 与 RocketMQ 的通用 MQ 消息组件，提供统一的消息发布、消息接收和消息信封模型。
它本身不以 event 作为主概念；业务事件请由 `chunyuw-eventbus-starter` 负责表达，再委托本模块传输。

## Maven 依赖

```xml
<dependency>
    <groupId>com.chunyuw.mq</groupId>
    <artifactId>chunyuw-mq-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 配置

```yaml
app:
  mq:
    enabled: true
    transport: kafka # kafka 或 rocketmq
    kafka:
      topic: app.mq.topic
      consumer-group: app-mq-consumer
    rocket:
      topic: app_mq_topic
      consumer-group: app_mq_consumer
      tag: '*'
```

## 发布消息

```java
@Service
class NoticeService {

    private final MqMessagePublisher publisher;

    NoticeService(MqMessagePublisher publisher) {
        this.publisher = publisher;
    }

    void send() {
        MqMessageEnvelope<String> message = new MqMessageEnvelope<>(
                "notice.topic",
                "notice-1",
                null,
                "hello",
                Map.of("traceId", "trace-001"),
                Map.of("businessId", "notice-1")
        );
        publisher.publish(message);
    }
}
```

## 接收消息

```java
@Component
class NoticeMessageHandler implements MqMessageHandler<String> {

    @Override
    public boolean supports(MqMessageEnvelope<?> message) {
        return "notice.topic".equals(message.getTopic());
    }

    @Override
    public void onMessage(MqMessageEnvelope<String> message) {
        // 处理 MQ 消息
    }
}
```

## 与 eventbus 集成

当项目同时引入 `chunyuw-eventbus-starter` 和本模块时，业务侧仍然只调用 `EventBus.publish(...)`；
eventbus starter 会在内部把同一事件转发为 MQ 消息。MQ starter 只负责 topic、key、payload、headers、tag、
properties 等消息字段，不承担业务事件 API 设计。

## 迁移对照

| 旧命名 | 新命名 |
| --- | --- |
| `MqEventBus` | `MqMessagePublisher` |
| `MqEventEnvelope` | `MqMessageEnvelope` |
| `KafkaMqEventBus` | `KafkaMqMessagePublisher` |
| `RocketMqEventBus` | `RocketMqMessagePublisher` |
| `app.eventbus.transport` | `app.mq.transport` |

RabbitMQ 不在本模块支持范围内。
