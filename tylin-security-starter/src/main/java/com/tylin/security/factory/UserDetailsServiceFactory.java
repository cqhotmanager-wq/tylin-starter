package com.tylin.security.factory;


import com.tylin.security.properties.SecurityProperties;
import com.tylin.security.service.DefaultUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import java.lang.reflect.Constructor;

/**
 * 用户服务工厂类
 * 
 * 负责根据配置创建自定义UserDetailsService实例
 * 使用反射机制动态创建用户服务，支持运行时指定用户服务类
 * 
 * @author reagan
 * @since 1.0.0
 */
public class UserDetailsServiceFactory {

    /**
     * 安全配置属性
     */
    private final SecurityProperties securityProperties;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 构造函数注入安全配置属性
     * 
     * @param securityProperties 安全配置属性
     */
    public UserDetailsServiceFactory(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    /**
     * 创建用户服务实例
     * 
     * 根据配置的用户服务类名创建UserDetailsService实例
     * 如果配置了自定义用户服务类名，则创建自定义用户服务
     * 如果没有配置，则返回null，由默认用户服务处理
     * 
     * @return UserDetailsService实例，如果没有配置自定义服务则返回null
     * @throws Exception 创建用户服务时可能抛出的异常
     */
    public UserDetailsService createUserDetailsService() throws Exception {
        String userServiceClass = securityProperties.getUserServiceClass();
        // 如果配置了自定义用户服务类名，则创建自定义用户服务
        if (StringUtils.hasText(userServiceClass)) {
            return createCustomUserService(userServiceClass);
        }

        // 如果没有配置自定义用户服务，返回null，使用默认用户服务
        return new DefaultUserDetailsService(securityProperties, passwordEncoder);
    }

    /**
     * 创建自定义用户服务实例
     * 
     * 使用反射机制根据类名创建UserDetailsService实例
     * 会验证类是否实现了UserDetailsService接口
     * 
     * @param className 用户服务类的全限定名
     * @return UserDetailsService实例
     * @throws Exception 创建过程中可能抛出的异常
     */
    private UserDetailsService createCustomUserService(String className) throws Exception {
        try {
            // 加载指定的类
            Class<?> clazz = Class.forName(className);
            
            // 验证类是否实现了UserDetailsService接口
            if (!UserDetailsService.class.isAssignableFrom(clazz)) {
                throw new IllegalArgumentException("类 " + className + " 必须实现 UserDetailsService 接口");
            }

            // 获取无参构造函数并创建实例
            Constructor<?> constructor = clazz.getConstructor();
            return (UserDetailsService) constructor.newInstance();
            
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("找不到用户服务类: " + className, e);
        }
    }
}