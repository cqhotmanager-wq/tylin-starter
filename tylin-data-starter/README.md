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

基于 MyBatis-Flex + JDBC 的分表路由、跨表 Flux 查询、读写分离与自动建表功能。

### 启用分表功能

在 `application.yml` 中配置：

```yaml
app:
  sharding:
    enabled: true  # 启用分表功能
    default-table-count: 4  # 默认分表数量
    default-strategy: hash  # 默认分片策略：hash（哈希）、range（范围）
    read-write-split-enabled: true  # 启用读写分离
```

### 元数据表结构

系统会自动创建 `sharding_metadata` 表，包含以下字段：

- `logic_table`: 逻辑表名
- `physical_table`: 物理表名
- `sharding_key`: 分片键值
- `table_index`: 分表索引
- `start_time`: 开始时间（用于时间范围分片）
- `end_time`: 结束时间（用于时间范围分片）
- `db_name`: 数据库名称

### 使用示例

#### 1. 实体类配置

```java
import com.mybatisflex.annotation.Table;
import com.tylin.data.sharding.annotation.ShardingTable;
import lombok.Data;

@Data
@ShardingTable(value = "user", strategy = "hash", tableCount = 4, shardingKey = "id")
@Table("user")
public class User {
    private Long id;
    private String username;
    private String email;
    // ...
}
```

#### 2. Mapper 配置

```java
import com.mybatisflex.core.BaseMapper;
import com.tylin.data.sharding.annotation.ShardingKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 分片键通过参数传递
    User selectById(@ShardingKey @Param("id") Long id);
}
```

#### 3. Service 使用

```java
import com.tylin.data.sharding.query.FluxQueryService;
import com.tylin.data.sharding.table.TableManager;
import com.tylin.data.sharding.context.ShardingContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private FluxQueryService fluxQueryService;
    
    @Autowired
    private TableManager tableManager;
    
    /**
     * 单表查询（自动路由）
     */
    public User getUser(Long id) {
        // 自动根据 id 路由到对应的分表（如：user_0, user_1, user_2, user_3）
        return userMapper.selectById(id);
    }
    
    /**
     * 跨分表查询（支持分页）
     */
    public Flux<User> findAllUsers(int pageNumber, int pageSize) {
        return fluxQueryService.queryAcrossTables(
            "user",
            physicalTableName -> {
                // 设置物理表名到上下文
                ShardingContext.ShardingInfo context = ShardingContext.create();
                context.setPhysicalTable(physicalTableName);
                try {
                    return userMapper.selectList(null);
                } finally {
                    ShardingContext.clear();
                }
            },
            pageNumber,
            pageSize,
            Comparator.comparing(User::getId)
        );
    }
    
    /**
     * 跨分表查询（不分页）
     */
    public Flux<User> findAllUsers() {
        return fluxQueryService.queryAcrossTables(
            "user",
            physicalTableName -> {
                ShardingContext.ShardingInfo context = ShardingContext.create();
                context.setPhysicalTable(physicalTableName);
                try {
                    return userMapper.selectList(null);
                } finally {
                    ShardingContext.clear();
                }
            },
            Comparator.comparing(User::getId)
        );
    }
    
    /**
     * 根据数据库名查询
     */
    public Flux<User> findUsersByDb(String dbName) {
        return fluxQueryService.queryByDb(
            "user",
            dbName,
            physicalTableName -> {
                ShardingContext.ShardingInfo context = ShardingContext.create();
                context.setPhysicalTable(physicalTableName);
                context.setDbName(dbName);
                try {
                    return userMapper.selectList(null);
                } finally {
                    ShardingContext.clear();
                }
            }
        );
    }
    
    /**
     * 自动建表
     */
    public void createShardingTables() {
        String templateTable = "user_template";
        List<String> physicalTables = List.of("user_0", "user_1", "user_2", "user_3");
        int successCount = tableManager.createTablesLike(templateTable, physicalTables);
        log.info("成功创建 {} 个分表", successCount);
    }
}
```

#### 4. 读写分离

```java
import com.tylin.data.annotation.DS;
import org.springframework.stereotype.Service;

@Service
public class UserReadService {
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 读操作（使用读数据源）
     */
    @DS("read")
    public User getUser(Long id) {
        return userMapper.selectById(id);
    }
    
    /**
     * 写操作（使用写数据源）
     */
    @DS("write")
    public void saveUser(User user) {
        userMapper.insert(user);
    }
}
```

### 分表核心组件

1. **ShardingContext**: 基于 Reactor Context 和 ThreadLocal 的分片上下文管理
2. **FluxShardingInterceptor**: MyBatis 拦截器，自动重写 SQL 中的表名
3. **FluxTableRouter**: 表路由器，根据分片键路由到对应的物理表
4. **FluxQueryService**: 跨分表查询服务，支持 Flux 流式查询和分页
5. **TableManager**: 表管理器，支持基于模板表自动创建分表
6. **FluxRoutingDataSource**: 路由数据源，支持读写分离

### 分表注意事项

1. 分表功能默认关闭，需要显式配置 `app.sharding.enabled=true` 启用
2. 分片键必须存在，否则无法路由到正确的分表
3. 分表数量建议为 2 的幂次方（2, 4, 8, 16...）
4. 跨分表查询会查询所有分表，性能开销较大，建议谨慎使用
5. 元数据表会在首次启动时自动创建
6. 读写分离需要配置多个数据源（read、write）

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
