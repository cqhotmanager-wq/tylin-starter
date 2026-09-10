# Chunyuw Data Starter

`chunyuw-data-starter` 提供单库 MySQL 与原生 MyBatis 的基础数据访问能力。模块默认自动配置 HikariCP 数据源，并负责 Mapper 扫描、XML 映射、`SqlSessionFactory`、`SqlSessionTemplate` 和事务管理器，不再提供跨数据库适配、动态数据源或内置实体基类。

## Maven 坐标

```xml
<dependency>
    <groupId>com.chunyuw.data</groupId>
    <artifactId>chunyuw-data-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 支持范围

- JDK 25+
- Spring Boot 4.0+
- MySQL 单数据源
- 默认 HikariCP 连接池
- 原生 MyBatis Mapper 接口与 XML SQL
- Spring JDBC 事务管理

## 包结构

- `com.chunyuw.data.autoconfigure`：数据源与 MyBatis 自动配置
- `com.chunyuw.data.datasource`：数据源属性和条件判断
- `com.chunyuw.data.mybatis`：MyBatis 属性与扩展点
- `com.chunyuw.data.mybatis.annotation`：扫描注解
- `com.chunyuw.data.mybatis.scanner`：Mapper 扫描注册器

## 配置示例

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/example?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: example
    password: change-me
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      leak-detection-threshold: 0
      pool-name: ChunyuwHikariPool

mybatis:
  base-package: com.example.project.mapper
  mapper-locations: classpath*:mapper/**/*.xml
  type-aliases-package: com.example.project.entity
  configuration:
    map-underscore-to-camel-case: true
    cache-enabled: true
```

`spring.datasource.*` 用于 JDBC 连接信息，`spring.datasource.hikari.*` 用于连接池参数。本 starter 在检测到数据源后创建原生 MyBatis `SqlSessionFactory`、`SqlSessionTemplate` 与 `PlatformTransactionManager`。

如果需要显式指定 Mapper 扫描包，可在启动类或配置类上添加：

```java
import com.chunyuw.data.mybatis.annotation.EnableMybatisScanner;

@EnableMybatisScanner(basePackages = "com.example.project.mapper")
```

如果需要进一步定制 MyBatis 全局配置，可实现 `com.chunyuw.data.mybatis.ConfigurationCustomizer`。

## Mapper 使用示例

Mapper 接口：

```java
package com.example.project.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * 用户 Mapper。
 *
 * @author chunyuw
 */
public interface UserMapper {

    /**
     * 根据用户 ID 查询用户名。
     *
     * @param id 用户 ID
     * @return 用户名
     */
    String selectNameById(@Param("id") Long id);
}
```

XML 映射：

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper
        PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "https://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.example.project.mapper.UserMapper">
    <select id="selectNameById" parameterType="long" resultType="string">
        SELECT username
        FROM sys_user
        WHERE id = #{id}
    </select>
</mapper>
```

## 自动配置入口

自动配置入口位于：

```text
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

当前只导入：

```text
com.chunyuw.data.autoconfigure.DataSourceAutoConfiguration
com.chunyuw.data.autoconfigure.MybatisAutoConfiguration
```

## 迁移说明

本次收敛是一次不兼容变更：

- 不再提供达梦数据库驱动或配置示例。
- 不再提供 PostgreSQL 驱动、类型处理器或向量字段支持。
- 不再提供 PgVector 相关类型处理器。
- 不再提供动态数据源、数据源切换注解、路由数据源或切换 AOP。
- 不再提供 `com.chunyuw.data.entity` 包下的基础实体类。
- 不再提供 MyBatis-Plus、分页拦截器、`BaseMapper`、`IService`、`QueryWrapper` 或自动填充扩展点。

旧项目迁移时，请在业务项目内自行定义实体模型和审计字段；数据访问统一改为原生 Mapper 接口和 XML SQL；分页、逻辑删除、自动填充等行为由业务 SQL、应用服务或专用组件实现。
