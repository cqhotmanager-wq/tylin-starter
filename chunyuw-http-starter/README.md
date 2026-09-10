# chunyuw HTTP Starter

## 项目简介

`chunyuw-http-starter` 是一个基于 Spring Boot 的 HTTP 客户端组件，提供了统一、便捷的 HTTP 请求功能。该组件基于 Apache
HttpClient 实现，支持连接池管理、SSL 配置、超时控制等企业级特性，是构建微服务间通信和第三方 API 集成的重要工具。

## 核心特性

- **统一 HTTP 接口**：提供 GET、POST、文件上传、文件下载等常用 HTTP 操作
- **连接池管理**：支持连接复用，提高性能和资源利用率
- **SSL 支持**：支持 HTTPS 连接，可配置 SSL 证书验证策略
- **超时控制**：支持连接超时、读取超时、连接请求超时等配置
- **自动配置**：基于 Spring Boot 自动配置，开箱即用
- **统一响应格式**：使用 `ApiResponse` 统一响应格式，便于错误处理
- **文件操作**：支持文件上传和下载功能
- **灵活配置**：支持通过配置文件自定义各种参数

## 架构设计

### 核心组件

1. **HttpClientUtil** - HTTP 客户端工具类，提供各种 HTTP 操作方法
2. **HttpClientAutoConfiguration** - 自动配置类，负责创建和配置 HTTP 客户端
3. **HttpClientProperties** - 配置属性类，定义所有可配置的参数
4. **CloseableHttpClient** - Apache HttpClient 实例，负责实际的 HTTP 请求

### 功能模块

| 功能模块  | 方法                               | 说明                             |
|-----------|------------------------------------|----------------------------------|
| GET 请求  | `get()`                            | 支持带查询参数的 GET 请求        |
| POST 请求 | `postJson()`、`postForm()`         | 支持 JSON 和表单格式的 POST 请求 |
| 文件操作  | `uploadFile()`、`downloadToFile()` | 支持文件上传和下载               |
| 响应处理  | `executeForString()`               | 统一的响应处理机制               |

## 快速开始

### 1. 添加依赖

在你的 Spring Boot 项目中添加以下依赖：

```xml
<dependency>
    <groupId>com.chunyuw.http</groupId>
    <artifactId>chunyuw-http-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置文件

在 `application.yml` 中配置 HTTP 客户端：

```yaml
app:
  http:
    enabled: true
    # 超时配置（毫秒）
    connect-timeout: 5000
    read-timeout: 10000
    connection-request-timeout: 2000
    # 连接池配置
    max-total: 200
    max-per-route: 50
    # SSL 配置（生产环境建议设为 false）
    trust-all-ssl: false
```

### 3. 基本使用

注入 `HttpClientUtil` 并开始使用：

```java
@Service
public class ApiService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    public void callExternalApi() {
        // GET 请求
        ApiResponse<String> response = httpClient.get("https://api.example.com/users");
        if (response.isSuccess()) {
            System.out.println("响应数据: " + response.getData());
        } else {
            System.err.println("请求失败: " + response.getMessage());
        }
    }
}
```

## 详细使用指南

### GET 请求

#### 简单 GET 请求

```java
@Service
public class UserService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    public ApiResponse<String> getUserInfo(String userId) {
        String url = "https://api.example.com/users/" + userId;
        return httpClient.get(url);
    }
}
```

#### 带查询参数的 GET 请求

```java
public ApiResponse<String> searchUsers(Map<String, String> queryParams) {
    String url = "https://api.example.com/users/search";
    Map<String, String> headers = new HashMap<>();
    headers.put("Authorization", "Bearer " + token);
    
    return httpClient.get(url, queryParams, headers);
}
```

### POST 请求

#### JSON 格式 POST 请求

```java
@Service
public class OrderService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    public ApiResponse<String> createOrder(OrderRequest orderRequest) {
        String url = "https://api.example.com/orders";
        String jsonBody = JSON.marshal(orderRequest);
        
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + token);
        
        return httpClient.postJson(url, jsonBody, headers);
    }
}
```

#### 表单格式 POST 请求

```java
public ApiResponse<String> login(String username, String password) {
    String url = "https://api.example.com/auth/login";
    
    Map<String, String> formData = new HashMap<>();
    formData.put("username", username);
    formData.put("password", password);
    
    Map<String, String> headers = new HashMap<>();
    headers.put("Content-Type", "application/x-www-form-urlencoded");
    
    return httpClient.postForm(url, formData, headers);
}
```

### 文件操作

#### 文件上传

```java
@Service
public class FileService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    public ApiResponse<String> uploadFile(File file, String description) {
        String url = "https://api.example.com/files/upload";
        
        Map<String, String> formFields = new HashMap<>();
        formFields.put("description", description);
        formFields.put("category", "document");
        
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        
        return httpClient.uploadFile(url, formFields, "file", file, headers);
    }
}
```

#### 文件下载

```java
public ApiResponse<File> downloadFile(String fileUrl, String localPath) {
    File targetFile = new File(localPath);
    
    Map<String, String> headers = new HashMap<>();
    headers.put("Authorization", "Bearer " + token);
    
    return httpClient.downloadToFile(fileUrl, headers, targetFile);
}
```

## 配置说明

### 配置属性

| 属性                                  | 类型    | 默认值 | 说明                     |
|---------------------------------------|---------|--------|--------------------------|
| `app.http.enabled`                    | boolean | true   | 是否启用 HTTP 客户端     |
| `app.http.connect-timeout`            | int     | 5000   | 连接超时时间（毫秒）     |
| `app.http.read-timeout`               | int     | 10000  | 读取超时时间（毫秒）     |
| `app.http.connection-request-timeout` | int     | 2000   | 连接请求超时时间（毫秒） |
| `app.http.max-total`                  | int     | 200    | 连接池最大连接数         |
| `app.http.max-per-route`              | int     | 50     | 每个路由最大连接数       |
| `app.http.trust-all-ssl`              | boolean | false  | 是否信任所有 SSL 证书    |

### 环境变量配置

支持通过环境变量进行配置：

```bash
export APP_HTTP_CONNECT_TIMEOUT=10000
export APP_HTTP_READ_TIMEOUT=30000
export APP_HTTP_MAX_TOTAL=500
export APP_HTTP_TRUST_ALL_SSL=true
```

## 使用示例

### 完整示例：第三方 API 集成

#### 1. 定义数据模型

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeatherRequest {
    private String city;
    private String country;
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeatherResponse {
    private String city;
    private String country;
    private double temperature;
    private String description;
    private String humidity;
}
```

#### 2. 创建 API 服务

```java
@Service
public class WeatherApiService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    @Value("${weather.api.key}")
    private String apiKey;
    
    @Value("${weather.api.base-url}")
    private String baseUrl;
    
    public ApiResponse<WeatherResponse> getWeather(String city, String country) {
        // 构建请求 URL
        String url = baseUrl + "/weather";
        
        // 构建查询参数
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("city", city);
        queryParams.put("country", country);
        queryParams.put("appid", apiKey);
        
        // 设置请求头
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        headers.put("User-Agent", "MyApp/1.0");
        
        // 发送 GET 请求
        ApiResponse<String> response = httpClient.get(url, queryParams, headers);
        
        if (response.isSuccess()) {
            try {
                // 解析响应数据
                WeatherResponse weatherData = JSON.unmarshal(response.getData(), WeatherResponse.class);
                return ApiResponse.success(weatherData);
            } catch (Exception e) {
                return ApiResponse.error(HttpStatus.ERROR, "解析响应数据失败: " + e.getMessage());
            }
        }
        
        return ApiResponse.error(response.getCode(), response.getMessage());
    }
    
    public ApiResponse<String> uploadWeatherReport(File reportFile, String description) {
        String url = baseUrl + "/reports/upload";
        
        Map<String, String> formFields = new HashMap<>();
        formFields.put("description", description);
        formFields.put("type", "weather_report");
        
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + apiKey);
        
        return httpClient.uploadFile(url, formFields, "file", reportFile, headers);
    }
}
```

#### 3. 在控制器中使用

```java
@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    
    @Autowired
    private WeatherApiService weatherApiService;
    
    @GetMapping("/current")
    public ApiResponse<WeatherResponse> getCurrentWeather(
            @RequestParam String city,
            @RequestParam String country) {
        return weatherApiService.getWeather(city, country);
    }
    
    @PostMapping("/report")
    public ApiResponse<String> uploadReport(
            @RequestParam MultipartFile file,
            @RequestParam String description) {
        
        try {
            // 将 MultipartFile 转换为 File
            File tempFile = File.createTempFile("weather_report_", ".txt");
            file.transferTo(tempFile);
            
            ApiResponse<String> result = weatherApiService.uploadWeatherReport(tempFile, description);
            
            // 清理临时文件
            tempFile.delete();
            
            return result;
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.ERROR, "文件上传失败: " + e.getMessage());
        }
    }
}
```

## 最佳实践

### 1. 错误处理

```java
@Service
public class RobustApiService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    public ApiResponse<String> callApiWithRetry(String url, int maxRetries) {
        for (int i = 0; i < maxRetries; i++) {
            ApiResponse<String> response = httpClient.get(url);
            
            if (response.isSuccess()) {
                return response;
            }
            
            // 检查是否是可重试的错误
            if (isRetryableError(response.getCode())) {
                try {
                    Thread.sleep(1000 * (i + 1)); // 指数退避
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                continue;
            }
            
            // 不可重试的错误，直接返回
            return response;
        }
        
        return ApiResponse.error(HttpStatus.ERROR, "重试次数已达上限");
    }
    
    private boolean isRetryableError(int statusCode) {
        return statusCode >= 500 || statusCode == 429; // 服务器错误或限流
    }
}
```

### 2. 请求拦截器

```java
@Component
public class ApiRequestInterceptor {
    
    @Autowired
    private TokenService tokenService;
    
    public Map<String, String> buildAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        String token = tokenService.getAccessToken();
        if (token != null) {
            headers.put("Authorization", "Bearer " + token);
        }
        return headers;
    }
    
    public Map<String, String> buildCommonHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", "MyApp/1.0");
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json");
        return headers;
    }
}
```

### 3. 配置管理

```java
@Configuration
@EnableConfigurationProperties(HttpClientProperties.class)
public class HttpClientConfig {
    
    @Bean
    @Primary
    public HttpClientProperties httpClientProperties() {
        HttpClientProperties properties = new HttpClientProperties();
        
        // 根据环境设置不同的配置
        String profile = System.getProperty("spring.profiles.active", "dev");
        if ("prod".equals(profile)) {
            properties.setConnectTimeout(10000);
            properties.setReadTimeout(30000);
            properties.setMaxTotal(500);
            properties.setTrustAllSsl(false);
        } else {
            properties.setConnectTimeout(5000);
            properties.setReadTimeout(10000);
            properties.setMaxTotal(200);
            properties.setTrustAllSsl(true);
        }
        
        return properties;
    }
}
```

### 4. 监控和日志

```java
@Service
public class MonitoredApiService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    private static final Logger logger = LoggerFactory.getLogger(MonitoredApiService.class);
    
    public ApiResponse<String> callApiWithMonitoring(String url) {
        long startTime = System.currentTimeMillis();
        
        try {
            ApiResponse<String> response = httpClient.get(url);
            
            long duration = System.currentTimeMillis() - startTime;
            
            if (response.isSuccess()) {
                logger.info("API调用成功 - URL: {}, 耗时: {}ms", url, duration);
            } else {
                logger.warn("API调用失败 - URL: {}, 状态码: {}, 耗时: {}ms", 
                    url, response.getCode(), duration);
            }
            
            return response;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("API调用异常 - URL: {}, 耗时: {}ms, 错误: {}", 
                url, duration, e.getMessage(), e);
            throw e;
        }
    }
}
```

## 故障排除

### 常见问题

1. **连接超时**
    - 检查网络连接是否正常
    - 增加 `connect-timeout` 配置值
    - 检查目标服务器是否可达

2. **SSL 证书验证失败**
    - 检查 SSL 证书是否有效
    - 在测试环境中设置 `trust-all-ssl: true`
    - 生产环境建议使用有效的 SSL 证书

3. **连接池耗尽**
    - 增加 `max-total` 和 `max-per-route` 配置值
    - 检查是否有连接泄漏
    - 考虑使用连接池监控

4. **文件上传失败**
    - 检查文件大小限制
    - 确认服务器支持 multipart/form-data
    - 检查文件权限

### 调试技巧

1. **启用详细日志**

```yaml
logging:
  level:
    com.chunyuw.http: DEBUG
    org.apache.http: DEBUG
```

2. **监控连接池状态**

```java
@Component
public class ConnectionPoolMonitor {
    
    @Autowired
    private PoolingHttpClientConnectionManager connectionManager;
    
    @Scheduled(fixedRate = 30000) // 每30秒监控一次
    public void monitorConnectionPool() {
        PoolStats totalStats = connectionManager.getTotalStats();
        log.info("连接池状态 - 总连接数: {}, 可用连接数: {}, 租用连接数: {}", 
            totalStats.getMax(), totalStats.getAvailable(), totalStats.getLeased());
    }
}
```

## 性能优化

### 1. 连接池调优

```yaml
app:
  http:
    # 根据并发量调整连接池大小
    max-total: 500
    max-per-route: 100
    # 根据网络环境调整超时时间
    connect-timeout: 3000
    read-timeout: 15000
```

### 2. 请求优化

```java
@Service
public class OptimizedApiService {
    
    @Autowired
    private HttpClientUtil httpClient;
    
    // 使用异步处理提高性能
    @Async
    public CompletableFuture<ApiResponse<String>> callApiAsync(String url) {
        return CompletableFuture.completedFuture(httpClient.get(url));
    }
    
    // 批量处理请求
    public List<ApiResponse<String>> batchCallApi(List<String> urls) {
        return urls.parallelStream()
            .map(httpClient::get)
            .collect(Collectors.toList());
    }
}
```

## 版本历史

- **1.0.0** - 初始版本，支持基本的 HTTP 操作和文件传输

## 许可证

本项目采用 MIT 许可证，详情请参阅 LICENSE 文件。

## 贡献指南

欢迎提交 Issue 和 Pull Request 来改进本项目。

## 联系方式

如有问题或建议，请联系开发团队。
