# chunyuw Executor Starter

基于 ThreadPoolExecutor 和 Disruptor 结合的高性能并发任务调度工具，提供接口供其他模块通过 Spring Boot 注入的方式来开辟线程实现并发任务处理。

## 功能特性

- **高性能并发处理**: 结合 Disruptor 的无锁队列和 ThreadPoolExecutor 的灵活线程管理
- **任务分类管理**: 支持按类型、来源、标签等维度分类任务
- **灵活配置**: 支持多种线程池配置和 Disruptor 参数
- **异步执行**: 支持 Future 和 CompletableFuture 两种异步方式
- **批量处理**: 支持批量任务提交和执行
- **优先级控制**: 支持任务优先级设置
- **超时控制**: 支持任务超时设置和监控
- **监控统计**: 提供详细的执行统计信息
- **Spring Boot 集成**: 自动配置，开箱即用

## 架构设计

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   任务提交      │───▶│   Disruptor      │───▶│  任务事件处理器  │
│   (Task)       │    │   Ring Buffer    │    │  (EventHandler) │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                │
                                ▼
                       ┌──────────────────┐
                       │ ThreadPoolExecutor│
                       │   线程池执行器    │
                       └──────────────────┘
```

## 快速开始

### 1. 添加依赖

在你的项目中添加依赖：

```xml
<dependency>
    <groupId>com.chunyuw.executor</groupId>
    <artifactId>chunyuw-executor-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置参数

在 `application.yml` 中配置执行器参数：

```yaml
app:
  executor:
    enabled: true  # 是否启用执行器
    type: "disruptor"  # 执行器类型
    
    # 线程池配置
    thread-pool:
      core-pool-size: 8  # 核心线程数
      max-pool-size: 16  # 最大线程数
      keep-alive-time: 60  # 线程空闲时间（秒）
      queue-capacity: 1000  # 队列容量
      thread-name-prefix: "chunyuw-executor-"  # 线程名前缀
      allow-core-thread-time-out: false  # 是否允许核心线程超时
      rejection-policy: "caller_runs"  # 拒绝策略
    
    # Disruptor配置
    disruptor:
      buffer-size: 1024  # Ring Buffer大小（必须是2的幂次方）
      consumer-threads: 8  # 消费者线程数
      producer-type: "single"  # 生产者类型（single/multi）
      wait-strategy: "blocking"  # 等待策略
      multi-producer: false  # 是否启用多生产者
```

### 3. 创建任务

实现 `Task` 接口或继承 `AbstractTask` 类：

```java
@Component
public class MyTask extends AbstractTask<String> {
    
    public MyTask() {
        super("我的任务", 5, 5000); // 名称、优先级、超时时间
    }
    
    @Override
    public String execute() throws RuntimeException {
        // 实现具体的任务逻辑
        return "任务执行完成";
    }
}
```

### 4. 注入执行器

在需要使用的地方注入 `TaskExecutor`：

```java
@Service
public class MyService {
    
    @Autowired
    private TaskExecutor taskExecutor;
    
    public void processTask() {
        // 创建任务
        MyTask task = new MyTask();
        
        // 提交任务
        Future<String> future = taskExecutor.submit(task);
        
        // 获取结果
        try {
            String result = future.get(10, TimeUnit.SECONDS);
            System.out.println("任务结果: " + result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

## 使用方式

### 1. 基本任务提交

```java
// 同步提交
Future<String> future = taskExecutor.submit(task);

// 异步提交
CompletableFuture<String> future = taskExecutor.submitAsync(task);

// 带类型提交
Future<String> future = taskExecutor.submit(task, "high_priority");

// 带来源和标签提交
Future<String> future = taskExecutor.submit(task, "user", "user-service", "important");
```

### 2. 批量任务处理

```java
List<Task<String>> tasks = Arrays.asList(task1, task2, task3);
List<Future<String>> futures = taskExecutor.submitBatch(tasks, "batch");
```

### 3. 任务类型

系统预定义了多种任务类型：

- `HIGH_PRIORITY`: 高优先级任务
- `NORMAL`: 普通任务
- `LOW_PRIORITY`: 低优先级任务
- `BATCH`: 批量任务
- `SCHEDULED`: 定时任务
- `ASYNC`: 异步任务
- `SYSTEM`: 系统任务
- `USER`: 用户任务
- `MONITOR`: 监控任务
- `CUSTOM`: 自定义任务

### 4. 等待策略

Disruptor 支持多种等待策略：

- `blocking`: 阻塞等待（默认）
- `yielding`: 让出CPU等待
- `sleeping`: 睡眠等待
- `busy_spin`: 忙等待

### 5. 拒绝策略

线程池支持多种拒绝策略：

- `abort`: 抛出异常
- `caller_runs`: 调用者运行（默认）
- `discard`: 丢弃任务
- `discard_oldest`: 丢弃最旧任务

## 监控和统计

### 1. 获取统计信息

```java
String stats = taskExecutor.getStatistics();
System.out.println(stats);
```

输出示例：

```
DisruptorTaskExecutor统计信息:
  已提交任务: 100
  已执行任务: 98
  线程池状态: 活跃线程: 5, 核心线程: 8, 最大线程: 16, 队列大小: 0
  事件处理器: 
    TaskEventHandler[TaskEventHandler-0] - 已处理: 50, 成功: 49, 失败: 1
    TaskEventHandler[TaskEventHandler-1] - 已处理: 50, 成功: 49, 失败: 1
```

### 2. 检查执行器状态

```java
boolean isShutdown = taskExecutor.isShutdown();
String executorName = taskExecutor.getExecutorName();
```

## 最佳实践

### 1. 任务设计

- 任务应该是幂等的，可以重复执行
- 合理设置任务超时时间
- 实现 `beforeExecute` 和 `afterExecute` 回调进行资源管理
- 使用适当的任务类型和优先级

### 2. 性能优化

- 根据CPU核心数调整线程池大小
- 选择合适的Ring Buffer大小（2的幂次方）
- 根据业务场景选择合适的等待策略
- 监控任务执行时间和失败率

### 3. 错误处理

- 在任务中捕获并处理异常
- 使用 `CompletableFuture` 的异常处理方法
- 实现任务重试机制
- 记录详细的错误日志

### 4. 资源管理

- 及时关闭不需要的执行器
- 监控内存使用情况
- 避免任务中创建大量对象
- 使用线程安全的集合和工具

## 配置说明

### 线程池配置

| 参数                       | 说明                 | 默认值              |
|----------------------------|----------------------|---------------------|
| core-pool-size             | 核心线程数           | CPU核心数           |
| max-pool-size              | 最大线程数           | CPU核心数 * 2       |
| keep-alive-time            | 线程空闲时间（秒）   | 60                  |
| queue-capacity             | 队列容量             | 1000                |
| thread-name-prefix         | 线程名前缀           | "chunyuw-executor-" |
| allow-core-thread-time-out | 是否允许核心线程超时 | false               |
| rejection-policy           | 拒绝策略             | "caller_runs"       |

### Disruptor配置

| 参数             | 说明             | 默认值     |
|------------------|------------------|------------|
| buffer-size      | Ring Buffer大小  | 1024       |
| consumer-threads | 消费者线程数     | CPU核心数  |
| producer-type    | 生产者类型       | "single"   |
| wait-strategy    | 等待策略         | "blocking" |
| multi-producer   | 是否启用多生产者 | false      |

## 注意事项

1. **Ring Buffer大小**: 必须是2的幂次方，建议根据任务量调整
2. **线程池大小**: 不要设置过大，避免线程上下文切换开销
3. **任务超时**: 合理设置超时时间，避免任务长时间占用资源
4. **异常处理**: 任务中的异常应该被捕获并处理，避免影响其他任务
5. **资源清理**: 在应用关闭时调用 `shutdown()` 方法优雅关闭执行器

## 示例代码

完整的示例代码请参考 `com.chunyuw.executor.example` 包中的类：

- `SimpleTask`: 简单任务实现示例
- `ExecutorUsageExample`: 各种使用场景的示例

## 版本历史

- **1.0.0**: 初始版本，支持基本的任务执行功能

## 许可证

本项目采用 MIT 许可证。
