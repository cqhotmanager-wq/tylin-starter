# chunyuw-sso-service-starter

面向微服务间调用的 SSO Starter，使用 client credentials 方式获取服务令牌，并可使用 Redis 缓存。

## 引入

```xml
<dependency>
  <groupId>com.chunyuw.sso.service</groupId>
  <artifactId>chunyuw-sso-service-starter</artifactId>
  <version>1.0-SNAPSHOT</version>
</dependency>
```

## 配置

```yaml
com:
  chunyuw:
    sso:
      service:
        enabled: true
        base-url: http://auth-sso-service:9000
        client-id: order-service
        client-secret: ${SERVICE_CLIENT_SECRET}
        cache-enabled: true
        cache-ttl: 3600
        safety-window: 30
```

## 使用

```java
@Service
class InventoryClient {
    private final ChunyuwSsoServiceClient sso;

    InventoryClient(ChunyuwSsoServiceClient sso) {
        this.sso = sso;
    }

    String token() {
        return sso.getServiceToken("inventory-service").accessToken();
    }
}
```

缓存键按客户端和目标应用隔离，TTL 取服务端有效期与本地上限的较小值并扣除安全窗口。Redis 故障时自动跳过缓存直接请求 SSO；SSO 失败抛出 `ServiceException`。
