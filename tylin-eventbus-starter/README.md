# Tylin EventBus Starter

## 项目简介

`tylin-eventbus-starter` 是一个基于 Spring Boot 的分布式事件总线组件，提供了统一的事件发布-订阅机制，支持多种消息中间件作为底层传输层。该组件采用发布-订阅模式，实现了组件间的解耦通信，是构建微服务架构和事件驱动系统的重要基础设施。

## 核心特性

- **多消息中间件支持**：支持 RabbitMQ、Kafka、RocketMQ 三种主流消息中间件
- **统一事件模型**：提供标准化的事件消息格式和处理器接口
- **自动配置**：基于 Spring Boot 自动配置，开箱即用
- **类型安全**：使用泛型设计，提供类型安全的事件传输
- **灵活配置**：支持通过配置文件动态切换消息中间件
- **事件分发**：自动扫描并注册事件处理器，智能路由事件

## 架构设计

### 核心组件

1. **EventBus** - 事件总线接口，定义事件发布契约
2. **EventMessage** - 事件消息封装类，包含事件类型和载荷数据
3. **EventHandler** - 事件处理器接口，定义事件处理契约
4. **EventDispatcher** - 事件分发器，负责将事件路由到相应处理器
5. **Broker 实现** - 基于不同消息中间件的具体实现

### 消息中间件支持

| 消息中间件 | 实现类 | 特性 |
|-----------|--------|------|
| RabbitMQ | RabbitEventBus | 支持交换机、队列、路由键模式 |
| Kafka | KafkaEventBus | 支持主题、消费者组模式 |
| RocketMQ | RocketEventBus | 支持主题、消费者组、标签模式 |

## 快速开始

### 1. 添加依赖

在你的 Spring Boot 项目中添加以下依赖：

```xml
<dependency>
    <groupId>com.tylin.eventbus</groupId>
    <artifactId>tylin-eventbus-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置消息中间件

根据你选择的消息中间件，添加相应的 Spring Boot Starter：

#### RabbitMQ
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
```

#### Kafka
```xml
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
```

#### RocketMQ
```xml
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.2.3</version>
</dependency>
```

### 3. 配置文件

在 `application.yml` 中配置事件总线：

```yaml
app:
  eventbus:
    enabled: true
    type: rabbitmq  # 可选值: rabbitmq | kafka | rocketmq
    
    # RabbitMQ 配置
    rabbit:
      exchange: app.event.exchange
      queue: app.event.queue
      routing-key: app.event.key
    
    # Kafka 配置
    kafka:
      topic: app.event.topic
      consumer-group: app-event-consumer
      consumer-topics:  # 可选，多主题监听
        - app.event.topic
        - app.event.other.topic
    
    # RocketMQ 配置
    rocket:
      topic: app_event_topic
      consumer-group: app_event_consumer
      producer-group: app_event_producer
      tag: "*"  # 可选，支持通配符
```

### 4. 创建事件处理器

实现 `EventHandler` 接口来处理特定类型的事件：

```java
@Component
public class UserEventHandler implements EventHandler<UserEvent> {
    
    @Override
    public String getSupportedType() {
        return "user.created";
    }
    
    @Override
    public void onEvent(EventMessage<UserEvent> event) throws Exception {
        UserEvent userEvent = event.getPayload();
        // 处理用户创建事件
        System.out.println("处理用户创建事件: " + userEvent.getUserId());
    }
}
```

### 5. 发布事件

注入 `EventBus` 并发布事件：

```java
@Service
public class UserService {
    
    @Autowired
    private EventBus eventBus;
    
    public void createUser(User user) {
        // 业务逻辑
        userRepository.save(user);
        
        // 发布事件
        UserEvent userEvent = new UserEvent(user.getId(), user.getName());
        EventMessage<UserEvent> event = new EventMessage<>("user.created", userEvent);
        eventBus.publish(event);
    }
}
```

## 详细配置

### 配置属性说明

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `app.eventbus.enabled` | boolean | true | 是否启用事件总线 |
| `app.eventbus.type` | string | rabbitmq | 消息中间件类型 |
| `app.eventbus.rabbit.exchange` | string | app.event.exchange | RabbitMQ 交换机名称 |
| `app.eventbus.rabbit.queue` | string | app.event.queue | RabbitMQ 队列名称 |
| `app.eventbus.rabbit.routing-key` | string | app.event.key | RabbitMQ 路由键 |
| `app.eventbus.kafka.topic` | string | app.event.topic | Kafka 主题名称 |
| `app.eventbus.kafka.consumer-group` | string | app-event-consumer | Kafka 消费者组 |
| `app.eventbus.kafka.consumer-topics` | list | - | Kafka 额外消费主题 |
| `app.eventbus.rocket.topic` | string | app_event_topic | RocketMQ 主题名称 |
| `app.eventbus.rocket.consumer-group` | string | app_event_consumer | RocketMQ 消费者组 |
| `app.eventbus.rocket.producer-group` | string | app_event_producer | RocketMQ 生产者组 |
| `app.eventbus.rocket.tag` | string | - | RocketMQ 标签 |

### 环境变量配置

支持通过环境变量进行配置，例如：

```bash
export APP_EVENTBUS_TYPE=kafka
export APP_EVENTBUS_KAFKA_TOPIC=my-event-topic
export APP_EVENTBUS_KAFKA_CONSUMER_GROUP=my-consumer-group
```

## 使用示例

### 完整示例：用户注册流程

#### 1. 定义事件数据类

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationEvent {
    private String userId;
    private String username;
    private String email;
    private LocalDateTime registrationTime;
}
```

#### 2. 创建事件处理器

```java
@Component
public class UserRegistrationEventHandler implements EventHandler<UserRegistrationEvent> {
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Override
    public String getSupportedType() {
        return "user.registration";
    }
    
    @Override
    public void onEvent(EventMessage<UserRegistrationEvent> event) throws Exception {
        UserRegistrationEvent userEvent = event.getPayload();
        
        // 发送欢迎邮件
        emailService.sendWelcomeEmail(userEvent.getEmail(), userEvent.getUsername());
        
        // 发送系统通知
        notificationService.sendRegistrationNotification(userEvent.getUserId());
        
        log.info("用户注册事件处理完成: {}", userEvent.getUserId());
    }
}
```

#### 3. 在业务服务中发布事件

```java
@Service
public class UserRegistrationService {
    
    @Autowired
    private EventBus eventBus;
    
    @Autowired
    private UserRepository userRepository;
    
    public void registerUser(UserRegistrationRequest request) {
        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setRegistrationTime(LocalDateTime.now());
        
        // 保存用户
        user = userRepository.save(user);
        
        // 发布用户注册事件
        UserRegistrationEvent eventData = new UserRegistrationEvent(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRegistrationTime()
        );
        
        EventMessage<UserRegistrationEvent> event = new EventMessage<>(
            "user.registration", 
            eventData
        );
        
        eventBus.publish(event);
        
        log.info("用户注册成功，事件已发布: {}", user.getId());
    }
}
```

## 最佳实践

### 1. 事件命名规范

- 使用小写字母和点号分隔：`user.created`、`order.paid`、`payment.failed`
- 采用动词过去式或名词形式：`created`、`updated`、`deleted`、`payment`
- 保持语义清晰和一致性

### 2. 事件处理器设计

- 每个处理器只处理一种事件类型
- 保持处理器的幂等性
- 合理处理异常，避免影响其他事件处理
- 使用异步处理提高性能

### 3. 事件数据设计

- 包含足够的信息供消费者使用
- 避免包含敏感信息
- 保持向后兼容性
- 使用不可变对象

### 4. 错误处理

```java
@Component
public class RobustEventHandler implements EventHandler<MyEvent> {
    
    @Override
    public String getSupportedType() {
        return "my.event";
    }
    
    @Override
    public void onEvent(EventMessage<MyEvent> event) throws Exception {
        try {
            // 业务处理逻辑
            processEvent(event.getPayload());
        } catch (BusinessException e) {
            // 业务异常，记录日志但不重新抛出
            log.error("业务处理失败: {}", e.getMessage(), e);
        } catch (Exception e) {
            // 系统异常，记录日志并重新抛出
            log.error("系统处理失败: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    private void processEvent(MyEvent event) {
        // 具体业务逻辑
    }
}
```

## 故障排除

### 常见问题

1. **事件处理器未被调用**
   - 检查 `getSupportedType()` 返回值是否与事件类型匹配
   - 确认处理器类被 Spring 扫描并注册为 Bean
   - 检查消息中间件连接是否正常

2. **消息发送失败**
   - 检查消息中间件服务是否正常运行
   - 确认配置参数是否正确
   - 查看消息中间件的日志

3. **序列化/反序列化错误**
   - 确保事件数据类有无参构造函数
   - 检查 JSON 序列化配置
   - 验证事件数据结构的兼容性

### 调试技巧

1. **启用调试日志**
```yaml
logging:
  level:
    com.tylin.eventbus: DEBUG
    org.springframework.amqp: DEBUG  # RabbitMQ
    org.apache.kafka: DEBUG         # Kafka
```

2. **监控事件处理**
```java
@Component
public class EventMonitoringHandler implements EventHandler<Object> {
    
    @Override
    public String getSupportedType() {
        return "*"; // 监听所有事件
    }
    
    @Override
    public void onEvent(EventMessage<Object> event) throws Exception {
        log.info("事件监控 - 类型: {}, 载荷: {}", event.getType(), event.getPayload());
    }
}
```

## 版本历史

- **1.0.0** - 初始版本，支持 RabbitMQ、Kafka、RocketMQ

## 许可证

本项目采用 MIT 许可证，详情请参阅 LICENSE 文件。

## 贡献指南

欢迎提交 Issue 和 Pull Request 来改进本项目。

## 联系方式

如有问题或建议，请联系开发团队。
