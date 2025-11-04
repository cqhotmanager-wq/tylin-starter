# Tylin Request Starter - 加密传输和防重复提交中间件

## 概述

Tylin Request Starter 是一个基于Spring Boot的加密传输和防重复提交中间件，提供了完整的AES/CBC加密传输解决方案和智能的请求重复提交防护功能。通过简单的注解配置，即可实现前后端数据的自动加密解密和防重复提交保护。

## 特性

### 加密传输
- 🔐 **AES/CBC加密**: 采用AES-256位加密，CBC模式，随机IV
- 🚀 **自动配置**: 基于Spring Boot自动配置，开箱即用
- 📝 **注解驱动**: 使用`@Encrypted`注解轻松启用加密传输
- 🛡️ **安全防护**: 支持时间戳验证、签名验证，防止重放攻击
- 🔄 **双向加密**: 请求和响应数据自动加密解密
- 📦 **统一格式**: 使用`ApiResponse`统一返回格式

### 防重复提交
- 🔒 **智能指纹**: 自动从请求本身生成唯一指纹，无需前端传token
- 🚀 **过滤器实现**: 基于Servlet过滤器，在请求处理前拦截
- 💾 **内存存储**: 使用内存缓存，无需额外依赖，开箱即用
- 📏 **大请求体处理**: 智能处理大请求体，防止内存溢出
- 🎯 **灵活配置**: 支持路径排除、方法过滤、时间窗口配置
- 📝 **注解支持**: 支持方法级别和类级别的注解控制

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.tylin.request</groupId>
    <artifactId>tylin-request-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置加密参数

```yaml
app:
  encrypt:
    enabled: true
    key: "your-base64-encoded-aes-256-key"
    verify-signature: true
    verify-timestamp: true
    timestamp-valid-period: 300000
    signature-key: "your-signature-secret-key"
```

### 3. 使用注解

```java
@RestController
@RequestMapping("/api")
@Encrypted  // 类级别注解，所有方法都启用加密
public class UserController {
    
    @PostMapping("/login")
    public ApiResponse<String> login(@RequestBody UserLoginDTO loginDTO) {
        // 参数会自动解密为UserLoginDTO对象
        // 返回值会自动加密
        return ApiResponse.success("登录成功");
    }
}
```

## 核心组件

### 1. 加密工具类 (EncryptUtils)

位于`tylin-common-starter`中，提供AES加密解密功能：

```java
// 生成密钥
String key = EncryptUtils.generateKey();

// 生成IV
String iv = EncryptUtils.generateIV();

// 加密
String encrypted = EncryptUtils.encrypt(plaintext, key, iv);

// 解密
String decrypted = EncryptUtils.decrypt(encrypted, key, iv);
```

### 2. 加密注解 (@Encrypted)

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Encrypted {
    boolean enabled() default true;
    String keyConfig() default "app.encrypt.key";
    boolean verifySignature() default true;
    boolean verifyTimestamp() default true;
    long timestampValidPeriod() default 300000L;
}
```

### 3. 加密请求DTO (EncryptedRequest)

```java
public class EncryptedRequest {
    private String iv;           // 初始化向量
    private String data;         // 加密数据
    private Long timestamp;      // 时间戳
    private String nonce;        // 随机数
    private String signature;    // 签名
}
```

### 4. 加密响应DTO (EncryptedResponse)

```java
public class EncryptedResponse {
    private String iv;           // 初始化向量
    private String data;         // 加密数据
    private Long timestamp;      // 时间戳
    private String nonce;        // 随机数
    private String signature;    // 签名
}
```

## 使用示例

### 1. 基本用法

```java
@RestController
@Encrypted
public class ExampleController {
    
    @PostMapping("/user")
    public ApiResponse<UserDTO> createUser(@RequestBody UserDTO userDTO) {
        // userDTO参数会自动解密
        // 返回值会自动加密
        return ApiResponse.success(userDTO);
    }
}
```

### 2. 方法级别注解

```java
@RestController
public class ExampleController {
    
    @PostMapping("/user")
    @Encrypted  // 只对特定方法启用加密
    public ApiResponse<UserDTO> createUser(@RequestBody UserDTO userDTO) {
        return ApiResponse.success(userDTO);
    }
    
    @GetMapping("/public")
    public String publicInfo() {
        // 这个方法不使用加密
        return "公开信息";
    }
}
```

### 3. 自定义配置

```java
@PostMapping("/user")
@Encrypted(
    keyConfig = "custom.encrypt.key",
    verifySignature = false,
    timestampValidPeriod = 600000L
)
public ApiResponse<UserDTO> createUser(@RequestBody UserDTO userDTO) {
    return ApiResponse.success(userDTO);
}
```

## 前端集成

### 1. 请求加密

```javascript
// 前端加密示例
async function sendEncryptedRequest(url, data) {
    const key = 'your-aes-key';
    const iv = generateRandomIV();
    
    // 加密数据
    const encryptedData = await encryptAES(data, key, iv);
    
    // 构建请求
    const request = {
        iv: iv,
        data: encryptedData,
        timestamp: Date.now(),
        nonce: generateNonce(),
        signature: generateSignature(encryptedData, iv, timestamp, nonce)
    };
    
    // 发送请求
    const response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(request)
    });
    
    return response.json();
}
```

### 2. 响应解密

```javascript
// 前端解密示例
async function decryptResponse(encryptedResponse) {
    const key = 'your-aes-key';
    const { iv, data } = encryptedResponse;
    
    // 解密数据
    const decryptedData = await decryptAES(data, key, iv);
    
    return JSON.parse(decryptedData);
}
```

## 配置说明

### 1. 加密配置

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `app.encrypt.enabled` | 是否启用加密传输 | `true` |
| `app.encrypt.key` | AES加密密钥 | 必填 |
| `app.encrypt.verify-signature` | 是否验证签名 | `true` |
| `app.encrypt.verify-timestamp` | 是否验证时间戳 | `true` |
| `app.encrypt.timestamp-valid-period` | 时间戳有效期(毫秒) | `300000` |
| `app.encrypt.signature-key` | 签名密钥 | 必填 |

### 2. 密钥生成

```java
// 生成AES密钥
String aesKey = EncryptUtils.generateKey();
System.out.println("AES Key: " + aesKey);

// 生成随机IV
String iv = EncryptUtils.generateIV();
System.out.println("IV: " + iv);
```

## 安全特性

### 1. 防重放攻击

- 时间戳验证：请求必须在有效时间窗口内
- 随机数验证：每次请求使用唯一的随机数

### 2. 数据完整性

- SHA-256签名：验证数据在传输过程中未被篡改
- 签名包含：加密数据、IV、时间戳、随机数、密钥

### 3. 加密强度

- AES-256位加密：提供高强度的对称加密
- CBC模式：使用随机IV确保相同明文产生不同密文
- PKCS5Padding：标准的填充方式

## 防重复提交功能

### 1. 配置防重复提交

```yaml
app:
  duplicate-submit:
    enabled: true                    # 是否启用防重复提交
    default-expire-time: 10          # 默认重复提交检查时间窗口（秒）
    max-body-size: 10485760          # 最大请求体大小（字节），默认10MB
    key-prefix: "duplicate:submit:"   # 存储键前缀
    include-user-info: false         # 是否包含用户信息到指纹中
    userId-header: "X-User-Id"        # 用户ID请求头名称
    only-check-write-methods: true    # 是否只检查写操作（POST、PUT、DELETE等）
    check-methods:                    # 需要检查的HTTP方法
      - POST
      - PUT
      - DELETE
      - PATCH
    exclude-paths:                    # 排除的路径（支持通配符）
      - "/api/public/**"
      - "/actuator/**"
    include-paths: []                 # 包含的路径（为空时表示检查所有路径）
```

### 2. 使用注解

```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @PostMapping("/create")
    @PreventDuplicateSubmit(
        expireTime = 15,              // 15秒内不允许重复提交
        message = "操作过于频繁，请稍后重试",
        includeUserInfo = false       // 不包含用户信息
    )
    public ApiResponse<User> createUser(@RequestBody UserDTO userDTO) {
        // 业务逻辑
        return ApiResponse.success(user);
    }
    
    @PutMapping("/update")
    @PreventDuplicateSubmit(
        expireTime = 30,
        includeUserInfo = true        // 包含用户信息，相同用户的不同请求也会被认为是重复提交
    )
    public ApiResponse<User> updateUser(@RequestBody UserDTO userDTO) {
        // 业务逻辑
        return ApiResponse.success(user);
    }
}
```

### 3. 工作原理

1. **请求拦截**: 过滤器拦截所有符合条件的HTTP请求
2. **请求体缓存**: 将请求体读取到内存中，支持重复读取
3. **指纹生成**: 基于请求方法、URI、查询参数、请求头、请求体生成唯一指纹
4. **重复检查**: 检查内存缓存中是否存在该指纹
5. **结果处理**: 
   - 如果存在，返回409冲突错误
   - 如果不存在，将指纹存入内存缓存并设置过期时间，继续处理请求
6. **自动清理**: 定时清理过期的指纹记录，防止内存泄漏

### 4. 请求指纹生成规则

指纹包含以下信息：
- 请求方法（GET、POST等）
- 请求URI（不包含查询参数）
- 查询参数（已排序）
- 关键请求头（Content-Type、Authorization等）
- 请求体（对于大请求体，只使用前1KB + 总长度）

### 5. 大请求体处理

- 默认最大请求体大小为10MB，可通过配置修改
- 超过最大大小的请求将返回413错误
- 对于大请求体，指纹生成时会智能处理，避免内存溢出

### 6. 工作原理

1. **请求拦截**: 过滤器拦截所有符合条件的HTTP请求
2. **请求体缓存**: 将请求体读取到内存中，支持重复读取
3. **指纹生成**: 基于请求方法、URI、查询参数、请求头、请求体生成唯一指纹
4. **重复检查**: 检查内存缓存中是否存在该指纹
5. **结果处理**: 
   - 如果存在，返回409冲突错误
   - 如果不存在，将指纹存入内存缓存并设置过期时间，继续处理请求
6. **自动清理**: 定时清理过期的指纹记录，防止内存泄漏

## 注意事项

### 加密传输
1. **密钥管理**: 请妥善保管加密密钥，不要硬编码在代码中
2. **性能影响**: 加密解密会带来一定的性能开销，建议只对敏感接口启用
3. **错误处理**: 加密失败时会抛出异常，请做好异常处理
4. **兼容性**: 确保前后端使用相同的加密算法和参数

### 防重复提交
1. **内存存储**: 使用内存缓存存储指纹，无需额外依赖，开箱即用
2. **性能考虑**: 内存存储性能最优，无网络开销
3. **内存使用**: 大请求体会占用内存，建议合理设置`max-body-size`
4. **时间窗口**: 根据业务需求设置合适的`expire-time`，过短可能误判，过长可能影响用户体验
5. **单机部署**: 适合单机部署，多实例间不共享缓存（每个实例独立检查）
6. **自动清理**: 定时清理过期条目，防止内存泄漏

## 故障排除

### 1. 常见问题

**Q: 解密失败怎么办？**
A: 检查密钥、IV是否正确，确保前后端使用相同的加密参数

**Q: 签名验证失败？**
A: 检查签名密钥配置，确保前后端签名算法一致

**Q: 时间戳验证失败？**
A: 检查系统时间是否同步，调整时间戳有效期配置

### 2. 调试模式

```yaml
logging:
  level:
    com.tylin.request: DEBUG
    com.tylin.common.util.EncryptUtils: DEBUG
```

## 版本历史

- **1.0-SNAPSHOT**: 初始版本，支持基本的加密传输功能

## 贡献

欢迎提交Issue和Pull Request来改进这个项目。

## 许可证

本项目采用MIT许可证。
