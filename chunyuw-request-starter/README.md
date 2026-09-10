# chunyuw Request Starter - 防重复提交中间件

## 概述

chunyuw Request Starter 是一个基于Spring Boot的防重复提交中间件，提供了智能的请求重复提交防护功能。通过简单的注解配置，即可实现请求防重复提交保护。

## 特性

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
    <groupId>com.chunyuw.request</groupId>
    <artifactId>chunyuw-request-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置防重复提交

```yaml
app:
  duplicate-submit:
    default-expire-time: 10          # 默认重复提交检查时间窗口（秒）
    max-body-size: 10485760          # 最大请求体大小（字节），默认10MB
    key-prefix: "duplicate:submit:"   # 存储键前缀
    include-user-info: false         # 是否包含用户信息到指纹中
    userId-header: "X-User-Id"        # 用户ID请求头名称
    only-check-write-methods: true    # 是否只检查写操作（POST、PUT、DELETE等）
    check-methods:                    # 需要检查的HTTP方法
      - POST
    exclude-paths:                    # 排除的路径（支持通配符）
      - "/api/public/**"
      - "/actuator/**"
    include-paths: []                 # 包含的路径（为空时表示检查所有路径）
```

### 3. 使用注解

```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @PostMapping("/create")
    @DuplicateSubmit(
        expireTime = 15,              // 15秒内不允许重复提交
        message = "操作过于频繁，请稍后重试",
        includeUserInfo = false       // 不包含用户信息
    )
    public ApiResponse<User> createUser(@RequestBody UserDTO userDTO) {
        // 业务逻辑
        return ApiResponse.success(user);
    }
    
    @PutMapping("/update")
    @DuplicateSubmit(
        expireTime = 30,
        includeUserInfo = true        // 包含用户信息，相同用户的不同请求也会被认为是重复提交
    )
    public ApiResponse<User> updateUser(@RequestBody UserDTO userDTO) {
        // 业务逻辑
        return ApiResponse.success(user);
    }
}
```

## 工作原理

1. **请求拦截**: 过滤器拦截所有符合条件的HTTP请求
2. **请求体缓存**: 将请求体读取到内存中，支持重复读取
3. **指纹生成**: 基于请求方法、URI、查询参数、请求头、请求体生成唯一指纹
4. **重复检查**: 检查内存缓存中是否存在该指纹
5. **结果处理**:
    - 如果存在，返回409冲突错误
    - 如果不存在，将指纹存入内存缓存并设置过期时间，继续处理请求
6. **自动清理**: 定时清理过期的指纹记录，防止内存泄漏

## 请求指纹生成规则

指纹包含以下信息：

- 请求方法（GET、POST等）
- 请求URI（不包含查询参数）
- 查询参数（已排序）
- 关键请求头（Content-Type、Authorization等）
- 请求体（对于大请求体，只使用前1KB + 总长度）

## 大请求体处理

- 默认最大请求体大小为10MB，可通过配置修改
- 超过最大大小的请求将返回413错误
- 对于大请求体，指纹生成时会智能处理，避免内存溢出

## 注意事项

1. **内存存储**: 使用内存缓存存储指纹，无需额外依赖，开箱即用
2. **性能考虑**: 内存存储性能最优，无网络开销
3. **内存使用**: 大请求体会占用内存，建议合理设置`max-body-size`
4. **时间窗口**: 根据业务需求设置合适的`expire-time`，过短可能误判，过长可能影响用户体验
5. **单机部署**: 适合单机部署，多实例间不共享缓存（每个实例独立检查）
6. **自动清理**: 定时清理过期条目，防止内存泄漏

## 故障排除

### 常见问题

**Q: 如何调试防重复提交功能？**
A: 可以在配置文件中启用DEBUG日志：

```yaml
logging:
  level:
    com.chunyuw.request: DEBUG
```

## 版本历史

- **1.0-SNAPSHOT**: 初始版本，支持防重复提交功能

## 相关模块

- **加密传输功能**: 已迁移到 `chunyuw-encrypt-starter` 模块，如需使用加密传输功能，请参考该模块的文档。

## 贡献

欢迎提交Issue和Pull Request来改进这个项目。

## 许可证

本项目采用MIT许可证。
