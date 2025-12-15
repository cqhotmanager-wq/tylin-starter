# Tylin Data Starter

数据源管理模块，提供动态数据源切换、多数据源配置、基础实体类、数据权限、分表路由等功能。基于 MyBatis-Flex 实现，支持自动填充、逻辑删除、分表分片、跨表查询等特性。

## 功能特性

- ✅ **动态数据源切换**：支持运行时动态切换数据源
- ✅ **多数据源配置**：支持配置多个数据源
- ✅ **注解驱动**：通过 `@DS` 注解指定数据源
- ✅ **AOP切面**：自动拦截方法调用切换数据源
- ✅ **基础实体类**：提供 BaseEntity 和 TreeEntity
- ✅ **数据源上下文**：线程安全的数据源上下文管理
- ✅ **数据权限**：基于 MyBatis-Flex 的数据权限拦截器，自动添加数据权限过滤条件
- ✅ **自动填充**：支持创建时间、更新时间等字段的自动填充
- ✅ **逻辑删除**：支持逻辑删除功能
- ✅ **分表功能**：基于元数据的分表路由、跨表 Flux 查询、读写分离与自动建表（可选，通过配置启用）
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
  - 配置 MyBatis-Plus 拦截器
  - 支持分页插件和数据权限插件
  - 支持多种数据库类型（MySQL、Oracle、达梦、PostgreSQL、SQL Server等）

- **DynamicDataSourceConfig**: 动态数据源配置类
  - 配置多数据源路由
  - 支持动态数据源切换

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
  - `id`: 主键ID（雪花算法）
  - `createdAt`: 创建时间（自动填充）
  - `updatedAt`: 更新时间（自动填充）
  - `createdBy`: 创建人
  - `updatedBy`: 更新人
  - `deleted`: 逻辑删除标记

- **BaseNotUpdateEntity**: 不可更新实体类
- **BaseNotDeleteEntity**: 不可删除实体类
- **BaseNotUpdateDeleteEntity**: 不可更新删除实体类

- **TreeEntity**: 树形实体类
  - 继承 BaseEntity
  - `parentId`: 父级ID
  - `ancestors`: 祖级列表
  - `orderNum`: 显示顺序
  - `status`: 状态

### 处理器 (handler)

- **BaseMetaObjectHandler**: 基础元数据对象处理器
  - 自动填充创建时间和更新时间
  - 自动生成雪花算法ID
  - 支持逻辑删除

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

# MyBatis-Flex 配置
mybatis-flex:
  mapper-packages: com.example.mapper  # Mapper接口扫描路径

# 分表配置（可选）
app:
  sharding:
    enabled: true  # 是否启用分表功能，默认 false
    default-table-count: 4  # 默认分表数量
    default-strategy: hash  # 默认分片策略：hash（哈希）、range（范围）
    read-write-split-enabled: true  # 启用读写分离
```

### 数据权限配置

数据权限功能基于 MyBatis-Plus 的数据权限拦截器实现，可以在 SQL 执行前自动添加数据权限过滤条件。

#### 1. 实现数据权限处理器

```java
package com.example.handler;

import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;

/**
 * 自定义数据权限处理器
 * 示例：根据用户ID过滤数据，只返回当前用户创建的数据
 */
public class CustomDataPermissionHandler implements DataPermissionHandler {

    @Override
    public Expression getSqlSegment(Table table, Expression where, String mappedStatementId) {
        // 获取当前用户ID（从上下文或其他方式获取）
        Long currentUserId = getCurrentUserId();
        
        // 构建数据权限过滤条件
        // 假设表中有一个 created_by 字段，表示创建人
        Column column = new Column(table.getAlias() != null ? 
            table.getAlias().getName() + ".created_by" : "created_by");
        EqualsTo equalsTo = new EqualsTo();
        equalsTo.setLeftExpression(column);
        equalsTo.setRightExpression(new StringValue(String.valueOf(currentUserId)));
        
        // 如果原有where条件存在，使用AND连接
        if (where != null) {
            return new net.sf.jsqlparser.expression.BinaryExpression()
                .withLeftExpression(where)
                .withRightExpression(equalsTo);
        }
        
        return equalsTo;
    }
    
    private Long getCurrentUserId() {
        // 从Spring Security或其他上下文获取当前用户ID
        // 这里仅为示例
        return 1L;
    }
}
```

#### 2. 注册为 Spring Bean（推荐）

```java
package com.example.handler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataPermissionConfig {
    
    @Bean
    public DataPermissionHandler dataPermissionHandler() {
        return new CustomDataPermissionHandler();
    }
}
```

#### 3. 配置数据权限处理器

方式一：配置全限定类名
```yaml
mybatis-plus:
  configuration:
    data-permission-handler: com.example.handler.CustomDataPermissionHandler
```

方式二：注册为 Spring Bean（推荐）
如果数据权限处理器已注册为 Spring Bean，框架会自动从容器中获取，无需配置类名。

#### 4. 数据权限使用示例

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 查询时会自动添加数据权限条件
    List<User> selectUserList();
    
    // 例如：select * from user where created_by = ?
    // 实际生成的SQL会根据数据权限处理器自动添加过滤条件
}
```

#### 5. 数据权限规则示例

- **按创建人过滤**：只返回当前用户创建的数据
- **按部门过滤**：只返回当前用户所在部门的数据
- **按租户过滤**：多租户系统中只返回当前租户的数据
- **按角色过滤**：根据用户角色动态添加不同的过滤条件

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

# MyBatis-Plus 高级配置
mybatis-plus:
  configuration:
    # 数据库类型
    db-type: mysql
    # 数据权限处理器（可选，不配置则不启用数据权限）
    data-permission-handler: com.example.handler.CustomDataPermissionHandler
  # Mapper扫描路径
  mapper-packages: com.example.mapper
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

## 数据权限特性

数据权限功能可以在 SQL 查询时自动添加过滤条件，实现数据行级别的权限控制。

### 特性说明

- ✅ **自动注入**: 基于 MyBatis-Plus 拦截器，自动在 SQL 中添加过滤条件
- ✅ **灵活配置**: 支持自定义数据权限处理器，可根据业务需求实现不同规则
- ✅ **优先级控制**: 数据权限拦截器在分页拦截器之前执行，避免条件冲突
- ✅ **条件合并**: 自动将数据权限条件与原有 WHERE 条件合并

### 工作流程

1. SQL 执行前，数据权限拦截器拦截查询
2. 调用配置的 `DataPermissionHandler` 获取过滤条件
3. 将过滤条件自动添加到 SQL 的 WHERE 子句
4. 继续执行后续的 MyBatis-Plus 拦截器（如分页）

### 注意事项

1. **数据权限处理器顺序**: 数据权限拦截器必须在分页拦截器之前执行
2. **表别名处理**: 在构建条件时需要注意表别名，确保条件能正确添加到对应表
3. **复杂查询**: 对于复杂的多表关联查询，需要仔细处理表别名和字段路径
4. **性能影响**: 数据权限过滤会增加 SQL 条件，可能影响查询性能，需要合理设计索引

## 分表功能

### 功能概述

基于 MyBatis-Flex + JDBC 的分表路由、跨表 Flux 查询、读写分离与自动建表功能。支持基于元数据的分表管理，自动路由 SQL 到对应的物理表，并提供跨分表的流式查询能力。

### 启用分表功能

在 `application.yml` 中配置：

```yaml
app:
  sharding:
    enabled: true  # 启用分表功能，默认 false
    default-table-count: 4  # 默认分表数量，建议为 2 的幂次方
    default-strategy: hash  # 默认分片策略：hash（哈希）、range（范围）
    read-write-split-enabled: false  # 是否启用读写分离，需要配置多个数据源
    auto-create-tables: true  # 是否自动创建分表（应用启动时自动创建），默认 false
    scan-packages: com.tylin.springai.entity,com.tylin.data.entity  # 实体类扫描包路径（多个包用逗号分隔），可选
```

**配置说明：**

- `enabled`: 是否启用分表功能，必须设置为 `true` 才能使用分表功能
- `default-table-count`: 默认分表数量，当实体类未指定 `tableCount` 时使用
- `default-strategy`: 默认分片策略，当实体类未指定 `strategy` 时使用
- `read-write-split-enabled`: 是否启用读写分离，需要配置多个数据源（read、write）
- `auto-create-tables`: 是否自动创建分表
  - `true`: 应用启动时自动扫描 `@ShardingTable` 注解，如果配置了 `templateTable`，自动创建所有分表
  - `false`: 需要手动调用 `TableManager.createTablesLike()` 创建分表（默认）
- `scan-packages`: 实体类扫描包路径（可选）
  - 用于扫描指定包路径下所有带有 `@ShardingTable` 注解的实体类
  - 多个包路径用逗号分隔，例如：`com.tylin.springai.entity,com.tylin.data.entity`
  - 如果不配置，默认只扫描 Spring 容器中已注册为 Bean 的类
  - **推荐配置**：如果实体类没有被注册为 Spring Bean，必须配置此属性才能被扫描到

### 元数据表结构

系统会在首次启动时自动创建 `sharding_metadata` 表，用于存储分表元数据信息：

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | BIGINT | 主键ID |
| `logic_table` | VARCHAR(100) | 逻辑表名 |
| `physical_table` | VARCHAR(100) | 物理表名 |
| `sharding_key` | VARCHAR(100) | 分片键值 |
| `table_index` | INT | 分表索引 |
| `start_time` | DATETIME | 开始时间（用于时间范围分片） |
| `end_time` | DATETIME | 结束时间（用于时间范围分片） |
| `db_name` | VARCHAR(100) | 数据库名称 |
| `create_time` | DATETIME | 创建时间 |
| `update_time` | DATETIME | 更新时间 |

### 详细使用指南

#### 1. 实体类配置

在实体类上使用 `@ShardingTable` 注解标识需要进行分表的实体：

```java
package com.example.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.tylin.data.sharding.annotation.ShardingTable;
import lombok.Data;

/**
 * 用户实体类
 * 使用 @ShardingTable 注解标识需要进行分表
 */
@Data
@ShardingTable(
    value = "user",              // 逻辑表名
    strategy = "hash",           // 分片策略：hash（哈希）、range（范围）
    tableCount = 4,              // 分表数量，会创建 user_0, user_1, user_2, user_3
    shardingKey = "userId",      // 分片键字段名（实体类中的字段名）
    templateTable = "user_template.sql"  // 模板表 SQL 文件名（从 resources 读取）或模板表名
)
@Table("user")  // MyBatis-Flex 表名注解
public class User {
    
    @Id(keyType = KeyType.Auto)
    private Long id;
    
    private String username;
    
    private String email;
    
    /**
     * 分片键字段
     * 根据此字段的值进行分表路由
     */
    private Long userId;
    
    // getter/setter...
}
```

**注解参数说明：**

- `value`: 逻辑表名，必须与数据库中的逻辑表名一致
- `strategy`: 分片策略
  - `hash`: 哈希分片，根据分片键的哈希值计算表后缀（推荐）
  - `range`: 范围分片，根据分片键的数值范围计算表后缀
- `tableCount`: 分表数量，建议为 2 的幂次方（2, 4, 8, 16, 32...）
- `shardingKey`: 分片键字段名，实体类中的字段名，不是数据库列名
- `templateTable`: **模板表 SQL 文件名或模板表名（可选）**
  - **方式一：SQL 文件名**（推荐）
    - 配置 SQL 文件名，如：`"user_template.sql"`
    - 系统会从 `resources/sql/` 目录读取 SQL 文件并执行创建模板表
    - 支持路径：`sql/{fileName}`、`{fileName}`、`db/sql/{fileName}`、`schema/{fileName}`
    - SQL 文件应包含完整的 `CREATE TABLE` 语句
    - 系统会自动从 SQL 中提取表名
  - **方式二：模板表名**
    - 直接配置数据库中已存在的模板表名，如：`"user_template"`
    - 模板表必须先在数据库中手动创建（包含所有需要的字段和索引）
  - 如果配置了 `templateTable` 且 `app.sharding.auto-create-tables=true`，应用启动时会自动创建所有分表
  - 分表会基于模板表的结构创建（使用 `CREATE TABLE LIKE` 语句）
  - 如果不配置，需要手动调用 `TableManager.createTablesLike()` 创建分表
  - **配置读取位置**：从 `@ShardingTable` 注解的 `templateTable()` 字段读取
  - **读取时机**：应用启动完成后（`ContextRefreshedEvent` 事件）
  - **读取方式**：`ShardingAutoConfiguration.onApplicationEvent()` 方法中通过反射扫描 Spring 容器中所有 Bean 的 `@ShardingTable` 注解

#### 2. Mapper 接口配置

框架会自动拦截 Mapper 接口方法，支持多种方式提取分片键：

##### 2.1 方式一：方法参数上的 @ShardingKey 注解（推荐）

在方法参数上使用 `@ShardingKey` 注解标识分片键：

```java
package com.example.mapper;

import com.example.entity.User;
import com.mybatisflex.core.BaseMapper;
import com.tylin.data.sharding.annotation.ShardingKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据ID查询（单表查询，自动路由）
     * 使用 @ShardingKey 注解标识分片键参数
     */
    User selectById(@ShardingKey @Param("id") Long id);
    
    /**
     * 根据用户ID查询（单表查询，自动路由）
     */
    User selectByUserId(@ShardingKey("userId") @Param("userId") Long userId);
    
    /**
     * 根据用户ID和状态查询
     * 分片键可以放在任意参数位置
     */
    List<User> selectByUserIdAndStatus(
        @ShardingKey("userId") @Param("userId") Long userId,
        @Param("status") Integer status
    );
    
    /**
     * 删除用户（自动路由到对应分表）
     */
    int deleteUser(@ShardingKey("userId") @Param("userId") Long userId);
}
```

##### 2.2 方式二：实体对象自动提取分片键（最便捷）

如果实体对象有 `@ShardingTable` 注解，框架会自动从实体对象中提取分片键，**无需在方法参数上加 `@ShardingKey` 注解**：

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 插入用户（自动路由到对应分表）
     * 框架会自动从 user.getUserId() 提取分片键（根据 @ShardingTable.shardingKey 配置）
     * 无需添加 @ShardingKey 注解
     */
    int insertUser(User user);
    
    /**
     * 更新用户（自动路由到对应分表）
     * 框架会自动从 user.getUserId() 提取分片键
     */
    int updateUser(User user);
    
    /**
     * 使用 BaseMapper 的方法也可以自动处理
     * 框架会自动从实体对象中提取分片键
     */
    // userMapper.insert(user);        // 自动路由
    // userMapper.updateById(user);    // 自动路由
    // userMapper.deleteById(id);      // 需要配合 @ShardingKey 注解
}
```

##### 2.3 方式三：实体字段上的 @ShardingKey 注解

如果实体对象的某个字段上有 `@ShardingKey` 注解，框架会优先使用该字段作为分片键：

```java
@ShardingTable(value = "user", shardingKey = "userId")
public class User {
    private Long id;
    
    @ShardingKey  // 字段上的注解优先级最高
    private Long userId;  // 框架会优先使用这个字段作为分片键
    
    // ...
}
```

##### 2.4 逻辑表名自动识别

框架会自动从以下来源识别逻辑表名（按优先级）：

1. **方法上的 `@ShardingTable` 注解**
2. **Mapper 接口的泛型参数**（如 `BaseMapper<User>`）
3. **方法参数中的实体对象**（实体类上有 `@ShardingTable` 注解）
4. **方法返回类型**（包括泛型，如 `List<User>`）

**分片键注解说明：**

- `@ShardingKey`: 标识方法参数或实体字段中的分片键
- `@ShardingKey("userId")`: 指定分片键名称（可选）
- `required`: 默认为 `true`，表示分片键必须存在，如果为 `false` 则允许为空

**最佳实践：**

1. **实体对象操作**：直接使用 `BaseMapper` 的方法（`insert`, `updateById`, `deleteById` 等），框架会自动提取分片键
2. **自定义查询方法**：在参数上使用 `@ShardingKey` 注解
3. **实体字段**：如果实体字段上有 `@ShardingKey` 注解，会优先使用该字段

**工作原理：**

1. **AOP 拦截**：`ShardingKeyAspect` 自动拦截所有 Mapper 接口方法调用
2. **分片键提取**：
   - 优先从方法参数上的 `@ShardingKey` 注解提取
   - 其次从实体对象中提取（根据 `@ShardingTable.shardingKey` 配置或字段上的 `@ShardingKey` 注解）
3. **逻辑表名识别**：
   - 从 Mapper 接口的泛型参数获取（如 `BaseMapper<User>`）
   - 从方法参数或返回类型中的实体类获取（实体类上有 `@ShardingTable` 注解）
4. **上下文设置**：将分片键和逻辑表名设置到 `ShardingContext`（ThreadLocal）
5. **SQL 重写**：`FluxShardingInterceptor` 拦截 SQL 执行，根据上下文重写表名
6. **自动清理**：方法执行完成后自动清理上下文

#### 3. Service 层使用

##### 3.1 单表查询（自动路由）

单表查询时，框架会根据分片键自动路由到对应的物理表：

```java
package com.example.service;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.tylin.data.sharding.annotation.ShardingKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 根据ID查询用户
     * 框架会自动根据 id 计算分表路由（如：user_0, user_1, user_2, user_3）
     */
    public User getUserById(Long id) {
        // 自动路由：id % 4 计算得到表后缀
        return userMapper.selectById(id);
    }
    
    /**
     * 根据用户ID查询
     * 如果 userId = 12345，会路由到 user_1（12345 % 4 = 1）
     */
    public User getUserByUserId(Long userId) {
        return userMapper.selectByUserId(userId);
    }
    
    /**
     * 插入用户
     * 框架会自动从 user.getUserId() 提取分片键并路由到对应分表
     * 无需手动设置分片键，框架会自动处理
     */
    public void saveUser(User user) {
        // 如果 user.getUserId() = 12345，会自动路由到 user_1 表
        // 框架会自动提取分片键，无需添加 @ShardingKey 注解
        userMapper.insert(user);
    }
    
    /**
     * 更新用户
     * 框架会自动从 user.getUserId() 提取分片键并路由到对应分表
     */
    public void updateUser(User user) {
        // 自动路由，无需手动处理
        userMapper.updateById(user);
    }
    
    /**
     * 删除用户
     * 注意：deleteById 方法需要配合 @ShardingKey 注解使用
     * 或者使用实体对象：userMapper.delete(user)
     */
    public void deleteUser(Long userId) {
        // 方式1：使用自定义方法（需要在 Mapper 中定义）
        // userMapper.deleteUser(userId);  // Mapper 方法参数上有 @ShardingKey
        
        // 方式2：先查询再删除（自动路由）
        User user = userMapper.selectById(userId);
        if (user != null) {
            userMapper.deleteById(user.getId());  // 使用实体对象会自动提取分片键
        }
    }
}
```

##### 3.2 跨分表查询（支持分页）

跨分表查询会查询所有分表，然后合并结果。适用于需要查询所有分表数据的场景：

```java
package com.example.service;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.tylin.data.sharding.context.ShardingContext;
import com.tylin.data.sharding.query.FluxQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
public class UserQueryService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private FluxQueryService fluxQueryService;
    
    /**
     * 跨分表查询所有用户（支持分页）
     * 
     * @param pageNumber 页码（从1开始）
     * @param pageSize 每页大小
     * @return Flux<User> 用户流
     */
    public Flux<User> findAllUsers(int pageNumber, int pageSize) {
        return fluxQueryService.queryAcrossTables(
            "user",  // 逻辑表名
            physicalTableName -> {
                // 为每个物理表设置上下文并查询
                ShardingContext.ShardingInfo context = ShardingContext.create();
                context.setPhysicalTable(physicalTableName);
                context.setLogicTableName("user");
                try {
                    // 查询当前物理表的所有数据
                    return userMapper.selectList(null);
                } finally {
                    // 清理上下文
                    ShardingContext.clear();
                }
            },
            pageNumber,
            pageSize,
            Comparator.comparing(User::getId).reversed()  // 按ID倒序排列
        );
    }
    
    /**
     * 跨分表查询所有用户（不分页）
     * 注意：如果数据量很大，建议使用分页查询
     */
    public Flux<User> findAllUsers() {
        return fluxQueryService.queryAcrossTables(
            "user",
            physicalTableName -> {
                ShardingContext.ShardingInfo context = ShardingContext.create();
                context.setPhysicalTable(physicalTableName);
                context.setLogicTableName("user");
                try {
                    return userMapper.selectList(null);
                } finally {
                    ShardingContext.clear();
                }
            },
            Comparator.comparing(User::getCreateTime).reversed()  // 按创建时间倒序
        );
    }
    
    /**
     * 跨分表条件查询（带条件）
     */
    public Flux<User> findUsersByStatus(Integer status, int pageNumber, int pageSize) {
        return fluxQueryService.queryAcrossTables(
            "user",
            physicalTableName -> {
                ShardingContext.ShardingInfo context = ShardingContext.create();
                context.setPhysicalTable(physicalTableName);
                context.setLogicTableName("user");
                try {
                    // 使用 MyBatis-Flex 的 QueryWrapper 构建查询条件
                    QueryWrapper queryWrapper = QueryWrapper.create()
                        .where("status = ?", status)
                        .orderBy("create_time", false);
                    return userMapper.selectListByQuery(queryWrapper);
                } finally {
                    ShardingContext.clear();
                }
            },
            pageNumber,
            pageSize,
            Comparator.comparing(User::getCreateTime).reversed()
        );
    }
    
    /**
     * 将 Flux 转换为 List（阻塞操作）
     * 注意：如果数据量很大，建议使用流式处理
     */
    public List<User> findAllUsersAsList(int pageNumber, int pageSize) {
        return findAllUsers(pageNumber, pageSize)
            .collectList()
            .block();  // 阻塞等待所有数据
    }
}
```

##### 3.3 根据数据库名查询

如果数据分布在多个数据库中，可以根据数据库名查询：

```java
/**
 * 根据数据库名查询用户
 * 
 * @param dbName 数据库名
 * @return Flux<User> 用户流
 */
public Flux<User> findUsersByDb(String dbName) {
    return fluxQueryService.queryByDb(
        "user",
        dbName,
        physicalTableName -> {
            ShardingContext.ShardingInfo context = ShardingContext.create();
            context.setPhysicalTable(physicalTableName);
            context.setLogicTableName("user");
            context.setDbName(dbName);
            try {
                return userMapper.selectList(null);
            } finally {
                ShardingContext.clear();
            }
        }
    );
}
```

##### 3.4 自动建表

分表创建支持两种方式：**自动创建**（推荐）和**手动创建**。

#### 方式一：自动创建分表（推荐）

如果配置了 `app.sharding.auto-create-tables=true`，应用启动时会自动扫描所有 `@ShardingTable` 注解，并自动创建分表。

**扫描机制：**

1. **Spring 容器扫描**：自动扫描 Spring 容器中所有已注册为 Bean 的类
2. **类路径扫描**：如果配置了 `app.sharding.scan-packages`，会扫描指定包路径下的所有类
   - 支持扫描未注册为 Bean 的实体类
   - 多个包路径用逗号分隔
   - 例如：`scan-packages: com.tylin.springai.entity,com.tylin.data.entity`
   - **推荐配置**：如果实体类没有被注册为 Spring Bean，必须配置此属性才能被扫描到

**步骤：**

1. **配置启用自动创建**：

```yaml
app:
  sharding:
    enabled: true
    auto-create-tables: true  # 启用自动创建分表
```

2. **创建模板表 SQL 文件**（放在 resources 目录）：

在 `src/main/resources/sql/` 目录下创建 SQL 文件，例如：`user_template.sql`

```sql
-- src/main/resources/sql/user_template.sql
CREATE TABLE IF NOT EXISTS user_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    user_id BIGINT NOT NULL,
    status INT DEFAULT 1,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表模板';
```

**SQL 文件路径支持：**
- `resources/sql/user_template.sql`（推荐）
- `resources/user_template.sql`
- `resources/db/sql/user_template.sql`
- `resources/schema/user_template.sql`

3. **在实体类上配置 SQL 文件名**：

```java
@ShardingTable(
    value = "user",
    strategy = "hash",
    tableCount = 4,
    shardingKey = "userId",
    templateTable = "user_template.sql"  // 配置 SQL 文件名（从 resources 读取）
)
@Table("user")
public class User {
    // ...
}
```

**或者直接配置模板表名**（如果模板表已存在）：

```java
@ShardingTable(
    value = "user",
    strategy = "hash",
    tableCount = 4,
    shardingKey = "userId",
    templateTable = "user_template"  // 直接使用数据库中已存在的模板表名
)
@Table("user")
public class User {
    // ...
}
```

4. **应用启动时自动创建分表**：
   - 系统会自动扫描所有 `@ShardingTable` 注解
   - 如果配置了 SQL 文件名（以 `.sql` 结尾），会从 resources 读取并执行创建模板表
   - 如果配置了模板表名，会直接使用数据库中已存在的模板表
   - 然后自动创建所有分表（user_0, user_1, user_2, user_3）
   - 无需在业务代码中手动调用

**自动创建的工作原理：**

1. 应用启动完成后，`ShardingAutoConfiguration` 会扫描 Spring 容器中所有带有 `@ShardingTable` 注解的 Bean
2. **从注解中读取 `templateTable`**：通过反射获取 `@ShardingTable` 注解的 `templateTable()` 字段值
3. **判断配置类型**：
   - 如果 `templateTable` 以 `.sql` 结尾，视为 SQL 文件名
   - 否则视为数据库中已存在的模板表名
4. **处理 SQL 文件**（如果配置的是 SQL 文件名）：
   - 从 `resources` 目录读取 SQL 文件（支持多个路径：`sql/`、`db/sql/`、`schema/`）
   - 执行 SQL 创建模板表
   - 从 SQL 中提取表名（通过正则表达式解析 `CREATE TABLE` 语句）
5. 同时读取 `value`（逻辑表名）、`tableCount` 等配置
6. 根据 `tableCount` 生成物理表名列表（如：user_0, user_1, user_2, user_3）
7. 调用 `TableManager.createTablesLike()` 批量创建分表
8. 创建前会检查表是否已存在，避免重复创建

**templateTable 配置读取说明：**

- **读取来源**：`@ShardingTable` 注解的 `templateTable()` 字段
- **读取时机**：应用启动完成后（`ContextRefreshedEvent` 事件触发时）
- **读取位置**：`ShardingAutoConfiguration.onApplicationEvent()` 方法
- **读取方式**：
  ```java
  // 1. 扫描所有带有 @ShardingTable 注解的 Bean
  String[] beanNames = context.getBeanNamesForAnnotation(ShardingTable.class);
  
  // 2. 获取 Bean 的类型
  Class<?> beanClass = context.getType(beanName);
  
  // 3. 获取 @ShardingTable 注解
  ShardingTable shardingTable = beanClass.getAnnotation(ShardingTable.class);
  
  // 4. 读取 templateTable 配置
  String templateTable = shardingTable.templateTable();
  
  // 5. 判断是 SQL 文件还是表名
  if (templateTable.endsWith(".sql")) {
      // 从 resources 读取 SQL 文件并执行
      String actualTableName = createTemplateTableFromSql(templateTable, logicTable);
  } else {
      // 直接使用模板表名
      String actualTableName = templateTable;
  }
  ```
- **SQL 文件读取路径**：
  - `resources/sql/{fileName}`（推荐）
  - `resources/{fileName}`
  - `resources/db/sql/{fileName}`
  - `resources/schema/{fileName}`
- **使用条件**：只有当 `templateTable` 不为空且 `auto-create-tables=true` 时才会自动创建

#### 方式二：手动创建分表

如果不想使用自动创建，可以手动调用 `TableManager`：

```java
package com.example.service;

import com.tylin.data.sharding.table.TableManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class TableInitService {
    
    @Autowired
    private TableManager tableManager;
    
    /**
     * 手动初始化分表
     * 基于模板表 user_template 创建 4 个分表：user_0, user_1, user_2, user_3
     */
    public void initShardingTables() {
        String templateTable = "user_template";  // 模板表名（在代码中指定）
        List<String> physicalTables = new ArrayList<>();
        
        // 生成物理表名列表
        int tableCount = 4;
        for (int i = 0; i < tableCount; i++) {
            physicalTables.add("user_" + i);
        }
        
        // 批量创建分表
        int successCount = tableManager.createTablesLike(templateTable, physicalTables);
        log.info("成功创建 {} 个分表", successCount);
        
        // 检查表是否存在
        for (String tableName : physicalTables) {
            boolean exists = tableManager.tableExists(tableName);
            log.info("分表 {} 是否存在: {}", tableName, exists);
        }
    }
    
    /**
     * 检查分表是否存在
     */
    public boolean checkTableExists(String logicTable, String physicalTable) {
        return tableManager.tableExists(logicTable, physicalTable);
    }
}
```

**手动创建说明：**

1. 首先需要创建一个模板表（如：`user_template`），包含所有需要的字段和索引
2. 在业务代码中调用 `TableManager.createTablesLike()` 创建分表
3. 模板表名在代码中指定，而不是从注解中读取

**两种方式对比：**

| 特性 | 自动创建 | 手动创建 |
|------|---------|---------|
| 配置复杂度 | 简单（只需配置注解） | 需要编写代码 |
| 灵活性 | 应用启动时自动执行 | 可以控制创建时机 |
| 适用场景 | 推荐用于大多数场景 | 需要精确控制创建时机 |
| 模板表配置 | 在 `@ShardingTable` 注解中配置 | 在代码中指定 |
| 是否需要业务代码 | 不需要 | 需要调用 `TableManager` |

**SQL 示例：**

```sql
-- 1. 创建模板表
CREATE TABLE user_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    user_id BIGINT NOT NULL,
    status INT DEFAULT 1,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 系统会自动创建分表（基于模板表）
CREATE TABLE user_0 LIKE user_template;
CREATE TABLE user_1 LIKE user_template;
CREATE TABLE user_2 LIKE user_template;
CREATE TABLE user_3 LIKE user_template;
```

#### 4. 读写分离

如果启用了读写分离（`app.sharding.read-write-split-enabled=true`），需要配置多个数据源：

```yaml
spring:
  datasource:
    # 写数据源（主库）
    master:
      url: jdbc:mysql://localhost:3306/db_master
      username: root
      password: password
      driver-class-name: com.mysql.cj.jdbc.Driver
    
    # 读数据源（从库）
    slave:
      url: jdbc:mysql://localhost:3306/db_slave
      username: root
      password: password
      driver-class-name: com.mysql.cj.jdbc.Driver
```

在 Service 中使用 `@DS` 注解切换数据源：

```java
package com.example.service;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.tylin.data.annotation.DS;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserReadWriteService {
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 读操作（使用读数据源/从库）
     * 使用 @DS("read") 注解指定使用读数据源
     */
    @DS("read")
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    /**
     * 写操作（使用写数据源/主库）
     * 使用 @DS("write") 注解指定使用写数据源
     */
    @DS("write")
    public void saveUser(User user) {
        userMapper.insert(user);
    }
    
    /**
     * 更新操作（使用写数据源/主库）
     */
    @DS("write")
    public void updateUser(User user) {
        userMapper.updateById(user);
    }
    
    /**
     * 删除操作（使用写数据源/主库）
     */
    @DS("write")
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }
    
    /**
     * 类级别注解：整个类的所有方法都使用读数据源
     */
    @DS("read")
    @Service
    public static class UserReadService {
        @Autowired
        private UserMapper userMapper;
        
        public List<User> findAll() {
            return userMapper.selectList(null);
        }
    }
}
```

### 分表核心组件

1. **ShardingContext**: 分片上下文管理
   - 基于 Reactor Context 和 ThreadLocal
   - 存储分片键、逻辑表名、物理表名等信息
   - 线程安全，支持异步场景

2. **FluxShardingInterceptor**: MyBatis 拦截器
   - 自动拦截 SQL 执行
   - 根据分片上下文重写 SQL 中的表名
   - 支持 SELECT、INSERT、UPDATE、DELETE 操作

3. **FluxTableRouter**: 表路由器
   - 根据分片键和元数据路由到对应的物理表
   - 支持哈希和范围两种分片策略
   - 自动管理分表元数据

4. **FluxQueryService**: 跨分表查询服务
   - 支持跨所有分表查询
   - 支持分页（skip + take）
   - 支持排序（sort）
   - 基于 Reactor Flux 流式处理

5. **TableManager**: 表管理器
   - 基于模板表自动创建分表
   - 检查表是否存在
   - 兼容所有数据库（不依赖 information_schema）

6. **FluxRoutingDataSource**: 路由数据源
   - 支持读写分离
   - 根据 `@DS` 注解自动切换数据源
   - 线程安全的数据源路由

### 分片策略说明

#### 哈希分片（Hash）

根据分片键的哈希值计算表后缀：

```java
// 示例：userId = 12345, tableCount = 4
// 计算：Math.abs(12345.hashCode()) % 4 = 1
// 结果：路由到 user_1 表
```

**优点：**
- 数据分布均匀
- 计算简单，性能好
- 适合大多数场景

**缺点：**
- 无法按范围查询
- 扩容时需要数据迁移

#### 范围分片（Range）

根据分片键的数值范围计算表后缀：

```java
// 示例：userId = 12345, tableCount = 4
// 计算：12345 % 4 = 1
// 结果：路由到 user_1 表
```

**优点：**
- 支持范围查询
- 扩容相对简单

**缺点：**
- 数据分布可能不均匀
- 需要合理设计范围

### 最佳实践

1. **分表数量选择**
   - 建议使用 2 的幂次方（2, 4, 8, 16, 32...）
   - 根据数据量预估，单表数据量建议控制在 500 万 - 1000 万条

2. **分片键选择**
   - 选择数据分布均匀的字段作为分片键
   - 避免使用自增ID作为分片键（会导致数据倾斜）
   - 推荐使用用户ID、订单ID等业务字段

3. **跨分表查询**
   - 跨分表查询会查询所有分表，性能开销大
   - 建议只在必要时使用（如：管理后台、统计查询）
   - 业务查询尽量使用单表查询（带分片键）

4. **索引设计**
   - 在分片键字段上建立索引
   - 在常用查询字段上建立索引
   - 避免在分片键上使用联合索引（可能导致跨表查询）

5. **事务处理**
   - 分表不支持跨表事务
   - 如果业务需要跨表事务，考虑使用分布式事务（如：Seata）

6. **数据迁移**
   - 扩容时需要数据迁移
   - 建议使用双写方案，逐步迁移数据
   - 迁移完成后，停止旧表写入

### 分表注意事项

1. **功能开关**：分表功能默认关闭，需要显式配置 `app.sharding.enabled=true` 启用

2. **分片键自动提取**：
   - 框架会自动拦截 Mapper 接口方法，提取分片键并设置上下文
   - 支持从方法参数上的 `@ShardingKey` 注解提取
   - 支持从实体对象中自动提取（根据 `@ShardingTable.shardingKey` 配置）
   - 支持从实体字段上的 `@ShardingKey` 注解提取（优先级最高）
   - 单表查询时，分片键必须存在，否则无法路由到正确的分表
   - **无需手动实现**：框架会自动处理，无需在业务代码中手动设置分片键

3. **分表数量**：建议为 2 的幂次方（2, 4, 8, 16...），便于后续扩容

4. **跨分表查询性能**：跨分表查询会查询所有分表，性能开销较大，建议谨慎使用

5. **元数据表**：元数据表会在首次启动时自动创建，无需手动创建

6. **读写分离**：读写分离需要配置多个数据源（read、write），并启用 `read-write-split-enabled`

7. **数据库兼容性**：表存在性检查通过查询 `sharding_metadata` 表实现，兼容所有数据库（MySQL、PostgreSQL、Oracle、达梦等）

8. **SQL 重写**：框架会自动重写 SQL 中的表名，无需手动修改 SQL

9. **上下文自动管理**：
   - 框架通过 AOP 自动管理分片上下文，无需手动设置和清理
   - 方法执行前自动设置分片键和逻辑表名
   - 方法执行后自动清理上下文（在 finally 块中）
   - 如果手动使用 `ShardingContext`，务必在 finally 块中调用 `clear()` 清理

10. **异步场景**：支持 Reactor Context，可以在异步场景中使用

11. **模板表配置**：
    - 模板表名从 `@ShardingTable` 注解的 `templateTable()` 字段读取
    - 读取时机：应用启动完成后（`ContextRefreshedEvent` 事件）
    - 读取位置：`ShardingAutoConfiguration.onApplicationEvent()` 方法
    - 读取方式：通过反射扫描 Spring 容器中所有 Bean 的 `@ShardingTable` 注解，以及配置的包路径下的所有类
    - 如果配置了 `templateTable` 且 `auto-create-tables=true`，应用启动时会自动创建分表
    - 模板表可以通过 SQL 文件自动创建（推荐），也可以先在数据库中手动创建（包含所有字段和索引）
    - 如果不配置 `templateTable`，需要手动调用 `TableManager.createTablesLike()` 创建分表

12. **自动创建分表**：
    - 自动创建功能在应用启动完成后执行（`ContextRefreshedEvent` 事件）
    - 扫描机制：
      - 首先扫描 Spring 容器中所有带有 `@ShardingTable` 注解的 Bean
      - 如果配置了 `scan-packages`，会扫描指定包路径下的所有类（包括未注册为 Bean 的实体类）
      - 合并两类扫描结果，去重后统一处理
    - 只创建配置了 `templateTable` 的分表
    - 创建前会检查表是否已存在，避免重复创建
    - 无需在业务代码中手动调用 `TableManager`
    - **实体类扫描**：如果实体类没有被注册为 Spring Bean（如 `com.tylin.springai.entity` 包下的实体），必须配置 `scan-packages` 才能被扫描到

## 注意事项

1. **事务管理**: 在事务中使用 `@DS` 注解时，确保数据源切换在事务开始前完成
2. **线程安全**: 数据源上下文使用 ThreadLocal 保证线程安全
3. **资源清理**: 手动切换数据源时，务必在 finally 块中清理上下文
4. **性能考虑**: 频繁切换数据源可能影响性能，建议合理使用
5. **连接池配置**: 为每个数据源配置合适的连接池参数
6. **数据权限**: 数据权限功能是可选的，不配置则不启用
7. **自动填充**: 继承 BaseEntity 的实体类会自动填充创建时间和更新时间
8. **逻辑删除**: BaseEntity 支持逻辑删除，删除时不会物理删除数据
9. **分表功能**: 分表功能是可选的，默认关闭，需要配置 `app.sharding.enabled=true` 启用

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
- **v1.1.0**: 添加数据权限功能，支持基于 MyBatis-Plus 的数据权限拦截器
- **v2.0.0**: 迁移到 MyBatis-Flex，添加分表功能（基于元数据的分表路由、跨表 Flux 查询、读写分离与自动建表）
