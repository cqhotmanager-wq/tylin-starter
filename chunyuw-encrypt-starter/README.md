# chunyuw Encrypt Starter - 加密传输中间件

## 概述

chunyuw Encrypt Starter 是一个基于Spring Boot的加密传输中间件，提供了完整的AES/CBC加密传输解决方案。通过简单的注解配置，即可实现前后端数据的自动加密解密。

## 特性

- 🔐 **AES/CBC加密**: 采用AES-256位加密，CBC模式，随机IV
- 🚀 **自动配置**: 基于Spring Boot自动配置，开箱即用
- 📝 **注解驱动**: 使用`@Encrypted`注解轻松启用加密传输
- 🛡️ **安全防护**: 支持时间戳验证、签名验证，防止重放攻击
- 🔄 **双向加密**: 请求和响应数据自动加密解密
- 📦 **统一格式**: 使用统一的加密请求和响应格式

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.chunyuw.encrypt</groupId>
    <artifactId>chunyuw-encrypt-starter</artifactId>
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

位于`chunyuw-common-starter`中，提供AES加密解密功能：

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

| 配置项                               | 说明               | 默认值   |
|--------------------------------------|--------------------|----------|
| `app.encrypt.enabled`                | 是否启用加密传输   | `true`   |
| `app.encrypt.key`                    | AES加密密钥        | 必填     |
| `app.encrypt.verify-signature`       | 是否验证签名       | `true`   |
| `app.encrypt.verify-timestamp`       | 是否验证时间戳     | `true`   |
| `app.encrypt.timestamp-valid-period` | 时间戳有效期(毫秒) | `300000` |
| `app.encrypt.signature-key`          | 签名密钥           | 必填     |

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

## 异常处理

模块提供了专门的异常类 `EncryptException` 和错误码枚举 `EncryptErrorCode`，用于处理加密相关的错误：

```java
try {
    String decrypted = encryptService.decryptRequest(encryptedRequest);
} catch (EncryptException e) {
    // 处理加密异常
    logger.error("加密处理失败: {}", e.getMessage());
}
```

## 注意事项

1. **密钥管理**: 请妥善保管加密密钥，不要硬编码在代码中
2. **性能影响**: 加密解密会带来一定的性能开销，建议只对敏感接口启用
3. **错误处理**: 加密失败时会抛出异常，请做好异常处理
4. **兼容性**: 确保前后端使用相同的加密算法和参数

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
    com.chunyuw.encrypt: DEBUG
    com.chunyuw.common.util.EncryptUtils: DEBUG
```

## 版本历史

- **1.0-SNAPSHOT**: 初始版本，从 `chunyuw-request-starter` 模块迁移而来

## 依赖

- `chunyuw-common-starter`: 提供加密工具类 `EncryptUtils`
- Spring Boot Web: 提供Web相关功能

## 贡献

欢迎提交Issue和Pull Request来改进这个项目。

## 许可证

本项目采用MIT许可证。

