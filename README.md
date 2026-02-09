# Tylin Starter

一套功能完善的 Spring Boot Starter 集合，提供企业级应用开发所需的各种功能模块，开箱即用，快速构建现代化应用。

## 📋 项目简介

Tylin Starter 是一个基于 Spring Boot 3.x 的多模块 Starter 集合，旨在为 Java 企业级应用开发提供一站式解决方案。所有模块都遵循 Spring Boot 自动配置规范，支持零配置启动，同时提供丰富的配置选项以满足不同业务需求。

## ✨ 核心特性

- 🚀 **开箱即用**：所有模块都支持 Spring Boot 自动配置，无需复杂配置即可使用
- 📦 **模块化设计**：按功能划分模块，可按需引入，避免依赖冗余
- 🔧 **灵活配置**：提供丰富的配置选项，支持通过配置文件自定义行为
- 🛡️ **生产就绪**：经过充分测试，可直接用于生产环境
- 📚 **完整文档**：每个模块都提供详细的 README 文档和使用示例
- 🔒 **安全可靠**：内置安全认证、数据加密、权限控制等功能

## 📦 模块列表

| 模块 | 功能描述 | 版本 |
|------|---------|------|
| **tylin-common-starter** | 通用工具类模块，提供字符串、日期、文件、加密、Excel等常用工具 | 1.0-SNAPSHOT |
| **tylin-data-starter** | 数据源管理模块，支持动态数据源切换、多数据源配置、分表路由等 | 1.0-SNAPSHOT |
| **tylin-security-starter** | 安全认证模块，基于 Spring Security 和 JWT 的完整认证解决方案 | 1.0-SNAPSHOT |
| **tylin-jwt-starter** | JWT Token 管理模块，提供 Token 生成、验证、刷新等功能 | 1.0-SNAPSHOT |
| **tylin-redis-starter** | Redis 工具模块，提供缓存穿透、击穿、雪崩的完整解决方案 | 1.0-SNAPSHOT |
| **tylin-elastic-starter** | Elasticsearch 集成模块，提供便捷的搜索功能 | 1.0-SNAPSHOT |
| **tylin-oss-starter** | 对象存储模块，支持多种云存储服务 | 1.0-SNAPSHOT |
| **tylin-doc-starter** | API 文档模块，基于 Swagger 的自动文档生成 | 1.0-SNAPSHOT |
| **tylin-http-starter** | HTTP 客户端模块，提供便捷的 HTTP 请求工具 | 1.0-SNAPSHOT |
| **tylin-request-starter** | 请求处理模块，提供请求日志、参数校验等功能 | 1.0-SNAPSHOT |
| **tylin-encrypt-starter** | 数据加密模块，提供敏感数据加密解密功能 | 1.0-SNAPSHOT |
| **tylin-scheduler-starter** | 任务调度模块，提供定时任务管理功能 | 1.0-SNAPSHOT |
| **tylin-ws-starter** | WebSocket 模块，提供实时通信功能 | 1.0-SNAPSHOT |
| **tylin-sse-starter** | Server-Sent Events 模块，支持服务端推送 | 1.0-SNAPSHOT |
| **tylin-workflow-starter** | 工作流模块，提供流程引擎功能 | 1.0-SNAPSHOT |
| **tylin-eventbus-starter** | 事件总线模块，提供事件发布订阅功能 | 1.0-SNAPSHOT |
| **tylin-executor-starter** | 线程池管理模块，提供异步任务执行功能 | 1.0-SNAPSHOT |

## 🚀 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- Spring Boot 3.2.0+

### 安装方式

#### 方式一：克隆项目（开发模式）

```bash
git clone https://github.com/your-org/tylin-starter.git
cd tylin-starter
mvn clean install
```

#### 方式二：添加依赖（使用模式）

在项目的 `pom.xml` 中添加需要的模块依赖：

```xml
<dependency>
    <groupId>com.tylin.common</groupId>
    <artifactId>tylin-common-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>

<dependency>
    <groupId>com.tylin.data</groupId>
    <artifactId>tylin-data-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>

<!-- 按需添加其他模块 -->
```

### 基础配置

在 `application.yml` 中添加基础配置：

```yaml
spring:
  application:
    name: your-application-name
  profiles:
    active: dev

# 各模块的具体配置请参考对应模块的 README 文档
```

## 📚 模块详细说明

### tylin-common-starter

通用工具类模块，提供常用的工具类和基础功能。

**主要功能：**
- 字符串、日期、文件等工具类
- 异常处理和全局异常处理器
- 敏感数据脱敏和加密
- Excel 导入导出
- JSON 处理
- 图片视频处理

**快速使用：**
```java
import com.tylin.common.util.StringUtils;
import com.tylin.common.util.DateUtils;

// 字符串工具
boolean isEmpty = StringUtils.isEmpty("");

// 日期工具
Date now = DateUtils.getNowDate();
```

**详细文档：** [tylin-common-starter/README.md](tylin-common-starter/README.md)

### tylin-data-starter

数据源管理模块，基于 MyBatis-Plus 实现。

**主要功能：**
- 动态数据源切换
- 多数据源配置
- 基础实体类和树形实体类
- 数据权限控制
- 分表路由和跨表查询
- 自动填充和逻辑删除

**快速使用：**
```java
@Service
public class UserService {
    
    @DS("ds1")  // 切换到指定数据源
    public List<User> getUsers() {
        return userMapper.selectList(null);
    }
}
```

**详细文档：** [tylin-data-starter/README.md](tylin-data-starter/README.md)

### tylin-security-starter

安全认证模块，基于 Spring Security 和 JWT。

**主要功能：**
- JWT Token 认证
- 刷新 Token 机制
- JSON 格式错误响应
- 自动配置和灵活配置
- RESTful API 支持

**快速使用：**
```yaml
app:
  security:
    jwt:
      secret: your-secret-key
      expiration: 3600
      refresh-expiration: 86400
```

**详细文档：** [tylin-security-starter/README.md](tylin-security-starter/README.md)

### tylin-redis-starter

Redis 工具模块，提供完整的缓存解决方案。

**主要功能：**
- 缓存穿透、击穿、雪崩防护
- 分布式锁
- Redis 工具类
- JSON 序列化
- 配置驱动

**快速使用：**
```java
@Autowired
private RedisUtil redisUtil;

public void cacheData(String key, Object value) {
    redisUtil.set(key, value, 3600);
}
```

**详细文档：** [tylin-redis-starter/README.md](tylin-redis-starter/README.md)

### tylin-elastic-starter

Elasticsearch 集成模块。

**主要功能：**
- Elasticsearch 客户端封装
- 便捷的搜索 API
- 自动配置
- 健康检查

**详细文档：** [tylin-elastic-starter/README.md](tylin-elastic-starter/README.md)

### tylin-doc-starter

API 文档模块，基于 Swagger。

**主要功能：**
- 自动生成 API 文档
- Swagger UI 界面
- 丰富的配置选项
- 零配置启动

**详细文档：** [tylin-doc-starter/README.md](tylin-doc-starter/README.md)

### 其他模块

更多模块的详细说明请参考各模块目录下的 README.md 文件。

## 🛠️ 技术栈

- **Java**: 21
- **Spring Boot**: 3.2.0
- **Spring Security**: 6.x
- **MyBatis-Plus**: 3.5.5
- **Redis**: Lettuce
- **Elasticsearch**: 8.x
- **Maven**: 3.6+

## 📁 项目结构

```
tylin-starter/
├── tylin-common-starter/          # 通用工具模块
├── tylin-data-starter/            # 数据源管理模块
├── tylin-security-starter/        # 安全认证模块
├── tylin-jwt-starter/             # JWT 模块
├── tylin-redis-starter/           # Redis 模块
├── tylin-elastic-starter/         # Elasticsearch 模块
├── tylin-oss-starter/             # 对象存储模块
├── tylin-doc-starter/             # API 文档模块
├── tylin-http-starter/            # HTTP 客户端模块
├── tylin-request-starter/         # 请求处理模块
├── tylin-encrypt-starter/         # 数据加密模块
├── tylin-scheduler-starter/       # 任务调度模块
├── tylin-ws-starter/              # WebSocket 模块
├── tylin-sse-starter/             # SSE 模块
├── tylin-workflow-starter/        # 工作流模块
├── tylin-eventbus-starter/        # 事件总线模块
├── tylin-executor-starter/        # 线程池管理模块
├── pom.xml                        # 父 POM
└── README.md                      # 项目说明文档
```

## 🔧 配置说明

### 通用配置

所有模块都支持通过 `application.yml` 进行配置，配置项通常以 `app.{module-name}` 开头。

### 模块配置示例

```yaml
# 数据源配置
spring:
  datasource:
    ds1:
      url: jdbc:mysql://localhost:3306/db1
      username: root
      password: password

app:
  datasource:
    active: ds1

# Redis 配置
spring:
  redis:
    host: localhost
    port: 6379

app:
  redis:
    enabled: true
    default-expire-time: 3600

# 安全配置
app:
  security:
    jwt:
      secret: your-secret-key
      expiration: 3600
```

更多配置选项请参考各模块的 README 文档。

## 📖 使用示例

### 示例 1：使用通用工具类

```java
import com.tylin.common.util.StringUtils;
import com.tylin.common.util.DateUtils;

@Service
public class ExampleService {
    
    public void example() {
        // 字符串工具
        String result = StringUtils.format("Hello {}", "World");
        
        // 日期工具
        Date now = DateUtils.getNowDate();
    }
}
```

### 示例 2：使用数据源切换

```java
@Service
public class DataService {
    
    @Autowired
    private UserMapper userMapper;
    
    @DS("ds1")
    public List<User> getUsersFromDs1() {
        return userMapper.selectList(null);
    }
    
    @DS("ds2")
    public List<User> getUsersFromDs2() {
        return userMapper.selectList(null);
    }
}
```

### 示例 3：使用 Redis 缓存

```java
@Service
public class CacheService {
    
    @Autowired
    private RedisUtil redisUtil;
    
    public void cacheUser(Long userId, User user) {
        redisUtil.set("user:" + userId, user, 3600);
    }
    
    public User getUser(Long userId) {
        return redisUtil.get("user:" + userId, User.class);
    }
}
```

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

### 代码规范

- 遵循 Java 编码规范
- 使用 4 个空格缩进
- 编写单元测试
- 更新相关文档

## 📝 版本历史

### v1.0-SNAPSHOT (当前版本)

- 初始版本发布
- 包含 17 个功能模块
- 支持 Spring Boot 3.2.0
- 支持 JDK 21

## 📄 许可证

本项目采用 [MIT License](LICENSE) 许可证。

## 🙏 致谢

感谢所有为这个项目做出贡献的开发者！

## 📮 联系方式

如有问题或建议，请通过以下方式联系：

- 提交 Issue: [GitHub Issues](https://github.com/your-org/tylin-starter/issues)
- 邮箱: your-email@example.com

## 🔗 相关链接

- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [MyBatis-Plus 官方文档](https://baomidou.com/)
- [Spring Security 官方文档](https://spring.io/projects/spring-security)

---

**注意：** 本项目仍在积极开发中，API 可能会发生变化。建议在生产环境使用前仔细测试。
