# chunyuw JWT Starter

## 项目简介

`chunyuw-jwt-starter` 是一个基于 Spring Boot 和 Spring Security 的 JWT（JSON Web Token）认证组件，提供了完整的 JWT
令牌生成、验证和认证功能。该组件基于 JJWT 库实现，支持 HMAC-SHA256 签名算法，是构建无状态认证系统的重要基础设施。

## 核心特性

- **JWT 令牌生成**：支持生成包含用户信息和角色的 JWT 令牌
- **令牌验证**：提供完整的 JWT 令牌验证和解析功能
- **Spring Security 集成**：无缝集成 Spring Security，支持基于 JWT 的认证
- **自动配置**：基于 Spring Boot 自动配置，开箱即用
- **角色支持**：支持在 JWT 令牌中嵌入用户角色信息
- **安全过滤**：提供 JWT 认证过滤器，自动处理请求认证
- **灵活配置**：支持通过配置文件自定义密钥和过期时间

## 架构设计

### 核心组件

1. **JwtTokenProvider** - JWT 令牌提供者，负责令牌的生成、解析和验证
2. **JwtAuthenticationFilter** - JWT 认证过滤器，集成 Spring Security
3. **JwtAutoConfiguration** - 自动配置类，负责创建和配置 JWT 相关 Bean
4. **JwtProperties** - 配置属性类，定义所有可配置的参数

### 功能模块

| 功能模块 | 方法                          | 说明                              |
|----------|-------------------------------|-----------------------------------|
| 令牌生成 | `generateToken()`             | 生成包含用户信息和角色的 JWT 令牌 |
| 令牌解析 | `getUsername()`、`getRoles()` | 从令牌中提取用户信息和角色        |
| 令牌验证 | `validateToken()`             | 验证令牌的有效性和完整性          |
| 认证过滤 | `doFilterInternal()`          | 自动处理请求的 JWT 认证           |

## 快速开始

### 1. 添加依赖

在你的 Spring Boot 项目中添加以下依赖：

```xml
<dependency>
    <groupId>com.chunyuw.jwt</groupId>
    <artifactId>chunyuw-jwt-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置文件

在 `application.yml` 中配置 JWT：

```yaml
app:
  jwt:
    enabled: true
    secret: my-super-secret-key-123456789012345678901234567890
    expiration: 7200  # 2小时，单位：秒
```

### 3. 基本使用

注入 `JwtTokenProvider` 并开始使用：

```java
@Service
public class AuthService {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    public String generateToken(String username, List<String> roles) {
        return jwtTokenProvider.generateToken(username, roles);
    }
    
    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }
    
    public String getUsername(String token) {
        return jwtTokenProvider.getUsername(token);
    }
}
```

## 详细使用指南

### JWT 令牌生成

#### 基本令牌生成

```java
@Service
public class UserAuthService {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    public String login(String username, String password) {
        // 验证用户凭据
        User user = userService.authenticate(username, password);
        if (user != null) {
            // 获取用户角色
            List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());
            
            // 生成 JWT 令牌
            return jwtTokenProvider.generateToken(username, roles);
        }
        throw new AuthenticationException("用户名或密码错误");
    }
}
```

#### 带自定义声明的令牌生成

```java
public String generateTokenWithClaims(String username, List<String> roles, Map<String, Object> customClaims) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + jwtProperties.getExpiration() * 1000);
    
    JwtBuilder builder = Jwts.builder()
        .setSubject(username)
        .claim("roles", roles)
        .setIssuedAt(now)
        .setExpiration(expiryDate);
    
    // 添加自定义声明
    if (customClaims != null) {
        customClaims.forEach(builder::claim);
    }
    
    return builder.signWith(key, SignatureAlgorithm.HS256)
        .compact();
}
```

### JWT 令牌验证

#### 令牌验证和解析

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestBody TokenRequest request) {
        String token = request.getToken();
        
        if (jwtTokenProvider.validateToken(token)) {
            String username = jwtTokenProvider.getUsername(token);
            List<String> roles = jwtTokenProvider.getRoles(token);
            
            TokenInfo tokenInfo = new TokenInfo(username, roles);
            return ResponseEntity.ok(tokenInfo);
        }
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body("无效的令牌");
    }
}
```

### Spring Security 集成

#### 配置 Spring Security

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            .and()
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

#### 受保护的端点

```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @GetMapping("/profile")
    public ResponseEntity<UserProfile> getUserProfile(Authentication authentication) {
        String username = authentication.getName();
        UserProfile profile = userService.getUserProfile(username);
        return ResponseEntity.ok(profile);
    }
    
    @GetMapping("/admin-only")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> adminOnly() {
        return ResponseEntity.ok("只有管理员可以访问");
    }
}
```

## 配置说明

### 配置属性

| 属性                 | 类型    | 默认值           | 说明               |
|----------------------|---------|------------------|--------------------|
| `app.jwt.enabled`    | boolean | true             | 是否启用 JWT 模块  |
| `app.jwt.secret`     | string  | defaultSecretKey | JWT 签名密钥       |
| `app.jwt.expiration` | long    | 3600             | 令牌过期时间（秒） |

### 环境变量配置

支持通过环境变量进行配置：

```bash
export APP_JWT_SECRET=my-super-secret-key-123456789012345678901234567890
export APP_JWT_EXPIRATION=7200
export APP_JWT_ENABLED=true
```

### 安全建议

1. **密钥管理**
    - 使用足够长的密钥（至少 256 位）
    - 定期轮换密钥
    - 使用环境变量或密钥管理服务存储密钥

2. **过期时间设置**
    - 根据业务需求设置合理的过期时间
    - 考虑实现刷新令牌机制
    - 敏感操作使用较短的过期时间

## 使用示例

### 完整示例：用户认证系统

#### 1. 定义数据模型

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {
    private String username;
    private String password;
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private List<String> roles;
    private long expiresIn;
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenRequest {
    private String token;
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenInfo {
    private String username;
    private List<String> roles;
}
```

#### 2. 创建认证服务

```java
@Service
public class AuthenticationService {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public LoginResponse login(LoginRequest request) {
        // 验证用户凭据
        User user = userService.findByUsername(request.getUsername());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationException("用户名或密码错误");
        }
        
        // 获取用户角色
        List<String> roles = user.getRoles().stream()
            .map(Role::getName)
            .collect(Collectors.toList());
        
        // 生成 JWT 令牌
        String token = jwtTokenProvider.generateToken(user.getUsername(), roles);
        
        return new LoginResponse(
            token,
            user.getUsername(),
            roles,
            jwtProperties.getExpiration()
        );
    }
    
    public TokenInfo validateToken(String token) {
        if (!jwtTokenProvider.validateToken(token)) {
            throw new AuthenticationException("无效的令牌");
        }
        
        String username = jwtTokenProvider.getUsername(token);
        List<String> roles = jwtTokenProvider.getRoles(token);
        
        return new TokenInfo(username, roles);
    }
    
    public String refreshToken(String token) {
        if (!jwtTokenProvider.validateToken(token)) {
            throw new AuthenticationException("无效的令牌");
        }
        
        String username = jwtTokenProvider.getUsername(token);
        List<String> roles = jwtTokenProvider.getRoles(token);
        
        return jwtTokenProvider.generateToken(username, roles);
    }
}
```

#### 3. 创建认证控制器

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationService authService;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    @PostMapping("/validate")
    public ResponseEntity<TokenInfo> validateToken(@RequestBody TokenRequest request) {
        try {
            TokenInfo tokenInfo = authService.validateToken(request.getToken());
            return ResponseEntity.ok(tokenInfo);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refreshToken(@RequestBody TokenRequest request) {
        try {
            String newToken = authService.refreshToken(request.getToken());
            Map<String, String> response = new HashMap<>();
            response.put("token", newToken);
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
```

#### 4. 创建受保护的资源控制器

```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/profile")
    public ResponseEntity<UserProfile> getUserProfile(Authentication authentication) {
        String username = authentication.getName();
        UserProfile profile = userService.getUserProfile(username);
        return ResponseEntity.ok(profile);
    }
    
    @PutMapping("/profile")
    public ResponseEntity<UserProfile> updateUserProfile(
            @RequestBody UserProfileUpdateRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        UserProfile updatedProfile = userService.updateUserProfile(username, request);
        return ResponseEntity.ok(updatedProfile);
    }
    
    @GetMapping("/admin-only")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> adminOnly() {
        return ResponseEntity.ok("只有管理员可以访问此资源");
    }
}
```

## 最佳实践

### 1. 密钥管理

```java
@Configuration
public class JwtSecurityConfig {
    
    @Value("${app.jwt.secret}")
    private String jwtSecret;
    
    @PostConstruct
    public void validateSecret() {
        if (jwtSecret.length() < 32) {
            throw new IllegalStateException("JWT 密钥长度必须至少 32 个字符");
        }
        if ("defaultSecretKey".equals(jwtSecret)) {
            throw new IllegalStateException("请修改默认的 JWT 密钥");
        }
    }
}
```

### 2. 令牌刷新机制

```java
@Service
public class TokenRefreshService {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    public String generateRefreshToken(String username) {
        // 生成长期有效的刷新令牌
        String refreshToken = UUID.randomUUID().toString();
        
        // 将刷新令牌存储到 Redis，设置过期时间
        redisTemplate.opsForValue().set(
            "refresh_token:" + username, 
            refreshToken, 
            Duration.ofDays(30)
        );
        
        return refreshToken;
    }
    
    public String refreshAccessToken(String refreshToken, String username) {
        String storedToken = redisTemplate.opsForValue().get("refresh_token:" + username);
        
        if (storedToken != null && storedToken.equals(refreshToken)) {
            // 获取用户角色
            List<String> roles = userService.getUserRoles(username);
            
            // 生成新的访问令牌
            return jwtTokenProvider.generateToken(username, roles);
        }
        
        throw new AuthenticationException("无效的刷新令牌");
    }
}
```

### 3. 令牌黑名单机制

```java
@Service
public class TokenBlacklistService {
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    public void blacklistToken(String token) {
        // 计算令牌的剩余过期时间
        long expirationTime = getTokenExpirationTime(token);
        long currentTime = System.currentTimeMillis();
        long ttl = (expirationTime - currentTime) / 1000;
        
        if (ttl > 0) {
            redisTemplate.opsForValue().set(
                "blacklist:" + token, 
                "true", 
                Duration.ofSeconds(ttl)
            );
        }
    }
    
    public boolean isTokenBlacklisted(String token) {
        return redisTemplate.hasKey("blacklist:" + token);
    }
    
    private long getTokenExpirationTime(String token) {
        try {
            Claims claims = jwtTokenProvider.parseClaims(token);
            return claims.getExpiration().getTime();
        } catch (Exception e) {
            return 0;
        }
    }
}
```

### 4. 自定义认证过滤器

```java
@Component
public class CustomJwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private TokenBlacklistService blacklistService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String header = request.getHeader("Authorization");
        
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            
            // 检查令牌是否在黑名单中
            if (blacklistService.isTokenBlacklisted(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            
            if (jwtTokenProvider.validateToken(token)) {
                String username = jwtTokenProvider.getUsername(token);
                List<String> roles = jwtTokenProvider.getRoles(token);
                
                UsernamePasswordAuthenticationToken auth = 
                    new UsernamePasswordAuthenticationToken(
                        username, 
                        null, 
                        roles.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList())
                    );
                
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

## 故障排除

### 常见问题

1. **令牌验证失败**
    - 检查密钥配置是否正确
    - 确认令牌格式是否正确（Bearer 前缀）
    - 检查令牌是否已过期

2. **Spring Security 集成问题**
    - 确认过滤器顺序配置正确
    - 检查路径匹配规则
    - 验证角色权限配置

3. **密钥安全问题**
    - 确保密钥长度足够（至少 32 字符）
    - 不要使用默认密钥
    - 使用环境变量存储密钥

### 调试技巧

1. **启用详细日志**

```yaml
logging:
  level:
    com.chunyuw.jwt: DEBUG
    org.springframework.security: DEBUG
```

2. **令牌调试工具**

```java
@Component
public class JwtDebugUtil {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    public void debugToken(String token) {
        try {
            String username = jwtTokenProvider.getUsername(token);
            List<String> roles = jwtTokenProvider.getRoles(token);
            
            log.info("令牌调试 - 用户名: {}, 角色: {}", username, roles);
        } catch (Exception e) {
            log.error("令牌解析失败: {}", e.getMessage());
        }
    }
}
```

## 安全考虑

### 1. 密钥安全

- 使用强密钥（至少 256 位）
- 定期轮换密钥
- 使用密钥管理服务

### 2. 令牌安全

- 设置合理的过期时间
- 实现令牌黑名单机制
- 使用 HTTPS 传输令牌

### 3. 存储安全

- 不要在客户端存储敏感信息
- 使用安全的存储机制
- 实现令牌撤销机制

## 版本历史

- **1.0.0** - 初始版本，支持基本的 JWT 认证功能

## 许可证

本项目采用 MIT 许可证，详情请参阅 LICENSE 文件。

## 贡献指南

欢迎提交 Issue 和 Pull Request 来改进本项目。

## 联系方式

如有问题或建议，请联系开发团队。
