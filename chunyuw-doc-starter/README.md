# Chunyuw Doc Starter

Chunyuw Doc Starter 是一个基于 Springdoc OpenAPI 的 API 文档自动配置模块，提供了开箱即用的 OpenAPI 文档生成功能。

## 功能特性

- 🚀 开箱即用，零配置启动
- 📝 自动扫描 API 接口并生成文档
- 🎨 美观的 Swagger UI 界面
- ⚙️ 丰富的配置选项
- 🔧 支持自定义配置
- 📦 支持 Spring Boot 4.0.0 与 JDK 25

## 快速开始

### 1. 添加依赖

在你的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.chunyuw.doc</groupId>
    <artifactId>chunyuw-doc-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置应用

在 `application.yml` 中添加配置：

```yaml
app:
  swagger:
    enabled: true
    title: "My API Documentation"
    description: "我的应用 API 接口文档"
    version: "1.0.0"
    base-package: "com.example.controller"
```

### 3. 访问文档

启动应用后，访问以下地址查看 API 文档：

- Swagger UI: http://localhost:8080/swagger-ui.html
- API JSON: http://localhost:8080/v3/api-docs

## 配置说明

| 配置项                             | 类型    | 默认值                                        | 说明                |
|------------------------------------|---------|-----------------------------------------------|---------------------|
| `app.swagger.enabled`              | boolean | true                                          | 是否启用 Swagger    |
| `app.swagger.title`                | string  | "API Documentation"                           | API 文档标题        |
| `app.swagger.description`          | string  | "API Documentation for chunyuw Application"     | API 文档描述        |
| `app.swagger.version`              | string  | "1.0.0"                                       | API 版本            |
| `app.swagger.contact-name`         | string  | "chunyuw Team"                                  | 联系人姓名          |
| `app.swagger.contact-email`        | string  | "contact@chunyuw.com"                           | 联系人邮箱          |
| `app.swagger.contact-url`          | string  | "https://www.chunyuw.com"                       | 联系人网址          |
| `app.swagger.license`              | string  | "Apache License 2.0"                          | 许可证名称          |
| `app.swagger.license-url`          | string  | "https://www.apache.org/licenses/LICENSE-2.0" | 许可证网址          |
| `app.swagger.terms-of-service-url` | string  | "https://www.chunyuw.com/terms"                 | 服务条款网址        |
| `app.swagger.base-package`         | string  | "com.chunyuw"                                 | 扫描的基础包路径    |
| `app.swagger.path-mapping`         | string  | "/"                                           | 扫描的路径          |
| `app.swagger.ui-enabled`           | boolean | true                                          | 是否启用 Swagger UI |
| `app.swagger.ui-path`              | string  | "/swagger-ui.html"                            | Swagger UI 访问路径 |
| `app.swagger.api-docs-path`        | string  | "/v2/api-docs"                                | API 文档 JSON 路径  |

## 使用示例

### 基本 Controller 示例

```java
@RestController
@RequestMapping("/api/users")
@Api(tags = "用户管理")
public class UserController {

    @GetMapping
    @ApiOperation(value = "获取用户列表", notes = "获取所有用户信息")
    @ApiResponses({
        @ApiResponse(code = 200, message = "成功"),
        @ApiResponse(code = 500, message = "服务器错误")
    })
    public List<User> getUsers() {
        // 实现逻辑
        return userService.getAllUsers();
    }

    @PostMapping
    @ApiOperation(value = "创建用户", notes = "创建新用户")
    public User createUser(@RequestBody @ApiParam("用户信息") User user) {
        // 实现逻辑
        return userService.createUser(user);
    }
}
```

### 实体类示例

```java
@ApiModel(description = "用户信息")
public class User {
    
    @ApiModelProperty(value = "用户ID", example = "1")
    private Long id;
    
    @ApiModelProperty(value = "用户名", required = true, example = "john_doe")
    private String username;
    
    @ApiModelProperty(value = "邮箱", example = "john@example.com")
    private String email;
    
    // getters and setters
}
```

## 高级配置

### 自定义配置类

如果需要更复杂的配置，可以创建自定义配置类：

```java
@Configuration
public class CustomSwaggerConfig {
    
    @Bean
    @Primary
    public Docket customDocket() {
        return new Docket(DocumentationType.SWAGGER_2)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.example"))
                .paths(PathSelectors.ant("/api/**"))
                .build()
                .apiInfo(apiInfo());
    }
    
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("Custom API")
                .description("自定义 API 文档")
                .version("2.0")
                .build();
    }
}
```

### 禁用 Swagger

如果不想启用 Swagger，可以设置：

```yaml
app:
  swagger:
    enabled: false
```

## 注意事项

1. 确保你的 Controller 类在配置的 `base-package` 路径下
2. 使用 `@Tag`、`@Operation`、`@Parameter` 等 OpenAPI 注解来丰富文档内容
3. 生产环境建议禁用 Swagger UI 或添加访问控制
4. 项目最低要求为 Spring Boot 4.0.0 与 JDK 25

## 版本兼容性

- Spring Boot: 4.0.0
- Springdoc OpenAPI: 3.1.0
- Java: 25+

## 许可证

Apache License 2.0
