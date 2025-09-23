# tylin-security-starter 集成 JWT 功能

## 功能概述

`tylin-security-starter` 现已集成 `tylin-jwt-starter` 的JWT功能，提供完整的JSON格式认证解决方案。

## 主要特性

- ✅ **JWT Token 认证**: 基于JWT的无状态认证
- ✅ **JSON 错误响应**: 统一的JSON格式错误处理
- ✅ **自动配置**: 开箱即用的安全配置
- ✅ **灵活配置**: 支持自定义用户服务和JWT参数
- ✅ **模块化设计**: 专注于集成，不重复实现JWT功能

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.tylin.security</groupId>
    <artifactId>tylin-security-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置文件

#### 使用默认用户服务
```yaml
app:
  security:
    # 放行路径配置（必填）
    permit-all-paths:
      - /api/public/**
      - /static/**
      - /health
      - /auth/login
      - /actuator/**
    
    # 默认用户配置
    user:
      name: admin
      password: admin123
      roles: ADMIN,USER
  
  # JWT 配置
  jwt:
    enabled: true
    secret: "mySecretKey123456789012345678901234567890123456789012345678901234567890"
    expiration: 3600  # 1小时过期
```

#### 使用自定义用户服务
```yaml
app:
  security:
    # 放行路径配置（必填）
    permit-all-paths:
      - /api/public/**
      - /static/**
      - /health
      - /auth/login
      - /actuator/**
    
    # 自定义用户服务类
    user-service-class: com.example.app.service.CustomUserService
  
  # JWT 配置
  jwt:
    enabled: true
    secret: "mySecretKey123456789012345678901234567890123456789012345678901234567890"
    expiration: 3600  # 1小时过期
```

### 3. 使用示例

#### 访问受保护资源

**请求:**
```bash
GET /api/protected
Authorization: Bearer <your-jwt-token>
```

**成功响应:**
```json
{
  "code": 200,
  "msg": "success",
  "data": "protected resource data"
}
```

**未认证响应:**
```json
{
  "code": 401,
  "msg": "未认证，请先登录",
  "data": null
}
```

**权限不足响应:**
```json
{
  "code": 403,
  "msg": "权限不足，拒绝访问",
  "data": null
}
```

#### 登录接口

登录接口需要由使用方自己实现，本模块只提供JWT认证功能。建议在您的应用中实现登录接口，使用 `tylin-jwt-starter` 的 `JwtTokenProvider` 生成token。

## 配置说明

### Security 配置

| 配置项 | 说明 | 默认值 | 必填 |
|--------|------|--------|------|
| `app.security.permit-all-paths` | 放行路径列表 | - | 是 |
| `app.security.user-service-class` | 自定义用户服务类 | - | 否 |
| `app.security.user.name` | 默认用户名 | admin | 否 |
| `app.security.user.password` | 默认用户密码 | admin123 | 否 |
| `app.security.user.roles` | 默认用户角色 | ADMIN | 否 |

### JWT 配置

| 配置项 | 说明 | 默认值 | 必填 |
|--------|------|--------|------|
| `app.jwt.enabled` | 是否启用JWT | true | 否 |
| `app.jwt.secret` | JWT密钥 | defaultSecretKey | 否 |
| `app.jwt.expiration` | Token过期时间(秒) | 3600 | 否 |

## 自定义用户服务

如果需要使用自定义的用户服务，可以实现 `UserDetailsService` 接口：

```java
@Service
public class CustomUserService implements UserDetailsService {
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 自定义用户加载逻辑
        return User.builder()
                .username(username)
                .password(passwordEncoder.encode("password"))
                .roles("USER")
                .build();
    }
}
```

然后在配置中指定：

```yaml
app:
  security:
    user-service-class: com.example.app.service.CustomUserService
```

## 实现登录接口

本模块只提供JWT认证功能，登录接口需要由使用方自己实现。建议在您的应用中实现登录接口：

```java
@RestController
@RequestMapping("/auth")
public class LoginController {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // 1. 验证用户名密码
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        // 2. 生成JWT token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .map(authority -> authority.replace("ROLE_", ""))
            .collect(Collectors.toList());
        
        String token = jwtTokenProvider.generateToken(userDetails.getUsername(), roles);
        
        // 3. 返回token
        return ResponseEntity.ok(Map.of("token", token));
    }
}
```

## 安全建议

1. **JWT密钥安全**: 
   - JWT密钥长度必须至少256位（32字节）
   - 生产环境请使用强随机密钥替换默认密钥
   - 可以使用 `openssl rand -base64 32` 生成安全的随机密钥
2. **HTTPS**: 生产环境建议使用HTTPS传输
3. **Token过期**: 根据业务需求设置合适的Token过期时间
4. **密码策略**: 使用强密码策略
5. **权限控制**: 合理配置放行路径和权限

## 故障排除

### 常见问题

1. **跳转到默认登录页面**
   - 确保配置了 `app.jwt.enabled=true`
   - 检查 `JsonAuthExceptionHandler` Bean是否正确注册
   - 确认表单登录已被禁用

2. **401 未认证错误**
   - 检查JWT token是否正确
   - 确认token未过期
   - 验证Authorization头格式：`Bearer <token>`

3. **403 权限不足错误**
   - 检查用户角色配置
   - 确认路径权限设置

4. **登录失败**
   - 验证用户名密码
   - 检查用户服务配置

5. **No AuthenticationProvider found 错误**
   - 确保自定义用户服务正确实现 `UserDetailsService`
   - 检查 `user-service-class` 配置是否正确
   - 验证AuthenticationManager配置

6. **WeakKeyException 错误**
   - JWT密钥长度不足，需要至少256位（32字节）
   - 检查 `app.jwt.secret` 配置的密钥长度
   - 使用 `openssl rand -base64 32` 生成安全的随机密钥

### 调试步骤

1. **检查Bean注册**
   ```bash
   # 启动时查看日志，确认以下Bean被创建：
   # - JwtTokenProvider
   # - SecurityJwtAuthenticationFilter
   # - JsonAuthExceptionHandler
   # - AuthController
   ```

2. **启用调试日志**
   ```yaml
   logging:
     level:
       com.tylin.security: DEBUG
       com.tylin.jwt: DEBUG
       org.springframework.security: DEBUG
   ```

3. **测试接口**
   ```bash
   # 测试受保护接口（需要先获取token）
   curl http://localhost:8080/api/protected \
     -H "Authorization: Bearer <your-jwt-token>"
   
   # 测试未认证访问
   curl http://localhost:8080/api/protected
   ```