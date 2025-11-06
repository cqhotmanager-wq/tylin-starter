package com.tylin.security.config;


import com.tylin.jwt.util.JwtTokenProvider;
import com.tylin.security.factory.UserDetailsServiceFactory;
import com.tylin.security.filters.JsonLoginAuthenticationFilter;
import com.tylin.security.filters.RefreshTokenAuthenticationFilter;
import com.tylin.security.filters.SecurityJwtAuthenticationFilter;
import com.tylin.security.filters.SingleSignOnFilter;
import com.tylin.security.handler.JsonAccessDeniedHandler;
import com.tylin.security.handler.JsonAuthenticationEntryPoint;
import com.tylin.security.properties.SecurityProperties;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * Spring Security 自动配置类
 * <p>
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
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Slf4j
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
     * <p>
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
     * <p>
     * 用于创建自定义UserDetailsService实例
     * 通过反射机制根据配置的类名创建用户服务
     *
     * @return UserDetailsServiceFactory实例
     */
    @Bean
    public UserDetailsServiceFactory userDetailsServiceFactory() {
        return new UserDetailsServiceFactory(securityProperties);
    }


    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }


    @Bean
    public JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint() {
        return new JsonAuthenticationEntryPoint();
    }

    @Bean
    public JsonAccessDeniedHandler jsonAccessDeniedHandler() {
        return new JsonAccessDeniedHandler();
    }

    /**
     * JWT认证过滤器Bean
     * 集成tylin-jwt-starter的JWT功能
     */
    @Bean
    @ConditionalOnMissingBean(SecurityJwtAuthenticationFilter.class)
    public SecurityJwtAuthenticationFilter securityJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) throws Exception {
        return new SecurityJwtAuthenticationFilter(jwtTokenProvider);
    }

    /**
     * 刷新token认证过滤器Bean
     * 处理刷新token请求，生成新的访问token和刷新token
     */
    @Bean
    @ConditionalOnMissingBean(RefreshTokenAuthenticationFilter.class)
    public RefreshTokenAuthenticationFilter refreshTokenAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
                                                                             UserDetailsServiceFactory factory) throws Exception {
        return new RefreshTokenAuthenticationFilter(jwtTokenProvider, factory.createUserDetailsService());
    }

    /**
     * 单点登录过滤器Bean
     * 处理外部系统的单点登录请求，支持从URL参数中提取base64编码的username
     */
    @Bean
    @ConditionalOnMissingBean(SingleSignOnFilter.class)
    public SingleSignOnFilter singleSignOnFilter(JwtTokenProvider jwtTokenProvider,
                                                 SecurityProperties securityProperties,
                                                 UserDetailsServiceFactory factory) throws Exception {
        return new SingleSignOnFilter(jwtTokenProvider,securityProperties,factory.createUserDetailsService());
    }


    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsServiceFactory factory) throws Exception {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(factory.createUserDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 使用配置的允许源，如果没有配置则添加默认值
        List<String> allowedOrigins = securityProperties.getCors().getAllowedOrigins();
        if (allowedOrigins.isEmpty()) {
            // 默认允许所有源，开发环境下更灵活
            configuration.addAllowedOriginPattern("*");
        } else {
            // 使用allowedOriginPatterns替代allowedOrigins，避免安全警告
            for (String origin : allowedOrigins) {
                if (origin.contains("*") || origin.contains("?")) {
                    configuration.addAllowedOriginPattern(origin);
                } else {
                    configuration.addAllowedOriginPattern(origin);
                }
            }
        }
        
        // 设置允许的HTTP方法
        configuration.setAllowedMethods(securityProperties.getCors().getAllowedMethods());
        // 设置允许的请求头
        configuration.setAllowedHeaders(securityProperties.getCors().getAllowedHeaders());
        // 设置是否允许携带凭证
        configuration.setAllowCredentials(securityProperties.getCors().isAllowCredentials());
        // 设置预检请求结果缓存时间
        configuration.setMaxAge(securityProperties.getCors().getMaxAge());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * 安全过滤器链Bean
     * <p>
     * 配置Spring Security的安全规则，包括：
     * - JWT认证集成
     * - JSON异常处理
     * - 路径权限控制
     * - 禁用默认认证方式
     *
     * @param http                         HttpSecurity配置对象
     * @param jsonAuthenticationEntryPoint JSON异常处理器
     * @param jwtAuthenticationFilter      JWT认证过滤器
     * @return SecurityFilterChain实例
     * @throws Exception 配置过程中可能抛出的异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationManager authenticationManager,
                                                   JwtTokenProvider jwtTokenProvider,
                                                   JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint,
                                                   JsonAccessDeniedHandler jsonAccessDeniedHandler,
                                                   SecurityJwtAuthenticationFilter jwtAuthenticationFilter,
                                                   RefreshTokenAuthenticationFilter refreshTokenAuthenticationFilter,
                                                   SingleSignOnFilter singleSignOnFilter) throws Exception {
        JsonLoginAuthenticationFilter loginFilter = new JsonLoginAuthenticationFilter(authenticationManager, jwtTokenProvider);
        // 将字符串路径转换为RequestMatcher对象
        List<AntPathRequestMatcher> permitAllMatchers = securityProperties.getPermitAllPaths().stream()
                .map(AntPathRequestMatcher::new)
                .collect(Collectors.toList());
        
        // 自动添加单点登录路径到放行路径列表
        String ssoLoginPath = securityProperties.getSingleSignOn().getLoginPath();
        permitAllMatchers.add(new AntPathRequestMatcher(ssoLoginPath));
        log.info("已将单点登录路径添加到放行列表: {}", ssoLoginPath);

        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())
                // 配置HTTP请求授权规则
                .authorizeHttpRequests(authorize -> authorize
                        // 放行路径无需认证
                        .requestMatchers(permitAllMatchers.toArray(new AntPathRequestMatcher[0]))
                        .permitAll()
                        // 其他所有请求都需要认证
                        .anyRequest().authenticated()
                ).exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jsonAuthenticationEntryPoint)
                        .accessDeniedHandler(jsonAccessDeniedHandler)
                )// 添加JWT认证过滤器
                .addFilterAfter(loginFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(refreshTokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(singleSignOnFilter, UsernamePasswordAuthenticationFilter.class);


        return http.build();
    }
}