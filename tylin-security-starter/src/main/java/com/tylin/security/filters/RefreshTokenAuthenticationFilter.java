package com.tylin.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.common.response.ApiResponse;
import com.tylin.jwt.util.JwtTokenProvider;
import com.tylin.security.domain.param.RefreshTokenParam;
import com.tylin.security.domain.response.LoginResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 刷新token认证过滤器
 * <p>
 * 处理刷新token请求，验证刷新token的有效性，
 * 生成新的访问token和刷新token
 * 
 * <p>请求格式：
 * <pre>
 * POST /auth/refresh
 * Content-Type: application/json
 * 
 * {
 *   "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
 * }
 * </pre>
 *
 * @author reagan
 * @since 1.0.0
 * @see org.springframework.web.filter.OncePerRequestFilter
 */
@Slf4j
public class RefreshTokenAuthenticationFilter extends OncePerRequestFilter {

    /**
     * JSON对象映射器
     * 用于解析和生成JSON数据
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * JWT Token提供者
     * 用于验证和生成JWT token
     */
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 用户详情服务
     * 用于获取用户信息和角色
     */
    private final UserDetailsService userDetailsService;



    /**
     * 构造函数
     * 
     * @param jwtTokenProvider JWT Token提供者实例
     * @param userDetailsService 用户详情服务实例
     */
    public RefreshTokenAuthenticationFilter(JwtTokenProvider jwtTokenProvider, UserDetailsService userDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * 执行刷新token过滤逻辑
     * <p>
     * 验证刷新token的有效性，如果有效则生成新的访问token和刷新token
     * 
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param filterChain 过滤器链
     * @throws ServletException Servlet异常
     * @throws IOException IO异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        // 只处理刷新token请求
        if (!"/auth/refresh".equals(request.getRequestURI()) || !"POST".equals(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 解析请求体
            RefreshTokenParam refreshParam = objectMapper.readValue(request.getInputStream(), RefreshTokenParam.class);
            String refreshToken = refreshParam.getRefreshToken();

            // 验证刷新token
            if (refreshToken == null || !jwtTokenProvider.validateToken(refreshToken)) {
                sendErrorResponse(response, "刷新token无效或已过期");
                return;
            }

            // 检查是否为刷新token类型
            if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
                sendErrorResponse(response, "无效的刷新token类型");
                return;
            }

            // 获取用户名
            String username = jwtTokenProvider.getUsername(refreshToken);

            // 获取用户详情和权限
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            List<String> authorities = userDetails.getAuthorities().stream()
                    .map(authority -> authority.getAuthority())
                    .collect(Collectors.toList());

            // 生成新的访问token和刷新token
            String newAccessToken = jwtTokenProvider.generateToken(username, authorities);
            String newRefreshToken = jwtTokenProvider.generateRefreshToken(username);

            // 计算过期时间（秒）
            long accessExpiresIn = jwtTokenProvider.getExpirationTime(newAccessToken) / 1000 - System.currentTimeMillis() / 1000;
            long refreshExpiresIn = jwtTokenProvider.getExpirationTime(newRefreshToken) / 1000 - System.currentTimeMillis() / 1000;

            // 构建响应
            LoginResponse loginResponse = LoginResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .expiresIn(accessExpiresIn)
                    .refreshExpiresIn(refreshExpiresIn)
                    .build();

            // 返回成功响应
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.success(loginResponse)));

            log.debug("刷新token成功: 用户={}", username);

        } catch (Exception e) {
            log.error("刷新token过程中发生错误", e);
            sendErrorResponse(response, "刷新token失败");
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
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(401, message)));
    }
}
