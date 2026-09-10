package com.chunyuw.security.filters;

import com.chunyuw.jwt.util.JwtTokenProvider;
import com.chunyuw.security.domain.param.UserLoginParam;
import com.chunyuw.security.handler.JsonAuthenticationFailureHandler;
import com.chunyuw.security.handler.JsonAuthenticationSuccessHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/**
 * JSON格式登录认证过滤器
 * <p>
 * 继承自UsernamePasswordAuthenticationFilter，提供JSON格式的登录认证功能
 * 该过滤器会拦截POST请求到/auth/login路径，解析JSON格式的登录参数
 *
 * <p>主要功能：
 * <ul>
 *   <li>解析JSON格式的登录请求体</li>
 *   <li>创建认证token并交给认证管理器处理</li>
 *   <li>集成JWT token生成功能</li>
 *   <li>提供统一的JSON格式响应</li>
 * </ul>
 *
 * <p>请求格式：
 * <pre>
 * POST /auth/login
 * Content-Type: application/json
 *
 * {
 *   "username": "admin",
 *   "password": "admin123"
 * }
 * </pre>
 *
 * @author reagan
 * @see org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
 * @see com.chunyuw.security.domain.param.UserLoginParam
 * @since 1.0.0
 */
@Slf4j
public class JsonLoginAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    /**
     * JSON对象映射器
     * 用于解析和生成JSON数据
     */
    private final ObjectMapper objectMapper;

    /**
     * 构造函数
     *
     * @param authenticationManager 认证管理器
     * @param jwtTokenProvider      JWT Token提供者
     */
    public JsonLoginAuthenticationFilter(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        super.setAuthenticationManager(authenticationManager);
        this.objectMapper = objectMapper;

        this.setAuthenticationSuccessHandler(new JsonAuthenticationSuccessHandler(jwtTokenProvider, objectMapper));
        this.setAuthenticationFailureHandler(new JsonAuthenticationFailureHandler());

        // 设置登录 URL
        this.setFilterProcessesUrl("/auth/login");
    }

    /**
     * 尝试进行认证
     * <p>
     * 从请求体中解析JSON格式的登录参数，
     * 创建认证token并交给认证管理器处理
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @return 认证结果
     * @throws AuthenticationException 认证异常
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response) throws AuthenticationException {
        try {
            UserLoginParam loginParam = objectMapper.readValue(request.getInputStream(), UserLoginParam.class);
            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(loginParam.getUsername(), loginParam.getPassword());

            setDetails(request, authRequest);

            return this.getAuthenticationManager().authenticate(authRequest);

        } catch (IOException e) {
            throw new RuntimeException("解析登录请求失败", e);
        }
    }


}
