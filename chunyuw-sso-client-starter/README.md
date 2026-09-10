# chunyuw-sso-client-starter

面向业务 API 资源服务器的 SSO 客户端 Starter。后端只校验前端携带的令牌，不代理登录和登出交互。

## 引入

```xml
<dependency>
  <groupId>com.chunyuw.sso.client</groupId>
  <artifactId>chunyuw-sso-client-starter</artifactId>
  <version>1.0-SNAPSHOT</version>
</dependency>
```

## 配置

```yaml
com:
  chunyuw:
    sso:
      client:
        enabled: true
        base-url: http://auth-sso-service:9000
        client-id: order-web-client
        client-secret: ${SSO_CLIENT_SECRET}
        connect-timeout: 3000
        read-timeout: 10000
        filter-order: -100
```

请求必须携带 `Authorization: Bearer <token>`。Starter 调用 `/api/v1/tokens/introspect`，成功后将 `IntrospectResponse` 放入 Spring Security `Authentication` 的 principal；令牌缺失、失效或 SSO 不可用均返回 401。

```java
@RestController
class OrderController {
    @GetMapping("/orders")
    ApiResponse<List<Order>> orders(Authentication authentication) {
        IntrospectResponse user = (IntrospectResponse) authentication.getPrincipal();
        return ApiResponse.success(service.findByUserId(user.userId()));
    }
}
```

业务代码可注入 `ChunyuwSsoClient` 调用 `introspect`、`revoke` 和 `refresh`。客户端复用 `chunyuw-http-starter`，不依赖本地 JWT 降级。
