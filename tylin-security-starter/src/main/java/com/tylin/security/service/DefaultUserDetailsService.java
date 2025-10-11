package com.tylin.security.service;

import com.tylin.security.properties.SecurityProperties;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

/**
 * 默认用户服务实现类
 * 
 * 当没有配置自定义UserDetailsService时，使用此默认实现
 * 从配置文件中读取默认用户信息，创建内存中的用户
 * 主要用于开发环境或简单的应用场景
 * 
 * @author reagan
 * @since 1.0.0
 */
public class DefaultUserDetailsService implements UserDetailsService {
    
    /**
     * 安全配置属性
     */
    private final SecurityProperties securityProperties;
    
    /**
     * 密码编码器
     */
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 构造函数注入依赖
     * 
     * @param securityProperties 安全配置属性
     * @param passwordEncoder 密码编码器
     */
    public DefaultUserDetailsService(SecurityProperties securityProperties, PasswordEncoder passwordEncoder) {
        this.securityProperties = securityProperties;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * 根据用户名加载用户信息
     * 
     * 从配置中读取默认用户信息，如果用户名匹配则返回用户详情
     * 密码会被自动加密处理
     * 
     * @param username 用户名
     * @return UserDetails 用户详情对象
     * @throws UsernameNotFoundException 当用户不存在时抛出异常
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 获取配置的默认用户信息
        SecurityProperties.User userConfig = securityProperties.getUser();
        
        // 检查用户名是否匹配
        if (userConfig.getName().equals(username)) {
            // 解析角色配置，支持权限字符串
            String[] roleArray = userConfig.getRoles().split(",");
            List<String> authorities = new ArrayList<>();
            
            for (String role : roleArray) {
                String trimmedRole = role.trim();
                if (trimmedRole.startsWith("ROLE_")) {
                    // 已经是角色格式，直接添加
                    authorities.add(trimmedRole);
                } else if (trimmedRole.contains(":")) {
                    // 权限字符串格式，直接添加
                    authorities.add(trimmedRole);
                } else {
                    // 普通角色，添加ROLE_前缀
                    authorities.add("ROLE_" + trimmedRole);
                }
            }
            
            return User.builder()
                .username(userConfig.getName())                                    // 设置用户名
                .password(passwordEncoder.encode(userConfig.getPassword()))       // 加密密码
                .authorities(authorities.toArray(new String[0]))                   // 设置权限列表
                .build();
        }
        
        // 如果用户名不匹配，抛出用户不存在异常
        throw new UsernameNotFoundException("用户不存在: " + username);
    }
}