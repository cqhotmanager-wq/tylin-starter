package com.tylin.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.common.response.ApiResponse;
import com.tylin.jwt.util.JwtTokenProvider;
import com.tylin.security.domain.response.LoginResponse;
import com.tylin.security.factory.UserDetailsServiceFactory;
import com.tylin.security.properties.SecurityProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;

/**
 * 单点登录过滤器
 * <p>
 * 用于处理来自外部系统的单点登录请求，支持从URL参数中提取base64编码的username
 * 完全信任外部系统提供的username，直接生成JWT token并返回
 * 
 * <p>请求格式：
 * <pre>
 * GET /sso/login?username=base64encodedusername
 * </pre>
 * 
 * <p>响应格式：
 * <pre>
 * {
 *   "code": 200,
 *   "msg": "success",
 *   "data": {
 *     "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
 *     "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
 *     "expiresIn": 3600,
 *     "refreshExpiresIn": 7200
 *   }
 * }
 * </pre>
 *
 * @author reagan
 * @since 1.0.0
 */
@Slf4j
public class SingleSignOnFilter extends OncePerRequestFilter {

    /**
     * JSON对象映射器
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * JWT Token提供者
     */
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 用户详情服务，用于获取用户信息和权限
     */
    private final UserDetailsService userDetailsService;

    /**
     * 单点登录路径
     */
    private final String ssoLoginPath;

    /**
     * 构造函数
     *
     * @param jwtTokenProvider JWT Token提供者实例
     * @param securityProperties 安全配置属性
     * @param userDetailsService 用户详情服务实例
     */
    public SingleSignOnFilter(JwtTokenProvider jwtTokenProvider,SecurityProperties securityProperties, UserDetailsService userDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        /**
         * 安全配置属性
         */
        this.userDetailsService = userDetailsService;
        this.ssoLoginPath = securityProperties != null && securityProperties.getSingleSignOn() != null 
                ? securityProperties.getSingleSignOn().getLoginPath() 
                : "/sso/login";
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 检查是否是单点登录请求
        if (ssoLoginPath.equals(request.getRequestURI()) && "GET".equals(request.getMethod())) {
            handleSsoRequest(request, response);
            return;
        }

        // 不是单点登录请求，继续过滤链
        filterChain.doFilter(request, response);
    }

    /**
     * 处理单点登录请求
     *
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @throws IOException IO异常
     */
    private void handleSsoRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 从URL参数中获取base64编码的username
            String base64Username = request.getParameter("username");
            
            if (base64Username == null || base64Username.isEmpty()) {
                sendErrorResponse(response, "缺少username参数");
                return;
            }

            // 解码base64 username
            String username = decodeBase64(base64Username);
            
            if (username == null || username.isEmpty()) {
                sendErrorResponse(response, "无效的base64编码username");
                return;
            }

            log.info("单点登录请求：username={}", username);

            // 声明需要在整个方法中使用的变量
            UsernamePasswordAuthenticationToken auth = null;
            String accessToken = null;
            String refreshToken = null;
            long accessExpiresIn = 0;
            long refreshExpiresIn = 0;

            // 检查是否配置了UserDetailsService
            if (userDetailsService != null) {
                // 使用UserDetailsService获取用户信息和权限（完全信任username）
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    
                    // 创建认证对象并设置到安全上下文
                    auth = new UsernamePasswordAuthenticationToken(
                            userDetails, 
                            null, 
                            userDetails.getAuthorities()
                    );
                    
                    // 从userDetails中提取权限列表
                    List<String> authorities = new ArrayList<>();
                    userDetails.getAuthorities().forEach(authority -> {
                        authorities.add(authority.getAuthority());
                    });
                    
                    // 生成访问token和刷新token
                    accessToken = jwtTokenProvider.generateToken(username, authorities);
                    refreshToken = jwtTokenProvider.generateRefreshToken(username);
                    
                    // 计算过期时间（秒）
                    accessExpiresIn = jwtTokenProvider.getExpirationTime(accessToken) / 1000 - System.currentTimeMillis() / 1000;
                    refreshExpiresIn = jwtTokenProvider.getExpirationTime(refreshToken) / 1000 - System.currentTimeMillis() / 1000;
                } catch (UsernameNotFoundException e) {
                    log.error("用户不存在: {}", username);
                    sendErrorResponse(response, "用户不存在");
                    return;
                }
            }
            
            // 设置认证对象到安全上下文
            if (auth != null) {
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
            
            // 构建响应
            LoginResponse loginResponse = LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .expiresIn(accessExpiresIn)
                    .refreshExpiresIn(refreshExpiresIn)
                    .build();

            // 返回成功响应
            response.setContentType("application/json;charset=UTF-8");
            objectMapper.writeValue(response.getWriter(), ApiResponse.success(loginResponse));

        } catch (IllegalArgumentException e) {
            // base64解码异常
            log.error("base64解码失败：{}", e.getMessage());
            sendErrorResponse(response, "无效的base64编码");
        } catch (Exception e) {
            log.error("单点登录处理失败", e);
            sendErrorResponse(response, "单点登录处理失败");
        }
    }

    /**
     * 解码base64字符串
     *
     * @param base64String base64编码的字符串
     * @return 解码后的字符串
     */
    private String decodeBase64(String base64String) {
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(base64String);
            return new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无效的base64编码", e);
        }
    }

    /**
     * 发送错误响应
     *
     * @param response HTTP响应对象
     * @param message 错误消息
     * @throws IOException IO异常
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), ApiResponse.error(400, message));
    }
}