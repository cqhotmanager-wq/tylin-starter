package com.tylin.security.config;


import com.tylin.security.condition.OnCustomUserServiceCondition;
import com.tylin.security.condition.OnMissingCustomUserServiceCondition;
import com.tylin.security.factory.UserDetailsServiceFactory;
import com.tylin.security.properties.SecurityProperties;
import com.tylin.security.service.DefaultUserDetailsService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring Security 自动配置类
 * 
 * 提供Spring Security的自动配置功能，包括：
 * - UserDetailsService的动态加载（自定义或默认）
 * - 密码编码器配置
 * - 安全过滤器链配置
 * - 路径权限配置
 * 
 * @author reagan
 * @since 1.0.0
 */
@Configuration
@EnableWebSecurity
@ConditionalOnWebApplication
@ConditionalOnClass({EnableWebSecurity.class, SecurityFilterChain.class})
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityAutoConfiguration {
    
    /**
     * 安全配置属性
     */
    private final SecurityProperties securityProperties;
    
    /**
     * 构造函数注入安全配置属性
     * 
     * @param securityProperties 安全配置属性
     */
    public SecurityAutoConfiguration(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }
    
    /**
     * 密码编码器Bean
     * 
     * 使用BCrypt算法进行密码加密，这是Spring Security推荐的密码加密方式
     * BCrypt具有自动加盐、不可逆等特点，安全性较高
     * 
     * @return BCryptPasswordEncoder实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * 用户服务工厂Bean
     * 
     * 用于创建自定义UserDetailsService实例
     * 通过反射机制根据配置的类名创建用户服务
     * 
     * @return UserDetailsServiceFactory实例
     */
    @Bean
    public UserDetailsServiceFactory userDetailsServiceFactory() {
        return new UserDetailsServiceFactory(securityProperties);
    }
    
    /**
     * 自定义用户服务Bean
     * 
     * 当配置了自定义用户服务类名时，此Bean会被创建
     * 使用工厂模式创建自定义UserDetailsService实例
     * 
     * @param factory 用户服务工厂
     * @return 自定义UserDetailsService实例
     * @throws Exception 创建用户服务时可能抛出的异常
     */
    @Bean
    @Conditional(OnCustomUserServiceCondition.class)
    public UserDetailsService customUserDetailsService(UserDetailsServiceFactory factory) throws Exception {
        return factory.createUserDetailsService();
    }
    
    /**
     * 默认用户服务Bean
     * 
     * 当没有配置自定义用户服务时，此Bean会被创建
     * 使用配置的默认用户信息创建UserDetailsService
     * 
     * @param passwordEncoder 密码编码器
     * @return 默认UserDetailsService实例
     */
    @Bean
    @Conditional(OnMissingCustomUserServiceCondition.class)
    @ConditionalOnMissingBean(UserDetailsService.class)
    public UserDetailsService defaultUserDetailsService(PasswordEncoder passwordEncoder) {
        return new DefaultUserDetailsService(securityProperties, passwordEncoder);
    }
    
    /**
     * 安全过滤器链Bean
     * 
     * 配置Spring Security的安全规则，包括：
     * - 路径权限控制（放行路径和需要认证的路径）
     * - 表单登录配置
     * - 登出配置
     * - CSRF保护配置
     * 
     * @param http HttpSecurity配置对象
     * @return SecurityFilterChain实例
     * @throws Exception 配置过程中可能抛出的异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 将字符串路径转换为RequestMatcher对象
        List<RequestMatcher> permitAllMatchers = convertToRequestMatchers(securityProperties.getPermitAllPaths());
        
        http
            // 配置HTTP请求授权规则
            .authorizeHttpRequests(authorize -> authorize
                // 放行路径无需认证
                .requestMatchers(permitAllMatchers.toArray(new RequestMatcher[0]))
                    .permitAll()
                // 其他所有请求都需要认证
                .anyRequest().authenticated()
            )
            // 配置表单登录
            .formLogin(form -> form
                .loginPage("/login")           // 登录页面路径
                .permitAll()                   // 允许所有人访问登录页面
                .defaultSuccessUrl("/home", true) // 登录成功后跳转的页面
            )
            // 配置登出
            .logout(logout -> logout
                .permitAll()                   // 允许所有人登出
                .logoutSuccessUrl("/login?logout") // 登出成功后跳转的页面
            )
            // 禁用CSRF保护（可根据需要调整）
            .csrf(csrf -> csrf.disable());
        
        return http.build();
    }
    
    /**
     * 将字符串路径列表转换为RequestMatcher列表
     * 
     * Spring Security 6.x中，requestMatchers方法需要RequestMatcher对象
     * 此方法将字符串路径转换为AntPathRequestMatcher对象
     * 
     * @param paths 字符串路径列表
     * @return RequestMatcher列表
     */
    private List<RequestMatcher> convertToRequestMatchers(List<String> paths) {
        return paths.stream()
                .map(AntPathRequestMatcher::new)
                .collect(Collectors.toList());
    }
}