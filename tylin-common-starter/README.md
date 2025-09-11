# Tylin Common Starter

通用工具类模块，提供常用的工具类、异常处理、注解、常量等功能。

## 功能特性

- ✅ **工具类集合**：提供字符串、日期、文件、加密、UUID等常用工具类
- ✅ **异常处理**：统一的异常处理机制和全局异常处理器
- ✅ **注解支持**：敏感数据脱敏、加密等注解
- ✅ **常量定义**：HTTP状态码、数据源类型等常量
- ✅ **JSON处理**：JSON对象处理和序列化
- ✅ **文件处理**：文件上传、压缩、类型检测等
- ✅ **图片视频处理**：图片压缩、视频压缩等多媒体处理
- ✅ **数据脱敏**：敏感数据脱敏工具
- ✅ **加密解密**：数据加密解密工具

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.tylin.common</groupId>
    <artifactId>tylin-common-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 使用示例

#### 字符串工具类

```java
import com.tylin.common.util.StringUtils;

// 字符串判空
boolean isEmpty = StringUtils.isEmpty("");

// 字符串格式化
String formatted = StringUtils.format("Hello {}", "World");
```

#### 日期工具类

```java
import com.tylin.common.util.DateUtils;

// 获取当前时间
Date now = DateUtils.getNowDate();

// 日期格式化
String formatted = DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", new Date());
```

#### UUID工具类

```java
import com.tylin.common.util.uuid.IdUtils;

// 生成UUID
String uuid = IdUtils.fastUUID();

// 生成雪花ID
long snowflakeId = IdUtils.snowflakeId();
```

#### 文件工具类

```java
import com.tylin.common.util.file.FileUtils;

// 文件上传
String fileName = FileUtils.uploadFile(file);

// 文件压缩
FileUtils.zipFiles(files, zipFile);
```

#### 加密工具类

```java
import com.tylin.common.util.EncryptUtils;

// MD5加密
String md5 = EncryptUtils.md5("password");

// AES加密
String encrypted = EncryptUtils.encrypt("data", "key");
String decrypted = EncryptUtils.decrypt(encrypted, "key");
```

#### 敏感数据脱敏

```java
import com.tylin.common.util.DesensitizedUtil;

// 手机号脱敏
String phone = DesensitizedUtil.mobilePhone("13812345678");
// 结果: 138****5678

// 身份证脱敏
String idCard = DesensitizedUtil.idCardNum("110101199001011234");
// 结果: 110101********1234
```

#### 注解使用

```java
import com.tylin.common.annotation.Sensitive;
import com.tylin.common.annotation.Encrypted;

public class User {
    @Sensitive(DesensitizedType.MOBILE_PHONE)
    private String phone;
    
    @Encrypted
    private String password;
}
```

#### 异常处理

```java
import com.tylin.common.exception.ServiceException;

// 抛出业务异常
throw new ServiceException("业务处理失败");

// 抛出文件异常
throw new FileException("文件上传失败");
```

#### JSON处理

```java
import com.tylin.common.json.JSONObject;

// JSON对象操作
JSONObject json = new JSONObject();
json.put("name", "张三");
json.put("age", 25);

// 转换为字符串
String jsonString = json.toString();
```

## 核心组件

### 工具类 (util)

- **StringUtils**: 字符串工具类
- **DateUtils**: 日期时间工具类
- **FileUtils**: 文件操作工具类
- **EncryptUtils**: 加密解密工具类
- **DesensitizedUtil**: 数据脱敏工具类
- **IpUtils**: IP地址工具类
- **DecimalUtils**: 数值计算工具类
- **SnowflakeIdUtils**: 雪花ID生成器
- **ReflectUtils**: 反射工具类
- **BeanUtils**: Bean操作工具类

### 文件处理 (file)

- **FileUploadUtils**: 文件上传工具
- **FileTypeUtils**: 文件类型检测
- **ZipUtils**: 文件压缩工具
- **Base64FileUtils**: Base64文件处理
- **MimeTypeUtils**: MIME类型工具

### 多媒体处理

- **ImageUtils**: 图片处理工具
- **ImageCompressUtils**: 图片压缩工具
- **VideoCompressUtils**: 视频压缩工具

### 异常处理 (exception)

- **GlobalException**: 全局异常
- **ServiceException**: 业务异常
- **FileException**: 文件异常
- **UserException**: 用户异常
- **GlobalExceptionHandler**: 全局异常处理器

### 注解 (annotation)

- **@Sensitive**: 敏感数据脱敏注解
- **@Encrypted**: 数据加密注解

### 常量 (constant)

- **Constants**: 通用常量
- **HttpStatus**: HTTP状态码常量

### 枚举 (enums)

- **DataSourceType**: 数据源类型枚举
- **DesensitizedType**: 脱敏类型枚举

## 配置说明

### 文件上传配置

```yaml
# 文件上传配置
file:
  upload:
    path: /uploads/
    max-size: 10MB
    allowed-extensions: jpg,jpeg,png,gif,pdf,doc,docx
```

### 加密配置

```yaml
# 加密配置
encrypt:
  aes:
    key: your-aes-key-here
  des:
    key: your-des-key-here
```

## 注意事项

1. **文件上传安全**: 注意文件类型验证和大小限制
2. **加密密钥管理**: 生产环境建议使用环境变量管理密钥
3. **异常处理**: 建议使用全局异常处理器统一处理异常
4. **数据脱敏**: 敏感数据建议使用脱敏注解处理
5. **性能考虑**: 大量文件操作时注意内存使用

## 扩展功能

### 自定义脱敏类型

```java
// 扩展脱敏类型
public enum CustomDesensitizedType implements DesensitizedType {
    CUSTOM_TYPE("自定义类型") {
        @Override
        public String desensitize(String data) {
            // 自定义脱敏逻辑
            return data.substring(0, 2) + "****" + data.substring(data.length() - 2);
        }
    };
}
```

### 自定义异常

```java
// 自定义业务异常
public class CustomBusinessException extends ServiceException {
    public CustomBusinessException(String message) {
        super(message);
    }
}
```

## 版本历史

- **v1.0.0**: 初始版本，包含基础工具类和异常处理
- **v1.0.1**: 添加文件处理和多媒体处理功能
- **v1.0.2**: 增强加密工具和数据脱敏功能
