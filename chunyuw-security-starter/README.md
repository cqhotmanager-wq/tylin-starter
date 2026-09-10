# chunyuw Security Starter

## 功能概述

`chunyuw-security-starter` 是一个基于Spring Security的安全认证starter，集成了 `chunyuw-jwt-starter`
的JWT功能，提供完整的JSON格式认证解决方案。该模块专注于提供开箱即用的安全认证功能，支持JWT无状态认证和灵活的配置选项。

## 主要特性

- ✅ **JWT Token 认证**: 基于JWT的无状态认证，支持token验证和用户信息提取
- ✅ **刷新Token机制**: 支持访问token和刷新token，提供token续期功能
- ✅ **JSON 错误响应**: 统一的JSON格式错误处理，替代默认HTML页面
- ✅ **自动配置**: 开箱即用的安全配置，无需手动配置Spring Security
- ✅ **灵活配置**: 支持自定义用户服务和JWT参数，满足不同业务需求
- ✅ **模块化设计**: 专注于集成，不重复实现JWT功能
- ✅ **中文支持**: 提供友好的中文错误提示信息
- ✅ **RESTful API**: 完全支持RESTful API的认证需求
- ✅ **记录化响应**: 登录响应 `LoginResponse` 采用 `record`，便于在 JDK 25 下保持不可变语义

## 架构说明

### 核心组件

| 组件             | 功能描述                              | 主要类                                                      |
|------------------|---------------------------------------|-------------------------------------------------------------|
| **自动配置**     | Spring Boot自动配置，集成所有安全组件 | `SecurityAutoConfiguration`                                 |
| **JWT过滤器**    | 处理JWT token认证，设置安全上下文     | `SecurityJwtAuthenticationFilter`                           |
| **登录过滤器**   | 处理JSON格式的登录请求                | `JsonLoginAuthenticationFilter`                             |
| **刷新过滤器**   | 处理刷新token请求，生成新的token      | `RefreshTokenAuthenticationFilter`                          |
| **异常处理器**   | 统一处理认证和授权异常                | `JsonAuthenticationEntryPoint`<br>`JsonAccessDeniedHandler` |
| **成功处理器**   | 认证成功后生成JWT token               | `JsonAuthenticationSuccessHandler`                          |
| **失败处理器**   | 认证失败后返回JSON错误                | `JsonAuthenticationFailureHandler`                          |
| **用户服务工厂** | 动态创建用户服务实例                  | `UserDetailsServiceFactory`                                 |
| **默认用户服务** | 提供默认的用户认证服务                | `DefaultUserDetailsService`                                 |

### 认证流程

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant LoginFilter as 登录过滤器
    participant AuthManager as 认证管理器
    participant UserService as 用户服务
    participant SuccessHandler as 成功处理器
    participant JWTProvider as JWT提供者
    
    Client->>LoginFilter: POST /auth/login (JSON)
    LoginFilter->>AuthManager: 认证请求
    AuthManager->>UserService: 验证用户
    UserService-->>AuthManager: 用户信息
    AuthManager-->>LoginFilter: 认证成功
    LoginFilter->>SuccessHandler: 处理成功
    SuccessHandler->>JWTProvider: 生成访问token和刷新token
    JWTProvider-->>SuccessHandler: 访问token + 刷新token
    SuccessHandler-->>Client: 返回token信息
```

### JWT认证流程

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant JWTFilter as JWT过滤器
    participant JWTProvider as JWT提供者
    participant SecurityContext as 安全上下文
    
    Client->>JWTFilter: 请求 + Authorization头
    JWTFilter->>JWTProvider: 验证token
    JWTProvider-->>JWTFilter: 验证结果
    JWTFilter->>SecurityContext: 设置认证信息
    JWTFilter-->>Client: 继续处理请求
```

### 刷新Token流程

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant RefreshFilter as 刷新过滤器
    participant JWTProvider as JWT提供者
    participant UserService as 用户服务
    
    Client->>RefreshFilter: POST /auth/refresh (JSON)
    RefreshFilter->>JWTProvider: 验证刷新token
    JWTProvider-->>RefreshFilter: 验证结果
    RefreshFilter->>UserService: 获取用户信息
    UserService-->>RefreshFilter: 用户详情
    RefreshFilter->>JWTProvider: 生成新token
    JWTProvider-->>RefreshFilter: 新访问token + 新刷新token
    RefreshFilter-->>Client: 返回新token信息
```

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.chunyuw.security</groupId>
    <artifactId>chunyuw-security-starter</artifactId>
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
      # 支持角色和权限字符串，用逗号分隔
      # 角色格式：ADMIN,USER（会自动添加ROLE_前缀）
      # 权限格式：role:add,user:delete,menu:view
      roles: ADMIN,USER,role:add,user:delete,menu:view
  
  # JWT 配置
  jwt:
    enabled: true
    secret: "mySecretKey123456789012345678901234567890123456789012345678901234567890"
    expiration: 3600  # 1小时过期
    refresh-expiration: 604800  # 7天过期（刷新token）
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
    refresh-expiration: 604800  # 7天过期（刷新token）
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

登录接口需要由使用方自己实现，本模块只提供JWT认证功能。建议在您的应用中实现登录接口，使用 `chunyuw-jwt-starter` 的
`JwtTokenProvider` 生成token。

## 配置说明

### Security 配置

| 配置项                            | 说明               | 默认值   | 必填 |
|-----------------------------------|--------------------|----------|------|
| `app.security.permit-all-paths`   | 放行路径列表       | -        | 是   |
| `app.security.user-service-class` | 自定义用户服务类   | -        | 否   |
| `app.security.user.name`          | 默认用户名         | admin    | 否   |
| `app.security.user.password`      | 默认用户密码       | admin123 | 否   |
| `app.security.user.roles`         | 默认用户角色和权限 | ADMIN    | 否   |

### JWT 配置

| 配置项                       | 说明                  | 默认值           | 必填 |
|------------------------------|-----------------------|------------------|------|
| `app.jwt.enabled`            | 是否启用JWT           | true             | 否   |
| `app.jwt.secret`             | JWT密钥               | defaultSecretKey | 否   |
| `app.jwt.expiration`         | 访问Token过期时间(秒) | 3600             | 否   |
| `app.jwt.refresh-expiration` | 刷新Token过期时间(秒) | 604800           | 否   |

## 权限配置

### 权限字符串支持

本模块支持细粒度的权限控制，使用权限字符串格式，如 `role:add`、`user:delete` 等。

#### 配置示例

```yaml
app:
  security:
    user:
      name: admin
      password: admin123
      # 支持混合配置：角色 + 权限字符串
      roles: ADMIN,USER,role:add,user:delete,menu:view,department:manage
```

#### 权限格式说明

- **角色格式**: `ADMIN`, `USER` - 会自动添加 `ROLE_` 前缀，变成 `ROLE_ADMIN`, `ROLE_USER`
- **权限字符串**: `role:add`, `user:delete` - 直接使用，不添加前缀
- **已带前缀**: `ROLE_ADMIN` - 如果已经包含 `ROLE_` 前缀，直接使用

#### 在代码中使用

```java
@RestController
public class UserController {
    
    @PreAuthorize("hasAuthority('user:delete')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        // 只有拥有 user:delete 权限的用户才能访问
        return ResponseEntity.ok("删除成功");
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/users")
    public ResponseEntity<?> getAllUsers() {
        // 只有 ADMIN 角色才能访问
        return ResponseEntity.ok("用户列表");
    }
}
```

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

## API文档

### 登录接口

**接口地址**: `POST /auth/login`

**请求头**:

```
Content-Type: application/json
```

**请求体**:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**成功响应** (200):

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "refreshExpiresIn": 604800
  }
}
```

**失败响应** (401):

```json
{
  "code": 401,
  "msg": "用户名或密码错误",
  "data": null
}
```

### 受保护资源访问

**请求头**:

```
Authorization: Bearer <jwt-token>
```

**成功响应** (200):

```json
{
  "code": 200,
  "msg": "success",
  "data": "protected resource data"
}
```

**未认证响应** (401):

```json
{
  "code": 401,
  "message": "未认证，请先登录",
  "data": null
}
```

**权限不足响应** (403):

```json
{
  "code": 403,
  "message": "权限不足，拒绝访问",
  "data": null
}
```

### 刷新Token接口

**接口地址**: `POST /auth/refresh`

**请求头**:

```
Content-Type: application/json
```

**请求体**:

```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**成功响应** (200):

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "refreshExpiresIn": 604800
  }
}
```

**失败响应** (401):

```json
{
  "code": 401,
  "msg": "刷新token无效或已过期",
  "data": null
}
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

## 最佳实践

### 安全建议

1. **JWT密钥安全**:
    - JWT密钥长度必须至少256位（32字节）
    - 生产环境请使用强随机密钥替换默认密钥
    - 可以使用 `openssl rand -base64 32` 生成安全的随机密钥
2. **HTTPS**: 生产环境建议使用HTTPS传输
3. **Token过期**: 根据业务需求设置合适的Token过期时间
4. **密码策略**: 使用强密码策略
5. **权限控制**: 合理配置放行路径和权限

### 开发建议

1. **自定义用户服务**: 生产环境建议实现自定义UserDetailsService，避免使用默认用户
2. **角色设计**: 合理设计用户角色，遵循最小权限原则
3. **日志记录**: 启用安全相关的日志记录，便于问题排查
4. **测试覆盖**: 编写完整的认证和授权测试用例
5. **监控告警**: 监控认证失败、权限拒绝等异常情况

### 性能优化

1. **JWT缓存**: 对于频繁访问的用户，可以考虑缓存JWT验证结果
2. **连接池**: 如果使用数据库用户服务，合理配置数据库连接池
3. **异步处理**: 对于非关键的安全日志，可以考虑异步处理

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
       com.chunyuw.security: DEBUG
       com.chunyuw.jwt: DEBUG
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
