# Tylin Data Starter

数据源管理模块，提供动态数据源切换、多数据源配置、基础实体类等功能。

## 功能特性

- ✅ **动态数据源切换**：支持运行时动态切换数据源
- ✅ **多数据源配置**：支持配置多个数据源
- ✅ **注解驱动**：通过 `@DS` 注解指定数据源
- ✅ **AOP切面**：自动拦截方法调用切换数据源
- ✅ **基础实体类**：提供 BaseEntity 和 TreeEntity
- ✅ **数据源上下文**：线程安全的数据源上下文管理
- ✅ **Spring Boot 集成**：自动配置，开箱即用

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.tylin.data</groupId>
    <artifactId>tylin-data-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置数据源

在 `application.yml` 中配置多个数据源：

```yaml
spring:
  datasource:
    # 主数据源
    ds1:
      url: jdbc:mysql://localhost:3306/db1?useUnicode=true&characterEncoding=utf8&useSSL=false
      username: root
      password: password
      driver-class-name: com.mysql.cj.jdbc.Driver
    
    # 从数据源
    ds2:
      url: jdbc:mysql://localhost:3306/db2?useUnicode=true&characterEncoding=utf8&useSSL=false
      username: root
      password: password
      driver-class-name: com.mysql.cj.jdbc.Driver

# 数据源配置
app:
  datasource:
    active: ds1  # 默认激活的数据源
```

### 3. 使用示例

#### 使用 @DS 注解切换数据源

```java
@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    // 使用主数据源（默认）
    public List<User> getUsers() {
        return userMapper.selectAll();
    }
    
    // 切换到从数据源
    @DS("ds2")
    public List<User> getUsersFromSlave() {
        return userMapper.selectAll();
    }
    
    // 在事务中切换数据源
    @Transactional
    @DS("ds2")
    public void updateUserInSlave(User user) {
        userMapper.updateById(user);
    }
}
```

#### 手动切换数据源

```java
@Service
public class DataService {
    
    @Autowired
    private DataSourceContextHolder dataSourceContextHolder;
    
    public void switchDataSource() {
        // 切换到指定数据源
        dataSourceContextHolder.setDataSourceType("ds2");
        
        try {
            // 执行业务逻辑
            doSomething();
        } finally {
            // 清理数据源上下文
            dataSourceContextHolder.clearDataSourceType();
        }
    }
}
```

#### 使用基础实体类

```java
// 继承基础实体类
@Entity
@Table(name = "sys_user")
public class User extends BaseEntity {
    
    @Column(name = "username")
    private String username;
    
    @Column(name = "email")
    private String email;
    
    // getter/setter...
}

// 继承树形实体类
@Entity
@Table(name = "sys_dept")
public class Department extends TreeEntity<Department> {
    
    @Column(name = "dept_name")
    private String deptName;
    
    @Column(name = "dept_code")
    private String deptCode;
    
    // getter/setter...
}
```

## 核心组件

### 注解 (annotation)

- **@DS**: 数据源切换注解
  - `value`: 指定数据源名称
  - 支持方法级别和类级别使用

### 配置类 (config)

- **DataSourceConfig**: 数据源配置类
- **DynamicDataSourceConfig**: 动态数据源配置类

### 数据库 (database)

- **DynamicRoutingDataSource**: 动态路由数据源
- **DataSourceContextHolder**: 数据源上下文持有者

### AOP切面 (aop)

- **DynamicDataSourceAspect**: 动态数据源切面
  - 自动拦截 `@DS` 注解
  - 在方法执行前切换数据源
  - 方法执行后清理上下文

### 实体类 (entity)

- **BaseEntity**: 基础实体类
  - `id`: 主键ID
  - `createTime`: 创建时间
  - `updateTime`: 更新时间
  - `createBy`: 创建人
  - `updateBy`: 更新人
  - `remark`: 备注

- **TreeEntity**: 树形实体类
  - 继承 BaseEntity
  - `parentId`: 父级ID
  - `ancestors`: 祖级列表
  - `orderNum`: 显示顺序
  - `status`: 状态

## 配置说明

### 数据源配置

```yaml
# 多数据源配置
spring:
  datasource:
    ds1:
      url: jdbc:mysql://localhost:3306/db1
      username: root
      password: password
      driver-class-name: com.mysql.cj.jdbc.Driver
      # 连接池配置
      hikari:
        maximum-pool-size: 20
        minimum-idle: 5
        connection-timeout: 30000
        idle-timeout: 600000
        max-lifetime: 1800000
    
    ds2:
      url: jdbc:mysql://localhost:3306/db2
      username: root
      password: password
      driver-class-name: com.mysql.cj.jdbc.Driver
      hikari:
        maximum-pool-size: 10
        minimum-idle: 2

# 应用配置
app:
  datasource:
    active: ds1  # 默认数据源
```

### 高级配置

```yaml
# 数据源高级配置
app:
  datasource:
    active: ds1
    # 数据源健康检查
    health-check:
      enabled: true
      interval: 30000  # 30秒检查一次
    
    # 数据源监控
    monitoring:
      enabled: true
      slow-query-threshold: 1000  # 慢查询阈值（毫秒）
```

## 使用场景

### 1. 读写分离

```java
@Service
public class UserService {
    
    // 读操作使用从库
    @DS("slave")
    public List<User> findAll() {
        return userMapper.selectAll();
    }
    
    // 写操作使用主库
    @DS("master")
    public void save(User user) {
        userMapper.insert(user);
    }
}
```

### 2. 分库分表

```java
@Service
public class OrderService {
    
    // 根据用户ID选择数据源
    @DS("#{@dataSourceSelector.selectDataSource(#userId)}")
    public Order getOrderByUserId(Long userId, Long orderId) {
        return orderMapper.selectById(orderId);
    }
}
```

### 3. 多租户

```java
@Service
public class TenantService {
    
    // 根据租户ID切换数据源
    @DS("#{@tenantDataSourceResolver.resolve(#tenantId)}")
    public List<TenantData> getTenantData(String tenantId) {
        return tenantDataMapper.selectByTenantId(tenantId);
    }
}
```

## 注意事项

1. **事务管理**: 在事务中使用 `@DS` 注解时，确保数据源切换在事务开始前完成
2. **线程安全**: 数据源上下文使用 ThreadLocal 保证线程安全
3. **资源清理**: 手动切换数据源时，务必在 finally 块中清理上下文
4. **性能考虑**: 频繁切换数据源可能影响性能，建议合理使用
5. **连接池配置**: 为每个数据源配置合适的连接池参数

## 扩展功能

### 自定义数据源选择器

```java
@Component
public class CustomDataSourceSelector {
    
    public String selectDataSource(Long userId) {
        // 根据用户ID选择数据源
        return userId % 2 == 0 ? "ds1" : "ds2";
    }
}
```

### 数据源健康检查

```java
@Component
public class DataSourceHealthChecker {
    
    @Scheduled(fixedRate = 30000)
    public void checkDataSourceHealth() {
        // 检查数据源健康状态
        // 实现数据源故障转移逻辑
    }
}
```

## 故障排除

### 常见问题

1. **数据源切换不生效**
   - 检查 `@DS` 注解是否正确使用
   - 确认数据源名称配置正确
   - 检查 AOP 切面是否生效

2. **事务回滚问题**
   - 确保在事务方法中使用 `@DS` 注解
   - 检查数据源切换时机

3. **连接池耗尽**
   - 调整连接池配置参数
   - 检查连接是否正确关闭

## 版本历史

- **v1.0.0**: 初始版本，支持动态数据源切换
- **v1.0.1**: 添加基础实体类和树形实体类
- **v1.0.2**: 优化数据源上下文管理和性能
