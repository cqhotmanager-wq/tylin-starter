package com.tylin.security.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

/**
 * Spring Security 自动配置属性类
 * 
 * 用于配置安全相关的属性，包括：
 * - 放行路径配置
 * - 自定义用户服务类配置
 * - 默认用户信息配置
 * 
 * @author reagan
 * @since 1.0.0
 */
@Validated
@Data
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    /**
     * 放行路径列表
     * 
     * 配置的路径将无需认证即可访问，支持Ant风格的路径模式匹配
     * 例如：/api/public/**, /static/**, /health 等
     * 
     * @see org.springframework.util.AntPathMatcher
     */
    @NotEmpty(message = "至少配置一个放行路径")
    private List<String> permitAllPaths = new ArrayList<>();

    /**
     * 自定义UserDetailsService类名（可选）
     * 
     * 如果配置了此属性，框架将使用反射创建指定类的实例作为UserDetailsService
     * 如果不配置，将使用默认的DefaultUserDetailsService
     * 
     * 示例：com.example.app.service.CustomUserDetailsService
     */
    private String userServiceClass;

    /**
     * 默认用户配置
     * 
     * 当没有配置自定义用户服务时，使用此配置创建默认用户
     * 主要用于开发环境或简单的应用场景
     */
    private User user = new User();

    /**
     * 默认用户信息配置类
     * 
     * 包含用户名、密码和角色信息
     */
    @Data
    public static class User {
        /**
         * 默认用户名
         */
        private String name = "admin";
        
        /**
         * 默认用户密码
         * 注意：密码会被BCryptPasswordEncoder加密
         */
        private String password = "admin123";
        
        /**
         * 默认用户角色
         * 多个角色用逗号分隔，如：ADMIN,USER
         * 框架会自动添加ROLE_前缀，如ADMIN会变成ROLE_ADMIN
         */
        private String roles = "ADMIN";
    }
}