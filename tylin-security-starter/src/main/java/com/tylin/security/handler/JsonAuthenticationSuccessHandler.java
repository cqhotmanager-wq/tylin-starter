package com.tylin.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.tylin.common.response.ApiResponse;
import com.tylin.jwt.util.JwtTokenProvider;
import com.tylin.security.domain.response.LoginResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JSON格式认证成功处理器
 * <p>
 * 当用户登录认证成功时，生成JWT token并返回JSON格式的响应
 * 集成tylin-jwt-starter的JWT功能，提供无状态的认证方案
 * 
 * <p>主要功能：
 * <ul>
 *   <li>认证成功后生成JWT token</li>
 *   <li>从认证信息中提取用户角色</li>
 *   <li>返回统一的JSON格式响应</li>
 * </ul>
 * 
 * <p>响应格式：
 * <pre>
 * {
 *   "code": 200,
 *   "msg": "success",
 *   "data": "&lt;jwt-token&gt;"
 * }
 * </pre>
 *
 * @author reagan
 * @since 1.0.0
 * @see org.springframework.security.web.authentication.AuthenticationSuccessHandler
 * @see com.tylin.jwt.util.JwtTokenProvider
 */
public class JsonAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    /**
     * JSON对象映射器
     * 用于生成JSON响应数据
     */
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * JWT Token提供者
     * 用于生成JWT token
     */
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 构造函数
     * 
     * @param jwtTokenProvider JWT Token提供者实例
     */
    public JsonAuthenticationSuccessHandler(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }


    /**
     * 处理认证成功的情况
     * <p>
     * 当用户登录认证成功时调用此方法，生成访问token和刷新token并返回
     * 
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param authentication 认证信息
     * @throws IOException IO异常
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        String username = authentication.getName();
        
        // 获取权限列表
        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        // 生成访问token和刷新token
        String accessToken = jwtTokenProvider.generateToken(username, authorities);
        String refreshToken = jwtTokenProvider.generateRefreshToken(username);
        
        // 计算过期时间（秒）
        long accessExpiresIn = jwtTokenProvider.getExpirationTime(accessToken) / 1000 - System.currentTimeMillis() / 1000;
        long refreshExpiresIn = jwtTokenProvider.getExpirationTime(refreshToken) / 1000 - System.currentTimeMillis() / 1000;
        
        // 构建响应
        LoginResponse loginResponse = LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(accessExpiresIn)
                .refreshExpiresIn(refreshExpiresIn)
                .build();
        
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.success(loginResponse)));
    }
}
