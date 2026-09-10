# chunyuw Redis Starter

一个功能强大的Redis工具类Spring Boot Starter，提供缓存穿透、缓存击穿、缓存雪崩的完整解决方案。

## 特性

- 🚀 **完整的缓存解决方案**: 解决缓存穿透、缓存击穿、缓存雪崩三大问题
- ⚙️ **配置驱动**: 通过配置文件灵活控制各种保护机制
- 🔧 **自动配置**: Spring Boot自动配置，开箱即用
- 🛡️ **分布式锁**: 内置分布式锁机制，防止缓存击穿
- 📦 **便捷工具**: 提供简单易用的Redis工具类
- 🔍 **JSON序列化**: 自动处理对象序列化和反序列化
- 📝 **完整示例**: 提供完整的使用示例

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.chunyuw.redis</groupId>
    <artifactId>chunyuw-redis-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置Redis连接

在`application.yml`中配置：

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: 
    database: 0
    timeout: 2000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: -1ms

# chunyuw Redis配置
app:
  redis:
    enabled: true
    default-expire-time: 3600
    
    # 缓存穿透保护
    cache-penetration-protection:
      enabled: true
      null-value-expire-time: 300
    
    # 缓存击穿保护
    cache-breakdown-protection:
      enabled: true
      lock-expire-time: 30
      lock-timeout: 5
    
    # 缓存雪崩保护
    cache-avalanche-protection:
      enabled: true
      random-expire-range: 600
```

### 3. 使用Redis工具类

```java
@Autowired
private RedisUtil redisUtil;

// 基本操作
redisUtil.set("user:1", user);
User user = redisUtil.get("user:1", User.class);
redisUtil.delete("user:1");

// 防缓存穿透
User user = redisUtil.getWithPenetrationProtection("user:1", User.class, () -> {
    return userService.findById(1L);
});

// 防缓存击穿
User user = redisUtil.getWithBreakdownProtection("user:1", User.class, () -> {
    return userService.findById(1L);
});

// 全保护（防穿透+防击穿）
User user = redisUtil.getWithFullProtection("user:1", User.class, () -> {
    return userService.findById(1L);
});
```

## 核心功能

### 1. 缓存穿透保护

**问题**: 查询一个不存在的数据，由于缓存中没有，每次都会查询数据库。

**解决方案**: 当查询结果为空时，将空值也缓存起来，设置较短的过期时间。

```java
// 自动处理空值缓存
User user = redisUtil.getWithPenetrationProtection("user:999", User.class, () -> {
    return userService.findById(999L); // 返回null
});
```

### 2. 缓存击穿保护

**问题**: 热点数据过期时，大量并发请求同时访问数据库。

**解决方案**: 使用分布式锁，只有一个线程去查询数据库，其他线程等待。

```java
// 自动使用分布式锁
User user = redisUtil.getWithBreakdownProtection("hot:user:1", User.class, () -> {
    return userService.findById(1L);
});
```

### 3. 缓存雪崩保护

**问题**: 大量缓存同时过期，导致所有请求都访问数据库。

**解决方案**: 在设置过期时间时添加随机值，避免同时过期。

```java
// 自动添加随机过期时间
redisUtil.set("user:1", user, Duration.ofHours(1)); // 实际过期时间可能是1小时+随机时间
```

## 配置说明

### 基本配置

| 配置项                          | 默认值  | 说明                |
|---------------------------------|---------|---------------------|
| `app.redis.enabled`             | `true`  | 是否启用Redis工具类 |
| `app.redis.default-expire-time` | `3600s` | 默认过期时间        |

### 缓存穿透保护配置

| 配置项                                                          | 默认值 | 说明                 |
|-----------------------------------------------------------------|--------|----------------------|
| `app.redis.cache-penetration-protection.enabled`                | `true` | 是否启用缓存穿透保护 |
| `app.redis.cache-penetration-protection.null-value-expire-time` | `300s` | 空值缓存过期时间     |

### 缓存击穿保护配置

| 配置项                                                  | 默认值 | 说明                 |
|---------------------------------------------------------|--------|----------------------|
| `app.redis.cache-breakdown-protection.enabled`          | `true` | 是否启用缓存击穿保护 |
| `app.redis.cache-breakdown-protection.lock-expire-time` | `30s`  | 分布式锁过期时间     |
| `app.redis.cache-breakdown-protection.lock-timeout`     | `5s`   | 获取锁超时时间       |

### 缓存雪崩保护配置

| 配置项                                                     | 默认值 | 说明                 |
|------------------------------------------------------------|--------|----------------------|
| `app.redis.cache-avalanche-protection.enabled`             | `true` | 是否启用缓存雪崩保护 |
| `app.redis.cache-avalanche-protection.random-expire-range` | `600s` | 随机过期时间范围     |

## 高级用法

### 1. 自定义数据加载器

```java
// 复杂的数据加载逻辑
User user = redisUtil.getWithFullProtection("user:1", User.class, () -> {
    // 可以从多个数据源加载数据
    User dbUser = userService.findById(1L);
    if (dbUser != null) {
        // 补充其他信息
        dbUser.setProfile(userProfileService.getProfile(1L));
        dbUser.setPermissions(permissionService.getPermissions(1L));
    }
    return dbUser;
});
```

### 2. 批量操作

```java
// 批量删除
Set<String> keys = Set.of("user:1", "user:2", "user:3");
long deletedCount = redisUtil.delete(keys);

// 批量设置
Map<String, Object> data = Map.of(
    "user:1", user1,
    "user:2", user2,
    "user:3", user3
);
data.forEach(redisUtil::set);
```

### 3. 条件控制

```java
// 根据条件选择不同的保护策略
if (isHotData(key)) {
    // 热点数据使用全保护
    return redisUtil.getWithFullProtection(key, User.class, dataLoader);
} else {
    // 普通数据只防穿透
    return redisUtil.getWithPenetrationProtection(key, User.class, dataLoader);
}
```

## 最佳实践

### 1. 缓存键命名规范

```java
// 推荐使用有意义的键名
String userKey = "user:profile:" + userId;
String orderKey = "order:detail:" + orderId;
String configKey = "sys:config:" + configName;
```

### 2. 过期时间设置

```java
// 根据数据特性设置合适的过期时间
redisUtil.set("user:profile:1", profile, Duration.ofHours(2)); // 用户信息2小时
redisUtil.set("sys:config:app", config, Duration.ofDays(1));   // 系统配置1天
redisUtil.set("cache:temp:1", temp, Duration.ofMinutes(10));   // 临时数据10分钟
```

### 3. 异常处理

```java
try {
    User user = redisUtil.getWithFullProtection("user:1", User.class, () -> {
        return userService.findById(1L);
    });
    // 处理业务逻辑
} catch (Exception e) {
    log.error("获取用户信息失败", e);
    // 降级处理
    return getDefaultUser();
}
```

## 注意事项

### 1. 性能考虑

- 分布式锁会增加一定的延迟，对于非热点数据可以考虑只使用缓存穿透保护
- 空值缓存会占用一定的内存空间，需要合理设置过期时间
- 随机过期时间可能导致缓存命中率略有下降

### 2. 内存管理

- 定期清理过期的空值缓存
- 监控Redis内存使用情况
- 合理设置最大内存和淘汰策略

### 3. 监控和告警

- 监控缓存命中率
- 监控分布式锁的获取成功率
- 设置Redis连接异常告警

## 故障排查

### 1. 缓存不生效

检查配置：

```yaml
app:
  redis:
    enabled: true  # 确保启用
```

### 2. 分布式锁失效

检查Redis连接和配置：

```yaml
app:
  redis:
    cache-breakdown-protection:
      lock-expire-time: 30  # 确保锁过期时间合理
      lock-timeout: 5       # 确保获取锁超时时间合理
```

### 3. 序列化问题

确保对象可序列化：

```java
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    // ...
}
```
