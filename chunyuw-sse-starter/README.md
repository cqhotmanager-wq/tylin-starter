# chunyuw SSE Starter

基于 Spring Boot 的 Server-Sent Events (SSE) 推送服务启动器。

## 功能特性

- 支持 SSE 连接管理
- 支持用户、用户组、角色、主题订阅等多种推送方式
- 支持心跳检测和自动重连
- 支持在线用户统计
- 支持消息广播
- 自动配置，开箱即用

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.chunyuw.sse</groupId>
    <artifactId>chunyuw-sse-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置文件

```yaml
app:
  sse:
    enabled: true
    endpoint: /sse
    connection-timeout: 300000
    reconnect-interval: 1000
    max-reconnect-attempts: 5
    heartbeat-interval: 30000
```

### 3. 使用示例

#### 前端连接 SSE

```javascript
const eventSource = new EventSource('/api/sse/connect?userId=user123');

eventSource.onmessage = function(event) {
    console.log('收到消息:', event.data);
};

eventSource.addEventListener('connect', function(event) {
    console.log('连接成功');
});

eventSource.addEventListener('heartbeat', function(event) {
    console.log('心跳:', event.data);
});
```

#### 后端发送消息

```java
@Autowired
private SseService sseService;

// 发送给指定用户
SseMessage message = SseMessage.builder()
    .messageId(UUID.randomUUID().toString())
    .event("notification")
    .data("Hello World")
    .timestamp(LocalDateTime.now())
    .build();
sseService.sendToUser("user123", message);

// 广播消息
sseService.broadcast(message);
```

## API 接口

### SSE 连接

- `GET /api/sse/connect?userId={userId}` - 建立 SSE 连接

### 消息发送

- `POST /api/sse/send/user?userId={userId}&message={message}` - 发送给指定用户
- `POST /api/sse/send/group?groupId={groupId}&message={message}` - 发送给用户组
- `POST /api/sse/send/role?role={role}&message={message}` - 发送给角色
- `POST /api/sse/broadcast?message={message}` - 广播消息

### 统计信息

- `GET /api/sse/stats/online-count` - 获取在线用户数量
- `GET /api/sse/stats/online-users` - 获取在线用户列表
- `GET /api/sse/stats/user-online?userId={userId}` - 检查用户是否在线

### 连接管理

- `POST /api/sse/disconnect?userId={userId}` - 断开用户连接
- `POST /api/sse/heartbeat?userId={userId}` - 发送心跳

## 配置说明

| 配置项                           | 默认值   | 说明                 |
|----------------------------------|----------|----------------------|
| `app.sse.enabled`                | `true`   | 是否启用 SSE         |
| `app.sse.endpoint`               | `/sse`   | SSE 端点路径         |
| `app.sse.connection-timeout`     | `300000` | 连接超时时间（毫秒） |
| `app.sse.reconnect-interval`     | `1000`   | 重连间隔（毫秒）     |
| `app.sse.max-reconnect-attempts` | `5`      | 最大重连次数         |
| `app.sse.heartbeat-interval`     | `30000`  | 心跳间隔（毫秒）     |

## 注意事项

1. SSE 连接有超时限制，客户端需要处理重连逻辑
2. 心跳机制用于保持连接活跃，避免被代理服务器断开
3. 大量并发连接时注意服务器资源消耗
4. 建议在生产环境中配置合适的连接超时和心跳间隔
