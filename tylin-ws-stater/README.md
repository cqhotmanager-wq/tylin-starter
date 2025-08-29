# Tylin WebSocket & SSE Push Service Starter

这是一个可配置的WebSocket和SSE（Server-Sent Events）服务器端推送服务启动器，提供了完整的实时通信解决方案。

## 功能特性

- **WebSocket支持**: 全双工实时通信
- **SSE支持**: 服务器推送事件，适用于单向实时数据推送
- **可配置性**: 支持通过配置文件启用/禁用各个功能模块
- **多种推送方式**: 支持点对点、用户组、角色、广播等多种推送方式
- **主题订阅**: 支持基于主题的消息订阅和发布
- **心跳机制**: 自动心跳检测，保持连接稳定
- **用户管理**: 支持用户在线状态管理、连接管理
- **消息队列**: 可扩展的消息队列支持（内存、Redis、RabbitMQ、Kafka）

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.tylin.ws</groupId>
    <artifactId>tylin-ws-stater</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置属性

在 `application.yml` 中添加配置：

```yaml
tylin:
  ws:
    enabled: true
    websocket:
      enabled: true
      endpoint: /ws
      allowed-origins: ["*"]
    sse:
      enabled: true
      endpoint: /sse
```

### 3. 使用服务

```java
@Autowired
private WebSocketService webSocketService;

@Autowired
private SseService sseService;

// 发送消息给指定用户
webSocketService.sendToUser("userId", message);

// 广播消息
webSocketService.broadcast(message);
```

## 配置说明

### 主配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `tylin.ws.enabled` | boolean | true | 是否启用推送服务 |

### WebSocket配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `tylin.ws.websocket.enabled` | boolean | true | 是否启用WebSocket |
| `tylin.ws.websocket.endpoint` | string | /ws | WebSocket端点路径 |
| `tylin.ws.websocket.allowed-origins` | string[] | ["*"] | 允许的源 |
| `tylin.ws.websocket.heartbeat-interval` | long | 30000 | 心跳间隔（毫秒） |
| `tylin.ws.websocket.connection-timeout` | long | 60000 | 连接超时时间（毫秒） |

### SSE配置

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `tylin.ws.sse.enabled` | boolean | true | 是否启用SSE |
| `tylin.ws.sse.endpoint` | string | /sse | SSE端点路径 |
| `tylin.ws.sse.connection-timeout` | long | 300000 | 连接超时时间（毫秒） |
| `tylin.ws.sse.heartbeat-interval` | long | 30000 | 心跳间隔（毫秒） |

## API接口

### WebSocket

- **连接**: `ws://localhost:8080/ws?userId={userId}`
- **消息格式**: JSON格式的WebSocketMessage对象

### SSE

- **连接**: `GET /api/sse/connect?userId={userId}`
- **发送消息**: `POST /api/sse/send/user?userId={userId}&message={message}`

### 推送服务

- **发送推送消息**: `POST /api/push/send`
- **发送给用户**: `POST /api/push/send/user?userId={userId}&title={title}&content={content}`
- **广播消息**: `POST /api/push/broadcast?title={title}&content={content}`

## 使用示例

### WebSocket客户端示例

```javascript
// 建立连接
const ws = new WebSocket('ws://localhost:8080/ws?userId=123');

ws.onopen = function() {
    console.log('WebSocket连接已建立');
    
    // 发送消息
    ws.send(JSON.stringify({
        type: 'MESSAGE',
        content: 'Hello, WebSocket!',
        receiverId: '456'
    }));
};

ws.onmessage = function(event) {
    const message = JSON.parse(event.data);
    console.log('收到消息:', message);
};
```

### SSE客户端示例

```javascript
// 建立SSE连接
const eventSource = new EventSource('/api/sse/connect?userId=123');

eventSource.onmessage = function(event) {
    console.log('收到SSE消息:', event.data);
};

eventSource.onerror = function(error) {
    console.error('SSE连接错误:', error);
};
```

### 服务端推送示例

```java
@RestController
public class NotificationController {
    
    @Autowired
    private WebSocketService webSocketService;
    
    @PostMapping("/notify")
    public String sendNotification(@RequestParam String userId, 
                                 @RequestParam String message) {
        
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content(message)
                .timestamp(LocalDateTime.now())
                .build();
        
        webSocketService.sendToUser(userId, wsMessage);
        return "通知发送成功";
    }
}
```

## 高级功能

### 主题订阅

```java
// 订阅主题
webSocketService.subscribe("userId", "news");

// 发送消息到主题
webSocketService.sendToTopic("news", message);
```

### 用户组管理

```java
// 添加用户到组
webSocketService.addUserToGroup("userId", "admin");

// 发送消息给用户组
webSocketService.sendToUserGroup("admin", message);
```

### 角色管理

```java
// 添加用户角色
webSocketService.addUserRole("userId", "admin");

// 发送消息给角色
webSocketService.sendToRole("admin", message);
```

## 注意事项

1. **用户认证**: 当前实现通过URL参数传递userId，生产环境建议集成Spring Security进行用户认证
2. **连接管理**: 服务会自动管理连接的生命周期，包括心跳检测和超时处理
3. **错误处理**: 所有异常都会被记录到日志中，建议配置适当的日志级别
4. **性能优化**: 对于高并发场景，建议调整线程池大小和连接超时时间

## 扩展性

该模块设计为可扩展的架构，支持：

- 自定义消息处理器
- 集成外部消息队列（Redis、RabbitMQ、Kafka）
- 自定义用户认证逻辑
- 消息持久化存储
- 集群部署支持

## 许可证

本项目采用 MIT 许可证。
