# Tylin Scheduler Starter - 调度器中间件

## 概述

Tylin Scheduler Starter 是一个基于Spring Boot的调度器中间件，集成了PowerJob分布式任务调度框架，提供了完整的任务调度解决方案。

## 特性

- 🚀 **PowerJob集成**: 集成PowerJob分布式任务调度框架
- 📝 **自动配置**: 基于Spring Boot自动配置，开箱即用
- 🔧 **灵活配置**: 支持多种配置选项和服务器地址列表
- 📊 **任务监控**: 提供任务执行状态监控和日志记录
- 🎯 **高可用**: 支持多服务器地址配置，实现高可用部署

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.tylin.scheduler</groupId>
    <artifactId>tylin-scheduler-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置PowerJob

```yaml
app:
  scheduler:
    enabled: true
    powerjob:
      enabled: true
      # 支持多个服务器地址配置
      server-address:
        - "127.0.0.1:7700"      # 主服务器
        - "127.0.0.1:7701"      # 备用服务器1
        - "127.0.0.1:7702"      # 备用服务器2
      app-name: "app-scheduler-app"
      port: 27777
      protocol: "HTTP"
      max-result-length: 8192
      tag: "app-worker"
```

### 3. 启用调度器

```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

## 配置说明

### 1. PowerJob配置

| 配置项 | 说明 | 默认值 | 类型 |
|--------|------|--------|------|
| `app.scheduler.powerjob.enabled` | 是否启用PowerJob | `true` | boolean |
| `app.scheduler.powerjob.app-name` | 应用名称 | `"app-scheduler"` | String |
| `app.scheduler.powerjob.port` | Worker端口 | `27777` | int |
| `app.scheduler.powerjob.server-address` | 服务器地址列表 | `["127.0.0.1:7700"]` | List<String> |
| `app.scheduler.powerjob.protocol` | 协议类型 | `"HTTP"` | String |
| `app.scheduler.powerjob.max-result-length` | 最大结果长度 | `8192` | int |
| `app.scheduler.powerjob.allow-lazy-connect-server` | 是否允许延迟连接 | `false` | boolean |
| `app.scheduler.powerjob.max-appended-wf-context-length` | 最大工作流上下文长度 | `1024` | int |
| `app.scheduler.powerjob.tag` | 标签 | `""` | String |
| `app.scheduler.powerjob.max-lightweight-task-num` | 最大轻量级任务数 | `100` | Integer |
| `app.scheduler.powerjob.max-heavyweight-task-num` | 最大重量级任务数 | `10` | Integer |
| `app.scheduler.powerjob.health-report-interval` | 健康报告间隔(ms) | `10000` | Integer |

### 2. 服务器地址配置

PowerJob支持配置多个服务器地址，实现高可用部署：

```yaml
app:
  scheduler:
    powerjob:
      server-address:
        - "192.168.1.100:7700"    # 主服务器
        - "192.168.1.101:7700"    # 备用服务器1
        - "192.168.1.102:7700"    # 备用服务器2
```

### 3. 性能调优配置

```yaml
app:
  scheduler:
    powerjob:
      # 任务数量限制
      max-lightweight-task-num: 200      # 轻量级任务
      max-heavyweight-task-num: 20       # 重量级任务
      
      # 结果和上下文长度
      max-result-length: 16384           # 16KB
      max-appended-wf-context-length: 2048
      
      # 连接策略
      allow-lazy-connect-server: true    # 延迟连接
      health-report-interval: 5000       # 5秒健康报告
```

### 4. 简单定时任务配置

| 配置项 | 说明 | 默认值 | 注意 |
|--------|------|--------|------|
| `app.scheduler.simple-task.enabled` | 是否启用简单定时任务 | `true` | |
| `app.scheduler.simple-task.thread-pool-size` | 线程池大小 | `5` | |
| `app.scheduler.simple-task.thread-name-prefix` | 线程名称前缀 | `"simple-scheduler-"` | |
| `app.scheduler.simple-task.core-thread-time-out` | 核心线程超时时间(秒) | `60` | 通过setKeepAliveTime实现 |
| `app.scheduler.simple-task.await-termination-seconds` | 等待终止时间(秒) | `30` | 在shutdown时通过awaitTermination实现 |

## 使用示例

### 1. 创建任务处理器

```java
@Component
public class MyTaskProcessor implements BasicProcessor {
    
    @Override
    public ProcessResult process(TaskContext context) throws Exception {
        log.info("执行任务: jobId={}, jobParams={}", 
                context.getJobId(), context.getJobParams());
        
        // 执行具体的任务逻辑
        String result = doTask(context.getJobParams());
        
        return new ProcessResult(true, result);
    }
    
    private String doTask(String params) {
        // 任务实现逻辑
        return "任务执行成功";
    }
}
```

### 2. 配置任务

在PowerJob控制台中配置任务：

1. 创建应用：使用配置的`app-name`
2. 配置任务：选择对应的处理器类
3. 设置调度策略：Cron表达式或固定频率
4. 配置任务参数：传递给处理器的参数

### 3. 监控任务执行

PowerJob提供了完整的任务监控功能：

- 任务执行状态
- 执行日志
- 性能统计
- 失败重试

## 注意事项

### 1. 服务器地址配置

- `server-address`必须是`List<String>`类型
- 支持多个服务器地址，实现高可用
- 地址格式：`IP:PORT`

### 2. 协议配置

- 支持HTTP和HTTPS协议
- 根据PowerJob服务器配置选择合适的协议
- 使用HTTPS时需要配置相应的SSL证书

### 3. 性能配置

- `max-lightweight-task-num`：轻量级任务数量限制
- `max-heavyweight-task-num`：重量级任务数量限制
- `max-result-length`：任务结果最大长度
- `health-report-interval`：健康报告频率

### 4. 简单定时任务配置说明

**重要提示**：某些配置项在`ScheduledThreadPoolExecutor`中不存在，已通过其他方式实现：

- `wait-for-tasks-to-complete-on-shutdown`：此配置在shutdown时通过`awaitTermination`实现
- `allow-core-thread-time-out`：已硬编码为`true`，可通过修改代码调整
- `core-thread-time-out`：通过`setKeepAliveTime(long, TimeUnit)`方法实现

### 5. 网络配置

确保Worker能够访问PowerJob服务器：

- 检查防火墙设置
- 验证网络连通性
- 确认端口开放
- 检查协议配置

## 故障排除

### 1. 常见问题

**Q: Worker无法连接到服务器？**
A: 检查服务器地址配置、协议设置和网络连通性

**Q: 任务执行失败？**
A: 查看日志，检查任务处理器实现和结果长度限制

**Q: 配置不生效？**
A: 确认配置前缀和属性名称正确，检查配置类型

**Q: 简单定时任务配置错误？**
A: 注意某些配置项在ScheduledThreadPoolExecutor中不存在，已通过其他方式实现

### 2. 调试模式

```yaml
logging:
  level:
    com.tylin.scheduler: DEBUG
    tech.powerjob: DEBUG
```

### 3. 健康检查

PowerJob Worker启动后，会在日志中显示连接状态：

```
PowerJob Worker配置完成: appName=app-scheduler-app, serverAddress=[127.0.0.1:7700], port=27777, maxResultLength=8192, tag=app-worker
```

## 版本历史

- **1.0-SNAPSHOT**: 初始版本，集成PowerJob框架

## 贡献

欢迎提交Issue和Pull Request来改进这个项目。

## 许可证

本项目采用MIT许可证。
