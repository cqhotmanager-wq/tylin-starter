# Tylin Security Starter 使用说明

## 概述

Tylin Security Starter 是一个基于 Spring Security 的自动配置模块，主要功能是实现 `UserDetailsService` 的动态加载，支持自定义用户服务或使用默认用户服务。

## 核心功能

### 1. UserDetailsService 动态加载
- **自定义用户服务**：通过配置 `user-service-class` 属性指定自定义的 `UserDetailsService` 实现类
- **默认用户服务**：当没有配置自定义用户服务时，自动使用默认的 `UserDetailsService`，支持配置默认用户信息

### 2. 路径权限配置
- 支持配置放行路径，无需认证即可访问
- 使用 Ant 风格的路径模式匹配

## 配置说明

### 基础配置

```yaml
app:
  security:
    # 放行路径配置（必填）
    permit-all-paths:
      - /api/public/**
      - /static/**
      - /health
      - /login
      - /actuator/**
    
    # 自定义用户服务类（可选）
    user-service-class: com.example.app.service.CustomUserService
    
    # 默认用户配置（当没有自定义用户服务时使用）
    user:
      name: admin
      password: admin123
      roles: ADMIN,USER
```

### 配置项说明

| 配置项 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| `permit-all-paths` | List<String> | 是 | - | 放行路径列表，支持 Ant 风格匹配 |
| `user-service-class` | String | 否 | - | 自定义 UserDetailsService 类名 |
| `user.name` | String | 否 | admin | 默认用户名 |
| `user.password` | String | 否 | admin123 | 默认用户密码 |
| `user.roles` | String | 否 | ADMIN | 默认用户角色，多个角色用逗号分隔 |

## 使用方式

### 方式一：使用默认用户服务

```yaml
app:
  security:
    permit-all-paths:
      - /api/public/**
      - /static/**
      - /health
      - /login
    user:
      name: myadmin
      password: mypassword
      roles: ADMIN,USER
```

**特点：**
- 不需要编写任何代码
- 使用内存中的默认用户
- 适合开发环境或简单应用

### 方式二：使用自定义用户服务

#### 1. 创建自定义 UserDetailsService

```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 从数据库或其他数据源加载用户信息
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        
        return org.springframework.security.core.userdetails.User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRoles().toArray(new String[0]))
            .build();
    }
}
```

#### 2. 配置自定义用户服务

```yaml
app:
  security:
    permit-all-paths:
      - /api/public/**
      - /static/**
      - /health
      - /login
    user-service-class: com.example.app.service.CustomUserDetailsService
```

**特点：**
- 支持从数据库加载用户信息
- 支持复杂的用户权限管理
- 适合生产环境

## 工作原理

### 1. 条件加载机制

框架使用 Spring 的条件注解来实现 `UserDetailsService` 的动态加载：

- **OnCustomUserServiceCondition**：当配置了 `user-service-class` 时生效
- **OnMissingCustomUserServiceCondition**：当没有配置 `user-service-class` 时生效

### 2. 自动配置流程

1. 检查是否配置了 `user-service-class`
2. 如果配置了，使用 `UserDetailsServiceFactory` 创建自定义用户服务
3. 如果没有配置，使用 `DefaultUserDetailsService` 作为默认用户服务
4. 自动配置 Spring Security 的安全过滤器链

### 3. 核心组件

- **SecurityProperties**：配置属性类
- **SecurityAutoConfiguration**：自动配置类
- **UserDetailsServiceFactory**：用户服务工厂
- **DefaultUserDetailsService**：默认用户服务实现
- **OnCustomUserServiceCondition**：自定义用户服务条件
- **OnMissingCustomUserServiceCondition**：默认用户服务条件

## 示例项目

### 1. 简单配置示例

```yaml
app:
  security:
    permit-all-paths:
      - /api/public/**
      - /static/**
      - /health
      - /login
    user:
      name: admin
      password: admin123
      roles: ADMIN
```

### 2. 自定义用户服务示例

```java
@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        
        return org.springframework.security.core.userdetails.User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRoles().toArray(new String[0]))
            .build();
    }
}
```

```yaml
app:
  security:
    permit-all-paths:
      - /api/public/**
      - /static/**
      - /health
      - /login
    user-service-class: com.example.app.service.DatabaseUserDetailsService
```

## 注意事项

1. **路径配置**：`permit-all-paths` 是必填项，至少需要配置一个放行路径
2. **用户服务类**：自定义用户服务类必须实现 `UserDetailsService` 接口
3. **密码编码**：框架自动配置了 `BCryptPasswordEncoder`，建议使用 BCrypt 加密密码
4. **角色配置**：角色名称会自动添加 `ROLE_` 前缀，如 `ADMIN` 会变成 `ROLE_ADMIN`

## 扩展功能

如果需要更复杂的安全配置，可以：

1. 创建自定义的 `SecurityFilterChain` Bean
2. 继承 `SecurityAutoConfiguration` 类
3. 使用 `@ConditionalOnProperty` 注解实现更细粒度的条件控制

## 总结

Tylin Security Starter 通过简单的配置即可实现 Spring Security 的自动配置，主要解决了 `UserDetailsService` 的动态加载问题，让开发者可以灵活选择使用默认用户服务或自定义用户服务，大大简化了 Spring Security 的集成工作。
