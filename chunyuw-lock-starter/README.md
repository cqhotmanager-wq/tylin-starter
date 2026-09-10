# chunyuw-lock-starter

基于 Redisson 的 Redis 分布式锁 Starter，支持可重入、等待超时、租期和 watchdog 自动续期。

```xml
<dependency>
  <groupId>com.chunyuw.lock</groupId><artifactId>chunyuw-lock-starter</artifactId><version>1.0-SNAPSHOT</version>
</dependency>
```

```java
@DistributedLock(key = "order:#arg0", waitTime = 3)
public void process(String orderId) { }
```

配置 `app.lock.address=redis://127.0.0.1:6379`，可用 `app.lock.password` 提供密码；生产环境应通过环境变量注入，禁止写入仓库。
