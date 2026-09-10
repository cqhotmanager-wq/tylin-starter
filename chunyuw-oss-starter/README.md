# chunyuw OSS Starter

一个支持多种对象存储服务的Spring Boot Starter，支持阿里云OSS、腾讯云COS和MinIO。

## 特性

- 🚀 **多OSS支持**: 支持阿里云OSS、腾讯云COS、MinIO三种主流对象存储服务
- ⚙️ **配置驱动**: 通过配置文件动态选择OSS实现，无需修改代码
- 🔧 **自动配置**: Spring Boot自动配置，开箱即用
- 🛡️ **统一接口**: 提供统一的API接口，屏蔽不同OSS的差异
- 📦 **便捷工具**: 提供OssUtil工具类，简化常见操作
- 🔍 **健康检查**: 内置健康检查功能
- 📝 **完整示例**: 提供完整的使用示例

## 支持的OSS服务

| OSS类型   | 配置值    | 说明               |
|-----------|-----------|--------------------|
| 阿里云OSS | `aliyun`  | 阿里云对象存储服务 |
| 腾讯云COS | `tencent` | 腾讯云对象存储服务 |
| MinIO     | `minio`   | 开源对象存储服务   |

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.chunyuw.oss</groupId>
    <artifactId>chunyuw-oss-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置OSS服务

在`application.yml`中配置：

```yaml
app:
  oss:
    type: aliyun  # 选择OSS类型：aliyun, tencent, minio
    
    # 阿里云OSS配置
    aliyun:
      endpoint: https://oss-cn-hangzhou.aliyuncs.com
      access-key-id: your-access-key-id
      access-key-secret: your-access-key-secret
      bucket-name: your-bucket-name
    
    # 腾讯云COS配置
    tencent:
      secret-id: your-secret-id
      secret-key: your-secret-key
      region: ap-beijing-1
      bucket-name: your-bucket-name
    
    # MinIO配置
    minio:
      endpoint: http://localhost:9000
      access-key: your-access-key
      secret-key: your-secret-key
      bucket-name: your-bucket-name
```

### 3. 使用OSS服务

```java
@Autowired
private OssService ossService;

@Autowired
private OssUtil ossUtil;

// 上传文件
String fileUrl = ossService.uploadFile("test.txt", "Hello World".getBytes(), "text/plain");

// 使用工具类上传MultipartFile
String fileUrl = ossUtil.uploadFile(multipartFile, "uploads");

// 下载文件
InputStream inputStream = ossService.downloadFile("test.txt");

// 删除文件
boolean success = ossService.deleteFile("test.txt");

// 获取文件URL
String url = ossService.getFileUrl("test.txt");
```

## 核心接口

### OssService

主要的OSS服务接口，提供以下方法：

```java
public interface OssService {
    // 文件上传
    String uploadFile(String objectKey, InputStream inputStream, String contentType);
    String uploadFile(String objectKey, byte[] data, String contentType);
    
    // 文件下载
    InputStream downloadFile(String objectKey);
    void downloadFile(String objectKey, OutputStream outputStream);
    
    // 文件管理
    boolean deleteFile(String objectKey);
    boolean fileExists(String objectKey);
    
    // 文件信息
    String getFileUrl(String objectKey);
    String getFileUrl(String objectKey, long expireSeconds);
    long getFileSize(String objectKey);
    String getContentType(String objectKey);
    
    // OSS类型
    String getOssType();
}
```

### OssUtil

便捷的工具类，提供高级操作方法：

```java
@Component
public class OssUtil {
    // 上传MultipartFile
    String uploadFile(MultipartFile file, String directory);
    
    // 上传本地文件
    String uploadFile(String filePath, String directory);
    
    // 上传字节数组
    String uploadFile(byte[] data, String directory, String extension, String contentType);
    
    // 下载到本地
    boolean downloadFile(String objectKey, String localPath);
    
    // 获取当前OSS类型
    String getCurrentOssType();
}
```

## 架构说明

本项目采用 **策略模式**配合Spring Boot的`@ConditionalOnProperty`注解实现：

### 架构特点

1. **统一接口**: 所有OSS实现都实现`OssService`接口
2. **条件加载**: 使用`@ConditionalOnProperty`根据配置动态加载对应的实现类
3. **依赖注入**: 外部代码通过注入`OssService`接口来使用服务
4. **配置驱动**: 通过修改配置文件即可切换不同的OSS服务

### 实现类

- `AliyunOssServiceImpl`: 阿里云OSS实现
- `TencentOssServiceImpl`: 腾讯云COS实现
- `MinioOssServiceImpl`: MinIO实现

### 配置映射

| 配置值    | 实现类                  | 注解                                                                     |
|-----------|-------------------------|--------------------------------------------------------------------------|
| `aliyun`  | `AliyunOssServiceImpl`  | `@ConditionalOnProperty(name = "app.oss.type", havingValue = "aliyun")`  |
| `tencent` | `TencentOssServiceImpl` | `@ConditionalOnProperty(name = "app.oss.type", havingValue = "tencent")` |
| `minio`   | `MinioOssServiceImpl`   | `@ConditionalOnProperty(name = "app.oss.type", havingValue = "minio")`   |

## 高级用法

### 1. 自定义文件路径生成

```java
// 使用工具类自动生成文件路径
String fileUrl = ossUtil.uploadFile(file, "uploads/images");

// 手动指定文件路径
String fileUrl = ossService.uploadFile("custom/path/image.jpg", file.getInputStream(), file.getContentType());
```

### 2. 批量操作

```java
// 批量上传
for (MultipartFile file : files) {
    String fileUrl = ossUtil.uploadFile(file, "batch-uploads");
    // 处理结果
}

// 批量下载
for (String objectKey : objectKeys) {
    ossUtil.downloadFile(objectKey, "downloads/" + objectKey);
}
```

### 3. 文件元数据管理

```java
// 检查文件是否存在
if (ossService.fileExists("important-file.pdf")) {
    // 获取文件大小
    long fileSize = ossService.getFileSize("important-file.pdf");
    
    // 获取内容类型
    String contentType = ossService.getContentType("important-file.pdf");
    
    // 生成带过期时间的URL
    String url = ossService.getFileUrl("important-file.pdf", 7200); // 2小时过期
}
```

## 配置说明

### 阿里云OSS配置

```yaml
app:
  oss:
    type: aliyun
    aliyun:
      endpoint: https://oss-cn-hangzhou.aliyuncs.com  # OSS访问域名
      access-key-id: your-access-key-id               # 访问密钥ID
      access-key-secret: your-access-key-secret       # 访问密钥Secret
      bucket-name: your-bucket-name                   # 存储桶名称
```

**常用endpoint:**

- 华东1（杭州）: `https://oss-cn-hangzhou.aliyuncs.com`
- 华北1（青岛）: `https://oss-cn-qingdao.aliyuncs.com`
- 华北2（北京）: `https://oss-cn-beijing.aliyuncs.com`
- 华南1（深圳）: `https://oss-cn-shenzhen.aliyuncs.com`

### 腾讯云COS配置

```yaml
app:
  oss:
    type: tencent
    tencent:
      secret-id: your-secret-id                       # 密钥ID
      secret-key: your-secret-key                     # 密钥Key
      region: ap-beijing-1                            # 地域
      bucket-name: your-bucket-name                   # 存储桶名称
```

**常用region:**

- 北京: `ap-beijing-1`
- 上海: `ap-shanghai-1`
- 广州: `ap-guangzhou-1`
- 成都: `ap-chengdu-1`

### MinIO配置

```yaml
app:
  oss:
    type: minio
    minio:
      endpoint: http://localhost:9000                 # MinIO服务地址
      access-key: your-access-key                     # 访问密钥
      secret-key: your-secret-key                     # 秘密密钥
      bucket-name: your-bucket-name                   # 存储桶名称
```

## 注意事项

### 1. 安全性

- **不要**在代码中硬编码AccessKey和SecretKey
- **建议**使用环境变量或配置中心管理敏感信息
- **确保**OSS服务的访问权限配置正确

### 2. 性能优化

- 对于大文件，建议使用分片上传
- 合理设置连接池和超时时间
- 考虑使用CDN加速文件访问

### 3. 错误处理

- 所有OSS操作都包含异常处理
- 建议在生产环境中添加重试机制
- 记录详细的错误日志便于排查问题

### 4. 成本控制

- 注意OSS服务的计费规则
- 合理设置文件生命周期策略
- 定期清理无用的文件

## 常见问题

### Q1: 如何切换OSS服务？

A: 只需修改配置文件中的`app.oss.type`值即可：

```yaml
# 切换到腾讯云COS
app:
  oss:
    type: tencent
```

### Q2: 支持哪些文件格式？

A: 支持所有文件格式，OSS服务本身不限制文件类型。

### Q3: 如何处理大文件上传？

A: 当前版本支持流式上传，对于超大文件建议使用分片上传。

### Q4: 如何获取当前使用的OSS类型？

A: 使用`ossUtil.getCurrentOssType()`或`ossService.getOssType()`方法。

### Q5: 支持文件版本控制吗？

A: 当前版本不直接支持，但可以通过文件名策略实现。

## 更新日志

### v1.0-SNAPSHOT

- 重构为策略模式架构
- 使用`@ConditionalOnProperty`实现动态加载
- 移除工厂模式，简化架构
- 优化配置属性和自动配置
- 完善文档和示例

## 许可证

本项目采用MIT许可证。
